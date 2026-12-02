/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.system;

import java.util.Date;
import java.util.HashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ch.epfl.kis.polywiki.util.SimpleTimer;

import jakarta.servlet.ServletContext;

/**
 * The application lifecycle: boots the services through
 * {@link ApplicationInitializer} and timestamps the start. The boot log line
 * is a deployment-health marker; keep its exact format. Phase 6 of the
 * Appilis ejection: faithful port of com.appilis.core.system.Application.
 */
public class Application {

  private static final Logger _log = LoggerFactory.getLogger(Application.class);

  private static Date _started;

  public static void start(ServletContext context) throws Exception {
    SimpleTimer timer = new SimpleTimer();
    ApplicationInitializer.initialize(new HashMap<String, String>());
    timer.stop();
    Date now = new Date();
    _log.info("Application started at " + now + ", took " + timer.elapsedSeconds() + " seconds");
    _started = now;
  }

  public static void stop() {
    _log.info("Stopping the application at " + new Date() + "...");
    _log.info("Application stopped at " + new Date());
  }

  public static Date getStarted() {
    return _started;
  }

  public static void setStarted(Date date) {
    _started = date;
  }
}
