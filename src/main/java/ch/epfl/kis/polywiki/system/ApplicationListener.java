/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.system;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;

/**
 * The servlet-context bootstrap: starts the application (properties, Config, services) when the webapp
deploys and stops it on undeploy.
 */
public class ApplicationListener implements ServletContextListener {

  private static final Logger _log = LoggerFactory.getLogger(ApplicationListener.class);

  @Override
  public void contextInitialized(ServletContextEvent servletContextEvent) {
    try {
      Application.start(servletContextEvent.getServletContext());
    }
    catch (Exception e) {
      _log.error("Error starting the application : " + e.getMessage(), e);
      throw new RuntimeException(e);
    }
  }

  @Override
  public void contextDestroyed(ServletContextEvent servletContextEvent) {
    try {
      Application.stop();
    }
    catch (Exception e) {
      _log.error("Error stopping the application : " + e.getMessage(), e);
    }
  }
}
