/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.tomcat;

import org.apache.catalina.Container;
import org.apache.catalina.Host;
import org.apache.catalina.LifecycleEvent;
import org.apache.catalina.LifecycleListener;
import org.apache.catalina.LifecycleState;
import org.apache.juli.logging.Log;
import org.apache.juli.logging.LogFactory;

/**
 * Kills the JVM as soon as a webapp fails to deploy, instead of
 * leaving Tomcat running as a server of 404s or 503s (depending
 # on configuration).
 *
 * When the only webapp's startup throws for any reason (dead
 * database, broken web.xml, failing listener or servlet init etc),
 * Tomcat will *not+ exit – `failCtxIfServletStartFails` or no. That
 * flag merely changes the status code from 404 to 503, which is not
 * helping Kubernetes-wise: we have a deliberately long startupProbe,
 * so the defective Tomcat would hang around for 10 minutes either
 * way. Instead, this class calls `System.exit(1)`, which Kubernetes
 * will act upon without delay.
 *
 * <p>This class is used as a {@code <Listener>} inside the
 * {@code <Host>} stanza of server.xml, *only* when running Tomcat
 * inside a Docker image; it is not used during development nor
 * `gradle test`.</p>
 */
public class FailFastOnContextFailure implements LifecycleListener {

  private static final Log _log = LogFactory.getLog(FailFastOnContextFailure.class);

  @Override
  public void lifecycleEvent(LifecycleEvent event) {
    if (!(event.getLifecycle() instanceof Host)) {
      return;
    }

    Host host = (Host) event.getLifecycle();

    // While the host is STARTING, a STOPPED child is simply one that has not
    // been deployed yet; and a stopping host is a deliberate shutdown. Only a
    // fully started host with a non-started child means a failed deployment.
    if (host.getState() != LifecycleState.STARTED) {
      return;
    }

    for (Container context : host.findChildren()) {
      LifecycleState state = context.getState();

      if (state == LifecycleState.FAILED || state == LifecycleState.STOPPED) {
        String name = context.getName().isEmpty() ? "ROOT" : context.getName();
        String message = "Webapp [" + name + "] failed to deploy (state " + state
            + "): exiting Tomcat so the orchestrator restarts the container instead"
            + " of serving errors until the startup probe expires";
        _log.fatal(message);
        System.err.println(message);
        System.exit(1);
      }
    }
  }
}
