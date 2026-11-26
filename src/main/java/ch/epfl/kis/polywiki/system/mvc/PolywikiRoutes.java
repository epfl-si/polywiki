/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.system.mvc;

import ch.epfl.kis.polywiki.mvc.file.FileGetController;
import ch.epfl.kis.polywiki.mvc.page.PageViewController;
import ch.epfl.kis.polywiki.system.mvc.controller.Controller;
import ch.epfl.kis.polywiki.system.mvc.controller.Page404Controller;
import ch.epfl.kis.polywiki.system.mvc.controller.Page500Controller;
import com.appilis.core.service.ServiceMeta;
import com.appilis.core.service.app.AnnotationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Constructor;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The URI route registry, read from <code>/routes.tsv</code> (the single source
 * of truth that replaced the former <code>@ControllerMeta</code> annotations).
 *
 * <p>Loading a registry performs the same bookkeeping the binary
 * <code>MvcRouter.add</code> used to do: it registers the static controller
 * metadata (service, service meta, validator constructor, object class/type,
 * success view) that the Appilis base controllers read through their
 * <code>Controller.getService()</code>-style accessors, and it resolves CRUD
 * controllers without an explicit path through <code>getDefaultPath()</code>,
 * exactly like <code>MvcRouter.add</code> did.</p>
 *
 * <p>On top of the registry routes, {@link #resolve} replicates the two rewrite
 * rules the Apache proxy in front of the application used to provide (see the
 * former docker/proxy/app.conf): short page URLs and wiki document URLs.</p>
 */
public final class PolywikiRoutes
{
  private static final Logger _log = LoggerFactory.getLogger(PolywikiRoutes.class);

  /** The registry resource, in the webapp's WEB-INF/classes. */
  public static final String ROUTES_RESOURCE = "/routes.tsv";

  /**
   * Short page URLs, e.g. https://wiki.epfl.ch/mywiki/mypage (formerly
   * "RewriteRule ^/([a-z0-9\.\-]+)/?(.*) http://app:8080/public/page/view.go?wikiName=$1&pageName=$2 [P,L]").
   * The first segment is the wiki name, the (optional) second one the page;
   * an empty page name selects the wiki homepage.
   */
  private static final Pattern SHORT_URL_PATTERN = Pattern.compile("^/([a-z0-9.\\-]+)/?(.*)");

  /**
   * Short document URLs, e.g. https://wiki.epfl.ch/mywiki/documents/doc.pdf
   * (formerly rewritten to /public/documents/mywiki/doc.pdf, which
   * FileGetController parses out of the request URL).
   */
  private static final Pattern SHORT_DOCUMENT_PATTERN = Pattern.compile("^/([a-z0-9.\\-]+)/documents/(.*)");

  /**
   * Verbatim exclusion list from the former docker/proxy/app.conf (RewriteCond):
   * requests for these are never treated as short URLs. Keep in sync with the
   * application's top-level namespaces.
   */
  private static final Pattern SHORT_URL_EXCLUSIONS =
      Pattern.compile("^/(favicon.ico|google675229eb60bebe2a.html|noindex/|private/|public/|robots.txt|rss/|static/).*|^/auth/.*|^/$");

  private final List<Route> _patterns = new ArrayList<>();
  private final Map<String, Route> _exact = new LinkedHashMap<>();
  private final Route _notFound;
  private final Route _serverError;
  private final Route _pageView;
  private final Route _fileGet;

  private PolywikiRoutes(List<Route> routes, String contextPath) throws Exception
  {
    register(routes, contextPath);

    _notFound = Route.bare(Page404Controller.class);
    _serverError = Route.bare(Page500Controller.class);
    _pageView = byClass(routes, PageViewController.class);
    _fileGet = byClass(routes, FileGetController.class);
  }

  /** Load and register the routes.tsv registry for the given servlet context. */
  public static PolywikiRoutes load(String contextPath) throws Exception
  {
    List<Route> routes = new ArrayList<>();

    try (InputStream in = PolywikiRoutes.class.getResourceAsStream(ROUTES_RESOURCE))
    {
      if (in == null)
      {
        throw new IOException(ROUTES_RESOURCE + " not found in the webapp");
      }

      List<String> columns = new ArrayList<>();

      try (BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8)))
      {
        String line;

        while ((line = reader.readLine()) != null)
        {
          if (line.isBlank() || line.startsWith("#"))
          {
            continue;
          }

          String[] fields = line.split("\t", -1);

          if (columns.isEmpty())
          {
            for (String column : fields)
            {
              columns.add(column.trim());
            }

            if (!"path".equals(columns.get(0)) || !"class".equals(columns.get(1)))
            {
              throw new IOException("routes.tsv: expected the column header line first, got: " + line);
            }

            continue;
          }

          Map<String, String> row = new LinkedHashMap<>();

          for (int i = 0; i < columns.size() && i < fields.length; i++)
          {
            row.put(columns.get(i), fields[i]);
          }

          routes.add(Route.fromRow(row));
        }
      }
    }

    _log.info("Loaded " + routes.size() + " routes from " + ROUTES_RESOURCE);

    return new PolywikiRoutes(routes, contextPath);
  }

  /**
   * Register the static controller metadata and file the routes into the exact
   * and pattern maps. Faithful port of MvcRouter.add().
   */
  private void register(List<Route> routes, String contextPath) throws Exception
  {
    for (Route route : routes)
    {
      Class<? extends Controller> controller = route.controller();
      String className = controller.getName();

      // static metadata, consumed by the Appilis base controllers
      Class<?> service = route.service();

      if (service != null)
      {
        Controller.setService(className, service);
      }

      ServiceMeta serviceMeta = service != null ? AnnotationService.getServiceMeta(service) : null;

      if (serviceMeta != null)
      {
        Controller.setServiceMeta(className, serviceMeta);

        Class<?> serviceValidator = serviceMeta.validator();

        if (!Object.class.equals(serviceValidator))
        {
          registerValidatorConstructor(className, serviceValidator);
        }

        Class<?> serviceObjectClass = serviceMeta.objectClass();

        if (!Object.class.equals(serviceObjectClass))
        {
          Controller.setObjectClass(className, serviceObjectClass);
        }

        String serviceObjectType = serviceMeta.objectType();

        if (!serviceObjectType.isEmpty())
        {
          Controller.setObjectType(className, serviceObjectType);
        }
      }

      Class<?> metaValidator = route.validator();

      if (metaValidator != null && !Object.class.equals(metaValidator))
      {
        registerValidatorConstructor(className, metaValidator);
      }

      Class<?> metaObjectClass = route.objectClass();

      if (metaObjectClass != null && !Object.class.equals(metaObjectClass))
      {
        Controller.setObjectClass(className, metaObjectClass);
      }

      if (!route.objectType().isEmpty())
      {
        Controller.setObjectType(className, route.objectType());
      }

      if (!route.success().isEmpty())
      {
        Controller.setSuccess(className, route.success());
      }

      // the URI: explicit, or derived for the CRUD controllers (MvcRouter.add
      // did the same by instantiating the controller and asking it)
      String path = route.path();

      if (path.isEmpty())
      {
        path = controller.getDeclaredConstructor().newInstance().getDefaultPath();
      }

      if (path == null)
      {
        throw new IllegalStateException("Could not determine the path for Controller " + className);
      }

      if (path.contains("/null"))
      {
        throw new IllegalStateException("Illegal path (" + path + ") for Controller " + className
            + ". Have you set the @ServiceMeta on the class service?");
      }

      if (path.startsWith("^"))
      {
        // relative to the context path, like MvcRouter.add
        path = "^" + contextPath + path.substring(1);
        _patterns.add(route.withPath(path));
      }
      else
      {
        _exact.put(contextPath + path, route);
      }
    }
  }

  private void registerValidatorConstructor(String className, Class<?> validator)
  {
    try
    {
      Constructor<?> constructor = validator.getConstructor(Object.class, Map.class, Integer.TYPE, Locale.class);
      Controller.setValidatorConstructor(className, constructor);
    }
    catch (NoSuchMethodException e)
    {
      _log.info("Could not find a default constructor for " + validator.getName());
    }
  }

  private static Route byClass(List<Route> routes, Class<? extends Controller> controller)
  {
    for (Route route : routes)
    {
      if (route.controller() == controller)
      {
        return route;
      }
    }

    throw new IllegalStateException("routes.tsv must declare a route for " + controller.getName()
        + " (the short URL support depends on it)");
  }

  /**
   * Resolve a request URI to a handler, replicating the former dispatch order:
   * exact URIs, then registry patterns, then the two Apache rewrite rules
   * (documents first, pages second), then the 404 controller.
   */
  public DispatchHandler resolve(String uri)
  {
    Route exact = _exact.get(uri);

    if (exact != null)
    {
      return new DispatchHandler(exact, null, null);
    }

    for (Route pattern : _patterns)
    {
      if (pattern.pattern().matcher(uri).matches())
      {
        return new DispatchHandler(pattern, null, null);
      }
    }

    // former RewriteRule 1: /{wiki}/documents/{path} -> /public/documents/{wiki}/{path}
    Matcher documents = SHORT_DOCUMENT_PATTERN.matcher(uri);

    if (documents.matches() && !isExcluded(uri))
    {
      String rewritten = "/public/documents/" + documents.group(1) + "/" + documents.group(2);

      return new DispatchHandler(_fileGet, rewritten, null);
    }

    // former RewriteRule 2: /{wikiName}/{pageName} -> /public/page/view.go?wikiName=..&pageName=..
    if (!isExcluded(uri))
    {
      Matcher page = SHORT_URL_PATTERN.matcher(uri);

      if (page.matches())
      {
        Map<String, String[]> parameters = new LinkedHashMap<>();
        parameters.put("wikiName", new String[] { page.group(1) });
        parameters.put("pageName", new String[] { page.group(2) });

        return new DispatchHandler(_pageView, "/public/page/view.go", parameters);
      }
    }

    return new DispatchHandler(_notFound, null, null);
  }

  /** The verbatim exclusion semantics of the former Apache RewriteCond. */
  private static boolean isExcluded(String uri)
  {
    return SHORT_URL_EXCLUSIONS.matcher(uri).matches();
  }

  public Route serverError()
  {
    return _serverError;
  }
}
