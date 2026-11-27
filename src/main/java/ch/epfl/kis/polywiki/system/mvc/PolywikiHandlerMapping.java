/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.system.mvc;

import ch.epfl.kis.polywiki.system.mvc.controller.Controller;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.servlet.HandlerExecutionChain;
import org.springframework.web.servlet.HandlerMapping;

/**
 * Maps requests to the controllers registered by {@link PolywikiRoutes}, which
 * discovers them through their Spring <code>@Controller</code> annotation.
 * Every request resolves to a handler - unmatched URIs resolve to the 404
 * controller, exactly like the binary MvcFilter used to - so this mapping is
 * the only {@link HandlerMapping} the {@link ch.epfl.kis.polywiki.system.MvcConfig}
 * context registers.
 */
public class PolywikiHandlerMapping implements HandlerMapping
{
  private final PolywikiRoutes _routes;

  public PolywikiHandlerMapping(PolywikiRoutes routes)
  {
    _routes = routes;
  }

  @Override
  public HandlerExecutionChain getHandler(HttpServletRequest request) throws Exception
  {
    // same attribute the binary MvcFilter.doFilter used to set
    request.setAttribute("a6StaticPath", Controller.STATIC_PATH);

    return new HandlerExecutionChain(_routes.resolve(request.getRequestURI()));
  }
}
