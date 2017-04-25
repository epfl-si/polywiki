/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */
package ch.epfl.kis.polywiki.system;

import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.service.*;
import ch.epfl.tequila.client.model.*;
import ch.epfl.tequila.client.service.*;
import com.appilis.core.security.*;
import com.appilis.core.system.Factory;

import javax.servlet.*;
import javax.servlet.http.*;
import java.io.*;

/**
 * Filter thats checks if the user has been authenticated. If it's not the case,
 * it redirects him/her to tequila.
 */
public class TequilaFilter implements Filter
{
  private static final ClientConfig _clientConfig = new ClientConfig();
  private static final TequilaService _tequilaService = TequilaService.instance();

  /**
   * The name of the session attribute holding the tequila key.
   */
  public static final String TEQUILA_KEY = "TEQUILA_KEY";

  /**
   * The name of the session attribute holding the TequilaPrincipal after successful authentification.
   */
  public static final String TEQUILA_PRINCIPAL = "TEQUILA_PRINCIPAL";

  public void init(FilterConfig config) throws ServletException
  {
    // client initialization according to web.xml
    _clientConfig.setHost(config.getInitParameter("host"));
    _clientConfig.setWish(config.getInitParameter("wish"));
    _clientConfig.setRequire(config.getInitParameter("require"));
    _clientConfig.setLanguage(config.getInitParameter("language"));
    _clientConfig.setService(config.getInitParameter("service"));
    _clientConfig.setRequest(config.getInitParameter("request"));
    _clientConfig.setWantright(config.getInitParameter("wantright"));
    _clientConfig.setWantrole(config.getInitParameter("wantrole"));
    _clientConfig.setAllows(config.getInitParameter("allows"));
    _clientConfig.setOrg(config.getInitParameter("org"));
  }

  public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain filterChain) throws IOException, ServletException
  {
    HttpServletResponse response = (HttpServletResponse) servletResponse;
    HttpServletRequest request = (HttpServletRequest) servletRequest;
    HttpSession session = request.getSession();

    // the user has no Tequila key, we redirect him/her to the Tequila login page
    if (session.getAttribute(TEQUILA_KEY) == null)
    {
      String requestKey = _tequilaService.createRequest(_clientConfig, getRequestUrl(request));
      session.setAttribute(TEQUILA_KEY, requestKey);
      response.sendRedirect("https://" + _clientConfig.getHost() + "/cgi-bin/tequila/requestauth?requestkey=" + requestKey);
      return;
    }

    TequilaPrincipal principal = (TequilaPrincipal) session.getAttribute(TEQUILA_PRINCIPAL);

    // the user has a key, but it has not been validated yet
    if (principal == null)
    {
      try
      {
        principal = _tequilaService.validateKey(_clientConfig, (String) session.getAttribute(TEQUILA_KEY));
      }
      catch (SecurityException e)
      {
        // the key was invalid
        session.setAttribute(TEQUILA_KEY, null);
        doFilter(servletRequest, servletResponse, filterChain);
        return;
      }

      try
      {
        // we load the user from the LDAP server
        User user = Factory.get(UserService.class).get(principal.getAttribute("uniqueid"));

        if (user == null)
        {
          throw new SecurityException("Could not find user " + principal.getAttribute("userid") + " in LDAP server.");
        }

        session.setAttribute(TEQUILA_PRINCIPAL, principal);
        session.setAttribute(ServletSecurityContext.SESSION_ATTRIBUTE_USER, user);
      }
      catch (Exception e)
      {
        throw new ServletException(e);
      }
    }

    filterChain.doFilter(request, response);
  }

  /**
   * Returns the requested url. Looks if we are behind a proxy.
   *
   * @param request the request.
   * @return the requested url
   */
  private String getRequestUrl(HttpServletRequest request)
  {
    StringBuffer result = new StringBuffer();

    result.append(request.getScheme()).append("://");

    // are we behind a proxy?
    String forwardedHost = request.getHeader("X-Forwarded-Host");

    if (forwardedHost != null)
    {
      result.append(forwardedHost);
    }
    else
    {
      result.append(request.getServerName());

      if (request.getServerPort() != 80)
      {
        result.append(":").append(request.getServerPort());
      }
    }

    result.append(request.getRequestURI());

    String queryString = request.getQueryString();

    if (queryString != null)
    {
      result.append("?").append(queryString);
    }

    return result.toString();
  }


  public void destroy()
  {
  }
}