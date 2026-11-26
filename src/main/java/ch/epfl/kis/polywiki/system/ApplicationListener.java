/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.system;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.appilis.core.system.Application;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;

/**
 * The servlet-context bootstrap: starts the application (properties, Config,
 * services) when the webapp deploys and stops it on undeploy. The Application
 * class itself stays on the jar until Phase 6. Phase 3 of the Appilis
 * ejection: faithful port of com.appilis.core.system.ApplicationListener, so
 * web.xml no longer references the jar.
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
