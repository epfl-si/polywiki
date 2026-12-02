/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.system.mvc;

import ch.epfl.kis.polywiki.system.MvcConfig;
import ch.epfl.kis.polywiki.system.mvc.controller.Controller;
import ch.epfl.kis.polywiki.system.Config;
import ch.epfl.kis.polywiki.system.Message;
import ch.epfl.kis.polywiki.util.Check;
import ch.epfl.kis.polywiki.util.HttpUtil;
import ch.epfl.kis.polywiki.util.NumberUtil;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.servlet.HandlerAdapter;
import org.springframework.web.servlet.ModelAndView;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Enumeration;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

/**
 * Drives an Appilis {@link Controller} through its full lifecycle. This is a
 * faithful port of the decompiled <code>MvcRouter.handleController</code>, with
 * the rendering metadata read from the {@link Route} registered at boot instead
 * of the former <code>@ControllerMeta</code> annotation, and the two fallbacks
 * of <code>MvcFilter.doFilter</code> (404 / 500 controllers) folded in.
 *
 * <p>The one semantic difference: view type SKIP cannot continue a filter chain
 * from inside a servlet (the binary MvcFilter could). It forwards to the
 * container's default servlet instead, which is the same servlet the chain used
 * to end on - static files under <code>/static/</code> and robots.txt keep
 * being served by Tomcat.</p>
 */
public class PolywikiHandlerAdapter implements HandlerAdapter
{
  private static final Logger _log = LoggerFactory.getLogger(PolywikiHandlerAdapter.class);

  private static final String SITE_ENCODING = Config.get("appilis.site.encoding");
  private static final boolean SITE_SUPPORT_MOBILE = Config.getBoolean("appilis.site.supportMobile");

  private final PolywikiRoutes _routes;

  public PolywikiHandlerAdapter(PolywikiRoutes routes)
  {
    _routes = routes;
  }

  @Override
  public boolean supports(Object handler)
  {
    return handler instanceof DispatchHandler;
  }

  @Override
  public ModelAndView handle(HttpServletRequest request, HttpServletResponse response, Object handler)
  {
    DispatchHandler dispatch = (DispatchHandler) handler;

    try
    {
      handleController(dispatch, request, response);
    }
    catch (Exception e)
    {
      _log.error(HttpUtil.getDebugInfo(request, e), e);

      try
      {
        handleController(new DispatchHandler(_routes.serverError(), null, null), request, response);
      }
      catch (Exception pageError)
      {
        // empty catch block, as in MvcFilter.doFilter
      }
    }

    return null;
  }

  @Override
  public long getLastModified(HttpServletRequest request, Object handler)
  {
    return -1;
  }

  /**
   * Faithful port of MvcRouter.handleController: encoding, controller lifecycle
   * (execute, afterExecute, executeFilters), then the view type switch.
   */
  private void handleController(DispatchHandler dispatch, HttpServletRequest request, HttpServletResponse response) throws Exception
  {
    HttpServletRequest effectiveRequest = wrapRequest(dispatch, request);
    String path = effectiveRequest.getRequestURI();

    Controller controller = dispatch.route().controller().getDeclaredConstructor().newInstance();

    response.setContentType("text/html; charset=" + SITE_ENCODING);
    effectiveRequest.setCharacterEncoding(SITE_ENCODING);
    controller.setRequest(effectiveRequest);
    controller.setResponse(response);

    String view = controller.execute();
    controller.afterExecute();
    controller.executeFilters();

    // A controller may have answered the request itself (the OIDC initiate
    // controllers sendRedirect, file downloads stream the bytes): the former
    // MvcRouter then still tried to render, threw "Cannot forward after
    // response has been committed" and died in MvcFilter's fallback. Nothing
    // sane can follow a committed response - stop here instead.
    if (response.isCommitted())
    {
      return;
    }

    int viewType = controller.getViewType();

    switch (viewType)
    {
      case Controller.VIEW_TYPE_JSP -> renderJsp(dispatch.route(), controller, path, view, effectiveRequest, response);
      case Controller.VIEW_TYPE_REDIRECT -> sendRedirect(view, effectiveRequest, response);
      case Controller.VIEW_TYPE_SKIP -> skipToDefaultServlet(effectiveRequest, response);
      case Controller.VIEW_TYPE_PAGE -> renderPage(dispatch.route(), path, view, effectiveRequest, response);
      case Controller.VIEW_TYPE_HTML -> response.getWriter().write(view);
      case Controller.VIEW_TYPE_JSON -> renderJson(dispatch.route(), controller, view, effectiveRequest, response);
      default ->
      {
        // nothing, as in MvcRouter (e.g. VIEW_TYPE_STOP)
      }
    }
  }

