/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.system;

import ch.epfl.kis.polywiki.system.mvc.PolywikiHandlerAdapter;
import ch.epfl.kis.polywiki.system.mvc.PolywikiHandlerMapping;
import ch.epfl.kis.polywiki.system.mvc.PolywikiRoutes;
import jakarta.servlet.ServletContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Spring MVC wiring for the URI dispatch. The DispatcherServlet declared in
 * web.xml boots this context; the routes themselves live in
 * <code>/routes.tsv</code> (see PolywikiRoutes), which replaced the former
 * <code>@ControllerMeta</code> annotations and, together with the two short-URL
 * rules in PolywikiRoutes.resolve, the Apache proxy container.
 *
 * <p>Deliberately minimal: no component scan, no @EnableWebMvc, no view
 * resolvers. The only HandlerMapping/HandlerAdapter beans in this context are
 * ours, so the DispatcherServlet uses exactly those.</p>
 */
@Configuration
public class MvcConfig
{
  /**
   * Loads the route registry and performs the static controller registration.
   * Runs on servlet startup, i.e. after the Appilis ApplicationListener has
   * booted Config/Factory.
   */
  @Bean
  public PolywikiRoutes polywikiRoutes(ServletContext servletContext) throws Exception
  {
    return PolywikiRoutes.load(servletContext.getContextPath());
  }

  @Bean
  public PolywikiHandlerMapping polywikiHandlerMapping(PolywikiRoutes routes)
  {
    return new PolywikiHandlerMapping(routes);
  }

  @Bean
  public PolywikiHandlerAdapter polywikiHandlerAdapter(PolywikiRoutes routes)
  {
    return new PolywikiHandlerAdapter(routes);
  }
}
