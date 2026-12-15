/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.test;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Ensures the test suite has a reachable MariaDB, hermetically.
 *
 * <p>For a localhost target the suite always spins its own throwaway
 * MariaDB as a Docker container on an ephemeral port and redirects the
 * datastore at it through the {@code polywiki.db.*} system-property seam of
 * {@code HibernateDatastoreService} — never consuming whatever listens on
 * the templated port (typically the e2e database), even when it would answer
 * with the right credentials. A non-localhost target (the census container's
 * {@code db} host) is used as-is: that environment has no Docker CLI and
 * must never spawn anything.</p>
 *
 * <p>Failure modes that mean "wrong target, not missing target" fail fast:
 * credentials rejected by a foreign target, a missing {@code polywiki}
 * schema on it, a non-localhost target that is down, or Docker unusable on
 * localhost.</p>
 *
 * <p>The container is a persistent, named piece of disposable infrastructure
 * ({@code polywiki-test-db}): it survives the suite so that the next run
 * reuses it, it is visible to plain {@code docker ps / logs}, and it never
 * claims a fixed host port. The database contents, on the other hand,
 * are reset afresh every time the test suite starts.</p>
 */
public final class PolywikiTestDb {

  private static final String CONTAINER_NAME = "polywiki-test-db";
  private static final String IMAGE = "mariadb:11.4";
  private static final String SYS_PROPERTY_URL = "polywiki.db.url";
  private static final String SYS_PROPERTY_USERNAME = "polywiki.db.username";
  private static final String SYS_PROPERTY_PASSWORD = "polywiki.db.password";
  /** Pool-free probe timeouts, so a dead target fails within seconds. */
  private static final String CONNECT_TIMEOUT_MS = "3000";
  private static final String SOCKET_TIMEOUT_MS = "5000";
  /** First start initializes the datadir; a cold image pull can add more. */
  private static final long READY_DEADLINE_SECONDS = 120;

  private static final Pattern URL_PATTERN = Pattern.compile("^jdbc:(mysql|mariadb)://([^/:?]+)(?::(\\d+))?/([^?]+)");
  private static final Pattern PROPERTY_PATTERN = Pattern.compile("<property name=\"([^\"]+)\">([^<]*)</property>");

  private static boolean _ensured = false;

  private PolywikiTestDb() {
    // static-only class
  }

  /**
   * Spin the suite's own throwaway MariaDB and redirect the datastore at it
   * (create the container when absent, start it when stopped, reuse it when
   * running). A non-localhost templated target — a containerized environment
   * such as the census — is used as-is instead, since it must never spawn.
   * Idempotent: the dance runs once per JVM, before anything touches the
   * datastore.
   */
  public static synchronized void ensure() {
    if (_ensured) {
      return;
    }
    _ensured = true;
    try {
      Cfg cfg = readCfg();
      if (!isLocalhost(cfg.host)) {
        // Containerized environment (the census): the target is a compose
        // service; use it and never spawn anything.
        if (probe(cfg.url, cfg.username, cfg.password)) {
          say("using the database templated in hibernate.cfg.xml: " + cfg.host + ":" + cfg.port + "/" + cfg.database);
          return;
        }
        throw new IllegalStateException("no usable MariaDB at " + cfg.host + ":" + cfg.port
            + " and the target is not localhost — the suite only spins its own container for localhost."
            + " Start the database or fix the DB_* environment.");
      }
      // Localhost: always spin the suite's own throwaway MariaDB — the
      // templated port stays untouched, even when something there would
      // answer with the right credentials (typically the e2e database).
      if (!dockerAvailable()) {
        throw new IllegalStateException("the suite spins its own MariaDB container and Docker is not usable —"
            + " start Docker, or point the test configuration at a reachable non-localhost target");
      }
      int port = ensureContainer();
      waitReady(cfg, port);
      cfg = cfg.redirected(port);
      reset(cfg);
      System.setProperty(SYS_PROPERTY_URL, cfg.url);
      System.setProperty(SYS_PROPERTY_USERNAME, cfg.username);
      System.setProperty(SYS_PROPERTY_PASSWORD, cfg.password);
      say("using the self-spun MariaDB '" + CONTAINER_NAME + "' on 127.0.0.1:" + cfg.port
          + " with a reset schema (datastore redirected through the " + SYS_PROPERTY_URL
          + ".* system-property seam)");
    }
    catch (RuntimeException e) {
      throw e;
    }
    catch (Exception e) {
      throw new RuntimeException("PolywikiTestDb could not ensure a database for the suite", e);
    }
  }

  //
  // Configuration
  //

  /** The datastore target as templated into the processed test config. */
  private static final class Cfg {
    final String url;
    final String host;
    final int port;
    final String database;
    final String username;
    final String password;

    Cfg(String url, String host, int port, String database, String username, String password) {
      this.url = url;
      this.host = host;
      this.port = port;
      this.database = database;
      this.username = username;
      this.password = password;
    }