  /** Short URLs / documents URLs: rewrite the URI and/or synthesize parameters. */
  private HttpServletRequest wrapRequest(DispatchHandler dispatch, HttpServletRequest request)
  {
    if (dispatch.rewrittenUri() == null && dispatch.parameters() == null)
    {
      return request;
    }

    String queryString = null;

    if (dispatch.parameters() != null)
    {
      StringBuilder builder = new StringBuilder();

      for (Map.Entry<String, String[]> entry : dispatch.parameters().entrySet())
      {
        if (builder.length() > 0)
        {
          builder.append('&');
        }

        builder.append(URLEncoder.encode(entry.getKey(), StandardCharsets.UTF_8));
        builder.append('=');

        String[] values = entry.getValue();

        if (values.length > 0)
        {
          builder.append(URLEncoder.encode(values[0], StandardCharsets.UTF_8));
        }
      }

      queryString = builder.toString();
    }

    return new RewrittenRequest(request, dispatch.rewrittenUri(), queryString, dispatch.parameters());
  }

  /** VIEW_TYPE_JSP: gather template/menu/navigation attributes, forward to the template. */
  private void renderJsp(Route route, Controller controller, String path, String view,
                         HttpServletRequest request, HttpServletResponse response) throws Exception
  {
    String viewBase = (String) request.getAttribute("a6ViewBase");

    if (viewBase == null)
    {
      viewBase = route.viewBase().isEmpty() ? controller.getDefaultViewBase() : route.viewBase();
    }

    boolean isMobile = false;
    String agentPrefix = "";

    if (SITE_SUPPORT_MOBILE && controller.isClientTypeMobile())
    {
      isMobile = true;
      agentPrefix = "mobile/";
    }

    String templateAttribute = (String) request.getAttribute("a6Template");
    String template = templateAttribute != null
        ? "/WEB-INF/jsp/template/" + agentPrefix + templateAttribute + ".jsp"
        : "/WEB-INF/jsp/template/" + agentPrefix + route.template() + ".jsp";

    int mobileSupport = NumberUtil.parseInt(request.getAttribute("a6MobileSupport"), 0);

    if (mobileSupport == 0)
    {
      mobileSupport = route.mobileSupport();
    }

    String content = isMobile && mobileSupport == 2
        ? "/WEB-INF/jsp/" + viewBase + "/" + agentPrefix + view + ".jsp"
        : "/WEB-INF/jsp/" + viewBase + "/" + view + ".jsp";

    String title = (String) request.getAttribute("a6PageTitle");

    if (title == null)
    {
      title = route.title().isEmpty() ? controller.getDefaultTitle() : route.title();
    }

    if (!Check.isEmpty(title))
    {
      title = Message.get(title, Controller.getLocale(request));
      request.setAttribute("a6PageTitle", Message.get(title, Controller.getLocale(request)));
    }

    String[] navigation = (String[]) request.getAttribute("a6Navigation");

    if (navigation == null)
    {
      navigation = route.navigation()[0].isEmpty() ? controller.getDefaultNavigation() : route.navigation();
    }

    String menu = "./menu/" + route.menu() + ".jsp";

    request.setAttribute("a6Content", content);
    request.setAttribute("a6Path", path);
    request.setAttribute("a6Navigation", navigation);
    request.setAttribute("a6Menu", menu);

    request.getRequestDispatcher(template).forward(request, response);
  }

  private void sendRedirect(String view, HttpServletRequest request, HttpServletResponse response) throws IOException
  {
    if (view.startsWith("http"))
    {
      response.sendRedirect(view);
    }
    else
    {
      response.sendRedirect(request.getContextPath() + view);
    }
  }

