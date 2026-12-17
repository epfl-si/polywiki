/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.tomcat;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Locale;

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
 * on configuration).
 *
 * When the only webapp's startup throws for any reason (dead
 * database, broken web.xml, failing listener or servlet init etc),
 * Tomcat will *not* exit – `failCtxIfServletStartFails` or no. That
 * flag merely changes the status code from 404 to 503, which is not
 * helping Kubernetes-wise: we have a deliberately long startupProbe,
 * so the defective Tomcat would hang around for 10 minutes either
 * way. Instead, this class calls `System.exit(1)`, which Kubernetes
 * will act upon without delay. Before that, it dumps the logs of the
 * failed webapp to stderr.
 *
 * <p>This class is used as a {@code <Listener>} inside the
 * {@code <Host>} stanza of server.xml, *only* when running Tomcat
 * inside a Docker image; it is not used during development nor
 * `gradle test`.</p>
 */
public class FailFastOnContextFailure implements LifecycleListener {

  private static final Log _log = LogFactory.getLog(FailFastOnContextFailure.class);

  /**
   * Grace period before reading the logs: juli's file handlers are
   * asynchronous, and the stack traces of the failure we are exiting
   * for may still sit in their write queues.
   */
  private static final long LOG_FLUSH_GRACE_MS = 1000;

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
        dumpTomcatLogs();
        System.exit(1);
      }
    }
  }

  /**
   * Copies every *.log file of the Catalina logs directory to stderr, each
   * introduced by a header naming the file: the pod dies with this JVM, and
   * the pod logs are the only place left where the cause of the failure
   * can be read.
   */
  private static void dumpTomcatLogs() {
    try {
      // let the asynchronous file handlers drain the failure's stack traces
      Thread.sleep(LOG_FLUSH_GRACE_MS);

      // juli writes under ${catalina.base}/logs; in the official image,
      // catalina.base and catalina.home are the same directory.
      String base = System.getProperty("catalina.base", System.getProperty("catalina.home", "."));
      File dir = new File(base, "logs");

      File[] files = dir.listFiles((parent, name) -> name.toLowerCase(Locale.ROOT).endsWith(".log"));
      if (files == null || files.length == 0) {
        System.err.println("(no *.log files found in " + dir.getAbsolutePath() + " to dump)");
        return;
      }

      // oldest first, so the freshest file — the one holding the failure —
      // ends up closest to this exit and survives a truncated `kubectl logs`.
      Arrays.sort(files, Comparator.comparingLong(File::lastModified).thenComparing(File::getName));

      for (File file : files) {
        System.err.println();
        System.err.println("════ " + file.getAbsolutePath() + " ════");
        cat(file);
      }
    }
    catch (Throwable t) {
      // the log dump must never keep us from exiting
      System.err.println("(could not dump the Tomcat logs: " + t + ")");
    }
    finally {
      System.err.flush();
    }
  }

  private static void cat(File file) {
    try (BufferedReader in = new BufferedReader(
        new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
      String line;
      while ((line = in.readLine()) != null) {
        System.err.println(line);
      }
    }
    catch (IOException e) {
      System.err.println("(could not read " + file.getAbsolutePath() + ": " + e + ")");
    }
  }
}
