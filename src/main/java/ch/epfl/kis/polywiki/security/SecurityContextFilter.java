/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.security;

import java.io.IOException;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Installs a {@link ServletSecurityContext} for every request and removes it
 * afterwards; also sets the X-Frame-Options header. Until Phase 5 ports the
 * taglib, the filter also populates the jar's SecurityContextService
 * ThreadLocal with a jar ServletSecurityContext - the jar RoleTag reads the
 * principal through the jar BaseSecurityService, and two SecurityContextService
 * classes mean two ThreadLocals. Phase 3 of the Appilis ejection: faithful
 * port of com.appilis.core.security.SecurityContextFilter (registered in
 * web.xml since Phase 1).
 */
public class SecurityContextFilter implements Filter {

  @Override
  public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws ServletException, IOException {
    SecurityContextService.setSecurityContext(new ServletSecurityContext((HttpServletRequest) request));
    com.appilis.core.security.SecurityContextService.setSecurityContext(new com.appilis.core.security.ServletSecurityContext((HttpServletRequest) request));
    ((HttpServletResponse) response).setHeader("X-Frame-Options", "SAMEORIGIN");
    try {
      chain.doFilter(request, response);
    }
    finally {
      SecurityContextService.removeSecurityContext();
      com.appilis.core.security.SecurityContextService.removeSecurityContext();
    }
  }

  @Override
  public void init(FilterConfig config) throws ServletException {
  }

  @Override
  public void destroy() {
  }
}
