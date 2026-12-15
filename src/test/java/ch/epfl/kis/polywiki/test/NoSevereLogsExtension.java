/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.test;

import java.util.ArrayList;
import java.util.List;

import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.core.LogEvent;
import org.apache.logging.log4j.core.Logger;
import org.apache.logging.log4j.core.appender.AbstractAppender;
import org.apache.logging.log4j.core.config.Property;
import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;

/**
 * We want the test suite to fail if Tomcat logged with SEVERE level.
 *
 * A capturing log4j2 appender is attached to the root logger for the
 * duration of each test and the test fails if anything logged ERROR
 * or FATAL. Unlike the docker grep, it fails the test that *caused*
 * the log line.
 *
 * <p>Opt-in: annotate the app-booting test classes with
 * {@code @ExtendWith(NoSevereLogsExtension.class)}. Tests that exercise
 * error paths on purpose belong on this list only once their expected
 * severe lines are filtered out.</p>
 */
public class NoSevereLogsExtension implements BeforeEachCallback, AfterEachCallback {

  private CapturingAppender _appender;

  @Override
  public void beforeEach(ExtensionContext context) {
    _appender = new CapturingAppender();
    _appender.start();
    rootLogger().addAppender(_appender);
  }

  @Override
  public void afterEach(ExtensionContext context) {
    rootLogger().removeAppender(_appender);
    _appender.stop();

    List<LogEvent> severe = new ArrayList<LogEvent>();
    for (LogEvent event : _appender.events()) {
      if (event.getLevel() == Level.ERROR || event.getLevel() == Level.FATAL) {
        severe.add(event);
      }
    }
    if (severe.isEmpty()) {
      return;
    }
    StringBuilder report = new StringBuilder();
    report.append(severe.size()).append(" severe log line(s) during ")
        .append(context.getRequiredTestClass().getSimpleName()).append(':');
    for (LogEvent event : severe) {
      report.append("\n  [").append(event.getLevel()).append("] ").append(event.getLoggerName()).append(" - ")
          .append(event.getMessage().getFormattedMessage());
      if (event.getThrown() != null) {
        report.append(" (").append(event.getThrown()).append(')');
      }
    }
    throw new AssertionError(report.toString());
  }

  private Logger rootLogger() {
    return (Logger) LogManager.getRootLogger();
  }

  /** Collects every event the loggers send while attached. */
  private static class CapturingAppender extends AbstractAppender {

    private final List<LogEvent> _events = new ArrayList<LogEvent>();

    CapturingAppender() {
      super("NoSevereLogsCapture", null, null, true, Property.EMPTY_ARRAY);
    }

    @Override
    public void append(LogEvent event) {
      // The event is reused by the loggers: keep an immutable copy.
      synchronized (_events) {
        _events.add(event.toImmutable());
      }
    }

    List<LogEvent> events() {
      synchronized (_events) {
        return new ArrayList<LogEvent>(_events);
      }
    }
  }
}