    /**
     * The same settings, retargeted at the self-spun container: the
     * templated host:port of the URL is swapped for 127.0.0.1:port, keeping
     * scheme and query.
     */
    Cfg redirected(int port) {
      return new Cfg(swapHostPort(url, "127.0.0.1", port), "127.0.0.1", port, database, username, password);
    }
  }

  /**
   * Parse the connection settings out of the processed
   * {@code hibernate.cfg.xml} on the classpath — the single source of truth,
   * already carrying whatever DB_* templating resolved to.
   */
  private static Cfg readCfg() throws Exception {
    InputStream in = PolywikiTestDb.class.getResourceAsStream("/hibernate.cfg.xml");
    if (in == null) {
      throw new IllegalStateException("hibernate.cfg.xml is not on the test classpath");
    }
    String xml = new String(in.readAllBytes(), StandardCharsets.UTF_8);
    String url = xmlProperty(xml, "hibernate.connection.url");
    String username = xmlProperty(xml, "hibernate.connection.username");
    String password = xmlProperty(xml, "hibernate.connection.password");
    if (url.contains("@DB_") || username.contains("@DB_")) {
      throw new IllegalStateException(
          "hibernate.cfg.xml on the classpath still carries unresolved @FOO@ tokens — run the gradle resource processing");
    }
    Matcher matcher = URL_PATTERN.matcher(url);
    if (!matcher.find()) {
      throw new IllegalStateException("cannot parse the datastore URL: " + url);
    }
    int port = matcher.group(3) != null ? Integer.parseInt(matcher.group(3)) : 3306;
    return new Cfg(url, matcher.group(2), port, matcher.group(4), username, password);
  }

