/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.test.http;

import java.io.IOException;

import ch.epfl.kis.polywiki.model.EntraIdUser;
import ch.epfl.kis.polywiki.security.ServletSecurityContext;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;

/**
 * The e2e stand-in for the provisioned OIDC IdP: writes the session state the
 * OIDC callback would have written after a real login — the "a6User"
 * principal, stored exactly the way {@link ch.epfl.kis.polywiki.system.AbstractOidcFilter}
 * stores it (the raw session attribute, not the BaseUser-flavored
 * {@code ServletSecurityContext.login}) — driven by two request headers. The
 * e2e tests
 * register it as the first filter of the embedded Tomcat (ahead of the
 * SecurityContextFilter and the pass-through OIDC filters), so the write
 * paths downstream of login run under a real principal without an IdP; the
 * full redirect-to-IdP round trip stays with the provisioned-IdP runbook.
 *
 * <p>Requests without the header stay anonymous, so the same filter serves
 * the authenticated and the anonymous side of a flow.</p>
 */
public class TestLoginFilter implements Filter {

  /** The uniqueIdentifier (gaspar) of the forged principal. */
  public static final String HEADER_USER = "X-Polywiki-Test-User";

  /** The numeric id of the forged principal. */
  public static final String HEADER_USER_ID = "X-Polywiki-Test-User-Id";

  @Override
  public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
      throws IOException, ServletException
  {
    HttpServletRequest httpRequest = (HttpServletRequest) request;
    String name = httpRequest.getHeader(HEADER_USER);

    if (name != null && !name.isBlank())
    {
      EntraIdUser user = new EntraIdUser(name);
      user.setId(Long.parseLong(httpRequest.getHeader(HEADER_USER_ID)));
      user.setEmail(name + "@test.epfl.ch");
      httpRequest.getSession().setAttribute(ServletSecurityContext.SESSION_ATTRIBUTE_USER, user);
    }

    chain.doFilter(request, response);
  }

  @Override
  public void init(FilterConfig filterConfig) throws ServletException
  {
  }

  @Override
  public void destroy()
  {
  }
}
