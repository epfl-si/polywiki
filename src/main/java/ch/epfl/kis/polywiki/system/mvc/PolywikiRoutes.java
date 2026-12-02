/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.system.mvc;

import ch.epfl.kis.polywiki.mvc.file.FileGetController;
import ch.epfl.kis.polywiki.mvc.page.PageViewController;
import ch.epfl.kis.polywiki.system.mvc.controller.Controller;
import ch.epfl.kis.polywiki.system.mvc.controller.MetaValues;
import ch.epfl.kis.polywiki.system.mvc.controller.Page404Controller;
import ch.epfl.kis.polywiki.system.mvc.controller.Page500Controller;
import ch.epfl.kis.polywiki.service.ServiceMeta;
import ch.epfl.kis.polywiki.service.AnnotationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.ClassPathScanningCandidateComponentProvider;
import org.springframework.core.type.filter.AnnotationTypeFilter;
import org.springframework.web.bind.annotation.RequestMapping;

import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The URI route registry, built from the controllers themselves: every
 * controller declares Spring's <code>@Controller</code>, optionally
 * <code>@RequestMapping</code> for its URI, and the project-specific metadata
 * through <code>getDefault*()</code> hooks. This replaced the former
 * routes.tsv registry (itself transcribed from the original
 * <code>@ControllerMeta</code> annotations).
 *
 * <p>Registering the routes performs the same bookkeeping the binary
 * <code>MvcRouter.add</code> used to do: it registers the static controller
 * metadata (service, service meta, validator constructor, object class/type,
 * success view) that the base controllers read through their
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

  /** The package scanned for @Controller classes. */
  private static final String BASE_PACKAGE = "ch.epfl.kis.polywiki";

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

  private final List<Route> _routes = new ArrayList<>();
  private final List<Route> _patterns = new ArrayList<>();
  private final Map<String, Route> _exact = new LinkedHashMap<>();
  private final Route _notFound;
  private final Route _serverError;
  private final Route _pageView;
  private final Route _fileGet;

  private PolywikiRoutes(List<ScannedRoute> scanned, String contextPath) throws Exception
  {
    register(scanned, contextPath);

    _notFound = Route.bare(Page404Controller.class);
    _serverError = Route.bare(Page500Controller.class);
    _pageView = byClass(PageViewController.class);
    _fileGet = byClass(FileGetController.class);
  }

  /** Scan the @Controller classes and register their routes for the given servlet context. */
  public static PolywikiRoutes scan(String contextPath) throws Exception
  {
    List<ScannedRoute> scanned = scanControllers();

    _log.info("Loaded " + scanned.size() + " routes from the @Controller scan");

    return new PolywikiRoutes(scanned, contextPath);
  }

  private static List<ScannedRoute> scanControllers()
  {
    ClassPathScanningCandidateComponentProvider scanner =
        new ClassPathScanningCandidateComponentProvider(false);
    scanner.addIncludeFilter(new AnnotationTypeFilter(org.springframework.stereotype.Controller.class));

    List<ScannedRoute> scanned = new ArrayList<>();

    for (BeanDefinition candidate : scanner.findCandidateComponents(BASE_PACKAGE))
    {
      try
      {
        Class<? extends Controller> controller =
            Class.forName(candidate.getBeanClassName()).asSubclass(Controller.class);
        RequestMapping mapping = controller.getAnnotation(RequestMapping.class);
        String declaredPath = mapping != null && mapping.value().length > 0 ? mapping.value()[0] : null;
        scanned.add(new ScannedRoute(controller, declaredPath));
      }
      catch (ClassNotFoundException e)
      {
        throw new IllegalStateException("Cannot load the scanned controller " + candidate.getBeanClassName(), e);
      }
    }

    return scanned;
  }

  /**
   * Register the static controller metadata and file the routes into the exact
   * and pattern maps. Faithful port of MvcRouter.add().
   */
  private void register(List<ScannedRoute> scanned, String contextPath) throws Exception
  {
    for (ScannedRoute scannedRoute : scanned)
    {
      Class<? extends Controller> controller = scannedRoute.controller();
      String className = controller.getName();

      // one instance per controller, to read the hooks from (MvcRouter.add
      // instantiated one for the same purpose)
      Controller probe = controller.getDeclaredConstructor().newInstance();

      // static metadata, consumed by the base controllers
      Class<?> service = probe.getDefaultService();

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

      Class<?> validator = probe.getDefaultValidator();

      if (validator != null && !Object.class.equals(validator))
      {
        registerValidatorConstructor(className, validator);
      }

      String objectType = probe.getDefaultObjectType();

      if (objectType != null && !objectType.isEmpty())
      {
        Controller.setObjectType(className, objectType);
      }

      String success = probe.getDefaultSuccess();

      if (success != null && !success.isEmpty())
      {
        Controller.setSuccess(className, success);
      }

      // the route itself, from the hooks (they read the object type registered
      // just above), then the metadata the controllers read through meta()
      Route route = Route.fromController(controller, scannedRoute.declaredPath(), probe);
      Controller.setControllerMeta(className, MetaValues.of(route));
      _routes.add(route);

      // the URI: explicit, or derived for the CRUD controllers (MvcRouter.add
      // did the same by asking the controller)
      String path = route.path();

      if (path.isEmpty())
      {
        path = probe.getDefaultPath();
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

  private Route byClass(Class<? extends Controller> controller)
  {
    for (Route route : _routes)
    {
      if (route.controller() == controller)
      {
        return route;
      }
    }

    throw new IllegalStateException("No route registered for " + controller.getName()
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

  /** A scanned controller: the class and the path declared on its @RequestMapping (null to derive). */
  private static final class ScannedRoute
  {
    private final Class<? extends Controller> _controller;
    private final String _declaredPath;

    ScannedRoute(Class<? extends Controller> controller, String declaredPath)
    {
      _controller = controller;
      _declaredPath = declaredPath;
    }

    Class<? extends Controller> controller()
    {
      return _controller;
    }

    String declaredPath()
    {
      return _declaredPath;
    }
  }
}