  private static String xmlProperty(String xml, String name) {
    Matcher matcher = PROPERTY_PATTERN.matcher(xml);
    while (matcher.find()) {
      if (name.equals(matcher.group(1))) {
        // The cfg is XML: unescape the predefined entities (&amp; in URLs).
        return matcher.group(2).trim()
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&quot;", "\"")
            .replace("&apos;", "'")
            .replace("&amp;", "&");
      }
    }
    throw new IllegalStateException(name + " missing from hibernate.cfg.xml");
  }

  /** Rewrite the host:port of a JDBC URL, preserving scheme and query. */
  private static String swapHostPort(String url, String host, int port) {
    return url.replaceFirst("^jdbc:(mysql|mariadb)://[^/:?]+(?::\\d+)?/", "jdbc:mysql://" + host + ":" + port + "/");
  }

  //
  // Probe
  //

  /**
   * Try the target as-is. True = usable. False = nothing usable there — the
   * caller fails fast on a non-localhost target. A wrong target (credentials
   * rejected, schema missing) throws instead of probing on.
   */
  private static boolean probe(String url, String username, String password) throws Exception {
    try (Connection connection = connect(url, username, password)) {
      try (Statement statement = connection.createStatement(); ResultSet rs = statement.executeQuery("SELECT 1")) {
        rs.next();
      }
      return true;
    }
    catch (SQLException e) {
      String sqlState = e.getSQLState();
      String message = e.getMessage() == null ? "" : e.getMessage();
      if ("28000".equals(sqlState) || message.contains("Access denied")) {
        throw new IllegalStateException(
            "something listens on the templated database target but rejects the polywiki credentials (" + message
                + ") — it is not the test database; fix the credentials or free the port",
            e);
      }
      if (message.contains("Unknown database")) {
        throw new IllegalStateException(
            "a MariaDB answers on the templated target but has no polywiki schema (" + message
                + ") — create it or point the test configuration elsewhere",
            e);
      }
      // Connection refused, timeout, link failure: an absent target.
      return false;
    }
  }

  private static Connection connect(String url, String username, String password) throws SQLException {
    Properties properties = new Properties();
    properties.setProperty("user", username);
    properties.setProperty("password", password);
    properties.setProperty("connectTimeout", CONNECT_TIMEOUT_MS);
    properties.setProperty("socketTimeout", SOCKET_TIMEOUT_MS);
    return DriverManager.getConnection(url, properties);
  }

  private static boolean isLocalhost(String host) {
    return "localhost".equals(host) || "127.0.0.1".equals(host) || "::1".equals(host);
  }

  //
  // Docker
  //

  private static boolean dockerAvailable() {
    return run(30, "docker", "version", "--format", "{{.Server.Version}}") != null;
  }

  /**
   * Make sure the named container runs, creating it when absent and starting
   * it when stopped, and return the ephemeral host port mapped to 3306.
   */
  private static int ensureContainer() throws Exception {
    String state = run(30, "docker", "inspect", "-f", "{{.State.Running}}", CONTAINER_NAME);
    if (state == null) {
      say("spawning a throwaway MariaDB container '" + CONTAINER_NAME + "' (" + IMAGE
          + ", ephemeral host port) — the first start initializes the datadir, this can take a minute");
      // -p 127.0.0.1::3306: an ephemeral port, bound to the loopback only.
      String id = run(300, "docker", "run", "-d", "--name", CONTAINER_NAME,
          "-e", "MARIADB_ROOT_PASSWORD=polywiki",
          "-e", "MARIADB_DATABASE=polywiki",
          "-e", "MARIADB_USER=polywiki",
          "-e", "MARIADB_PASSWORD=polywiki",
          "-p", "127.0.0.1::3306",
          IMAGE);
      if (id == null) {
        throw new IllegalStateException("could not run the " + IMAGE + " container '"
            + CONTAINER_NAME + "' (image pull may have failed) — run it by hand to see why");
      }
    }
    else if (!state.trim().equals("true")) {
      say("starting the existing '" + CONTAINER_NAME + "' container");
      run(60, "docker", "start", CONTAINER_NAME);
    }
    String portLine = run(30, "docker", "port", CONTAINER_NAME, "3306/tcp");
    if (portLine == null || portLine.isBlank()) {
      throw new IllegalStateException("cannot read the mapped port of '" + CONTAINER_NAME + "' — check docker port");
    }
    // "127.0.0.1:49153" (possibly several lines; they share the same port here).
    String line = portLine.trim().lines().reduce((first, second) -> second).orElse(portLine.trim());
    int colon = line.lastIndexOf(':');
    if (colon < 0) {
      throw new IllegalStateException("cannot parse the mapped port from: " + line);
    }
    return Integer.parseInt(line.substring(colon + 1).trim());
  }

  /**
   * Poll the container until the server answers a plain SELECT 1. States
   * that will never turn into readiness (credentials rejected, schema
   * missing) fail fast instead of burning the deadline.
   */
  private static void waitReady(Cfg cfg, int port) throws Exception {
    String url = swapHostPort(cfg.url, "127.0.0.1", port);
    long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(READY_DEADLINE_SECONDS);
    while (System.nanoTime() < deadline) {
      try (Connection connection = connect(url, cfg.username, cfg.password)) {
        try (Statement statement = connection.createStatement(); ResultSet rs = statement.executeQuery("SELECT 1")) {
          rs.next();
          return;
        }
      }
      catch (SQLException e) {
        String message = e.getMessage() == null ? "" : e.getMessage();
        if (message.contains("Access denied")) {
          throw new IllegalStateException("the self-spun MariaDB '" + CONTAINER_NAME
              + "' rejects the polywiki credentials (" + message + ") — check docker logs " + CONTAINER_NAME, e);
        }
        if (message.contains("Unknown database")) {
          throw new IllegalStateException("the self-spun MariaDB '" + CONTAINER_NAME + "' has no polywiki schema ("
              + message + ") — check docker logs " + CONTAINER_NAME, e);
        }
        // The entrypoint is still initializing.
      }
      TimeUnit.SECONDS.sleep(2);
    }
    throw new IllegalStateException("the self-spun MariaDB did not become ready within " + READY_DEADLINE_SECONDS
        + "s — check docker logs " + CONTAINER_NAME);
  }

  /**
   * Drop and recreate the polywiki schema, so that every suite run
   * starts from an empty database.
   *
   * Flyway migrations will recreate the schema proper, as part of the Hibernate
   * initialization code.
   */
  private static void reset(Cfg cfg) throws SQLException {
    // Connect without a default schema to drop and recreate it.
    String serverUrl = cfg.url.replaceFirst("/[^/?]*\\?", "/?");
    try (Connection connection = connect(serverUrl, cfg.username, cfg.password);
        Statement statement = connection.createStatement()) {
      statement.execute("DROP DATABASE IF EXISTS `" + cfg.database + "`");
      statement.execute("CREATE DATABASE `" + cfg.database + "`");
    }
  }

  /**
   * Run a command, returning its stdout, or null when the command could not
   * run or failed. Stderr is folded into the output for error messages.
   */
  private static String run(int timeoutSeconds, String... command) {
    try {
      ProcessBuilder builder = new ProcessBuilder(command);
      builder.redirectErrorStream(true);
      Process process = builder.start();
      String output;
      try (InputStream in = process.getInputStream()) {
        output = new String(in.readAllBytes(), StandardCharsets.UTF_8);
      }
      if (!process.waitFor(timeoutSeconds, TimeUnit.SECONDS)) {
        process.destroyForcibly();
        return null;
      }
      return process.exitValue() == 0 ? output : null;
    }
    catch (Exception e) {
      return null;
    }
  }

  //
  // Reporting
  //

  /**
   * Land in the JUnit XML/HTML reports (and any IDE console); the container
   * itself is always checkable with plain {@code docker ps}.
   */
  private static void say(String message) {
    System.out.println("[polywiki-test-db] " + message);
  }
}
