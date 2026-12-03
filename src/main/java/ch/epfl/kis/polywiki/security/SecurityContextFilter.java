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
 * Installs a {@link ServletSecurityContext} for every request and removes it afterwards; also sets the
X-Frame-Options header.
 */
public class SecurityContextFilter implements Filter {

  @Override
  public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws ServletException, IOException {
    SecurityContextService.setSecurityContext(new ServletSecurityContext((HttpServletRequest) request));
    ((HttpServletResponse) response).setHeader("X-Frame-Options", "SAMEORIGIN");
    try {
      chain.doFilter(request, response);
    }
    finally {
      SecurityContextService.removeSecurityContext();
    }
  }

  @Override
  public void init(FilterConfig config) throws ServletException {
  }

  @Override
  public void destroy() {
  }
}