  /** VIEW_TYPE_SKIP: hand the request to Tomcat's default servlet (static files). */
  private void skipToDefaultServlet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException
  {
    RequestDispatcher defaultServlet = request.getServletContext().getNamedDispatcher("default");

    if (defaultServlet != null)
    {
      defaultServlet.forward(request, response);
    }
    else
    {
      response.sendError(HttpServletResponse.SC_NOT_FOUND);
    }
  }

  /** VIEW_TYPE_PAGE: the 403/404/500/quota pages. */
  private void renderPage(Route route, String path, String view,
                          HttpServletRequest request, HttpServletResponse response) throws Exception
  {
    String templateAttribute = (String) request.getAttribute("a6Template");
    String template = templateAttribute != null
        ? "/WEB-INF/jsp/template/" + templateAttribute + ".jsp"
        : "/WEB-INF/jsp/template/" + route.template() + ".jsp";

    String menu = "./menu/" + route.menu() + ".jsp";
    String content = "/WEB-INF/jsp/page/" + view + ".jsp";
    String title = Message.get("common.page." + view, Controller.getLocale(request));

    request.setAttribute("a6Content", content);
    request.setAttribute("a6Path", path);
    request.setAttribute("a6PageTitle", title);
    request.setAttribute("a6Navigation", new String[] { title });
    request.setAttribute("a6Menu", menu);

    request.getRequestDispatcher(template).forward(request, response);
  }

  /** VIEW_TYPE_JSON: forward to the JSON view with an application/json content type. */
  private void renderJson(Route route, Controller controller, String view,
                          HttpServletRequest request, HttpServletResponse response) throws Exception
  {
    String viewBase = route.viewBase().isEmpty() ? controller.getDefaultViewBase() : route.viewBase();
    String template = "/WEB-INF/jsp/" + viewBase + "/" + view + ".jsp";

    response.setContentType("application/json");

    request.getRequestDispatcher(template).forward(request, response);
  }

  /**
   * Presents a short URL to the controller the way the Apache proxy used to
   * present it to the application: as a request for the rewritten URI (plus,
   * for page URLs, the wikiName/pageName query parameters).
   */
  private static final class RewrittenRequest extends HttpServletRequestWrapper
  {
    private final String _uri;
    private final String _queryString;
    private final Map<String, String[]> _parameters;

    RewrittenRequest(HttpServletRequest delegate, String uri, String queryString, Map<String, String[]> parameters)
    {
      super(delegate);
      _uri = uri;
      _queryString = queryString;
      _parameters = parameters;
    }

    @Override
    public String getRequestURI()
    {
      return _uri;
    }

    @Override
    public StringBuffer getRequestURL()
    {
      StringBuffer url = super.getRequestURL();
      String originalUri = super.getRequestURI();

      return new StringBuffer(url.substring(0, url.length() - originalUri.length())).append(_uri);
    }

    @Override
    public String getQueryString()
    {
      return _queryString;
    }

    @Override
    public String getParameter(String name)
    {
      if (_parameters != null && _parameters.containsKey(name))
      {
        String[] values = _parameters.get(name);

        return values.length > 0 ? values[0] : null;
      }

      return super.getParameter(name);
    }

    @Override
    public Map<String, String[]> getParameterMap()
    {
      if (_parameters == null)
      {
        return super.getParameterMap();
      }

      Map<String, String[]> merged = new LinkedHashMap<>(super.getParameterMap());
      merged.putAll(_parameters);

      return merged;
    }

    @Override
    public Enumeration<String> getParameterNames()
    {
      if (_parameters == null)
      {
        return super.getParameterNames();
      }

      Set<String> names = new LinkedHashSet<>(_parameters.keySet());
      Enumeration<String> original = super.getParameterNames();

      while (original.hasMoreElements())
      {
        names.add(original.nextElement());
      }

      return Collections.enumeration(names);
    }

    @Override
    public String[] getParameterValues(String name)
    {
      if (_parameters != null && _parameters.containsKey(name))
      {
        return _parameters.get(name);
      }

      return super.getParameterValues(name);
    }
  }
}
