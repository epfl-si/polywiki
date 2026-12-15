/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.test;

import com.unboundid.ldap.sdk.*;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.Properties;
import java.util.concurrent.TimeUnit;

/**
 * Ensures the test suite has a reachable OpenLDAP, hermetically.
 *
 * <p>The suite always spins its own throwaway OpenLDAP as a Docker container
 * on an ephemeral port, seeded with an EPFL-shaped directory tree
 * ({@code o=epfl,c=ch} with the {@code users}, {@code guests}, {@code services}
 * and {@code groups} branches the app's LDAP code hardcodes). The production
 * directory templated into the configuration ({@code scoldap.epfl.ch}) is a
 * constant in every environment and never carries the seed entries the LDAP
 * tests assert on — so, unlike the database target (whose census container is
 * schema-compatible and usable as-is), the configured target is never used:
 * Docker unusable means fail fast.</p>
 *
 * <p>Anonymous access mirrors production (the app connects with an empty
 * {@code ldap.username}): the seed ACLs grant anonymous read of the tree,
 * while password hashes stay hidden as on the real directory. The image's
 * memberof overlay publishes {@code memberOf} on the seeded users, so the
 * {@code LdapUser.getGroups()} path is exercised for real.</p>
 *
 * <p>The container is a persistent, named piece of disposable infrastructure
 * ({@code polywiki-test-ldap}): it survives the suite so that the next run
 * reuses it, it is visible to plain {@code docker ps / logs}, and it never
 * claims a fixed host port. The tests never write to the directory, so —
 * unlike the database — no per-run reset is needed; when the seed LDIFs
 * change, their content hash (stamped on the container) recreates it.</p>
 *
 * <p>The tests point the app's LDAP layer at the container by constructing an
 * {@link LdapConnector} from the accessors below: the connector keeps its
 * connection settings in static fields, so the construction re-points the
 * whole JVM — the singleton of {@code LdapConnectorFactory} and therefore the
 * LDAP services connect to the container from then on.</p>
 */
public final class PolywikiTestLdap {

  private static final String CONTAINER_NAME = "polywiki-test-ldap";
  private static final String IMAGE = "vegardit/openldap:2.6.10";
  /** Seed LDIFs mounted over the image's first-init files. */
  private static final String SEED_RESOURCE_DIR = "/polywiki-test-ldap";
  private static final String[] SEED_FILES = {"init_org_tree.ldif", "init_org_entries.ldif", "init_mdb_acls.ldif"};
  private static final String SEED_LABEL = "polywiki.test.seed";
  private static final String ORGANIZATION_DN = "o=epfl,c=ch";
  private static final String ADMIN_DN = "uid=admin," + ORGANIZATION_DN;
  private static final String ADMIN_PASSWORD = "polywiki";
  /** First start initializes the directory; a cold image pull can add more. */
  private static final long READY_DEADLINE_SECONDS = 120;

  private static boolean _ensured = false;
  private static String _host;
  private static int _port;
  private static String _username;
  private static String _password;
  private static String[] _organizations;

  private PolywikiTestLdap() {
    // static-only class
  }

  /**
   * Spin the suite's own throwaway OpenLDAP (create the container when
   * absent or stale, start it when stopped, reuse it when running).
   * Idempotent: the dance runs once per JVM.
   */
  public static synchronized void ensure() {
    if (_ensured) {
      return;
    }
    _ensured = true;
    try {
      readConfig();
      if (!dockerAvailable()) {
        throw new IllegalStateException("the suite spins its own OpenLDAP container and Docker is not usable —"
            + " start Docker (the production directory in ldap.host is never used by the tests)");
      }
      int port = ensureContainer();
      waitReady(port);
      _host = "127.0.0.1";
      _port = port;
      say("using the self-spun OpenLDAP '" + CONTAINER_NAME + "' on 127.0.0.1:" + port
          + " seeded with the " + ORGANIZATION_DN + " tree");
    }
    catch (RuntimeException e) {
      throw e;
    }
    catch (Exception e) {
      throw new RuntimeException("PolywikiTestLdap could not ensure a directory for the suite", e);
    }
  }

  //
  // Accessors
  //

  /** The host of the seeded container. {@link #ensure()} must have run. */
  public static String host() {
    return _host;
  }

  /** The ephemeral port of the seeded container. {@link #ensure()} must have run. */
  public static int port() {
    return _port;
  }

  /** The configured bind credentials (empty: anonymous, like production). */
  public static String username() {
    return _username;
  }

  /** The configured bind credentials (empty: anonymous, like production). */
  public static String password() {
    return _password;
  }

  /**
   * The configured search organizations ({@code ldap.organizations.*}), the
   * same array {@code Constants.LDAP_ORGANIZATIONS} carries.
   */
  public static String[] organizations() {
    return _organizations;
  }

  //
  // Configuration
  //

  /**
   * Parse the LDAP settings out of {@code polywiki.application.properties} on
   * the classpath — the same source of truth the app's {@code Constants} read:
   * organizations and credentials are the configured ones, only the target
   * itself is always the self-spun container.
   */
  private static void readConfig() throws Exception {
    InputStream in = PolywikiTestLdap.class.getResourceAsStream("/polywiki.application.properties");
    if (in == null) {
      throw new IllegalStateException("polywiki.application.properties is not on the test classpath");
    }
    Properties properties = new Properties();
    properties.load(in);

    _username = properties.getProperty("ldap.username", "").trim();
    _password = properties.getProperty("ldap.password", "").trim();

    java.util.List<String> organizations = new java.util.ArrayList<>();
    for (int i = 1; ; i++) {
      String organization = properties.getProperty("ldap.organizations." + i);
      if (organization == null) {
        break;
      }
      organizations.add(organization.trim());
    }
    if (organizations.isEmpty()) {
      throw new IllegalStateException("no ldap.organizations.* configured in polywiki.application.properties");
    }
    _organizations = organizations.toArray(new String[0]);
  }

  //
  // Docker
  //

  private static boolean dockerAvailable() {
    return run(30, "docker", "version", "--format", "{{.Server.Version}}") != null;
  }

  /**
   * Make sure the named container runs, creating it when absent or stale
   * (seed changed) and starting it when stopped, and return the ephemeral
   * host port mapped to 389.
   */
  private static int ensureContainer() throws Exception {
    String state = run(30, "docker", "inspect", "-f",
        "{{.State.Running}} {{index .Config.Labels \"" + SEED_LABEL + "\"}}", CONTAINER_NAME);
    String seedHash = seedHash();
    boolean present = state != null;
    boolean running = present && state.trim().startsWith("true");
    boolean stale = present && !state.trim().endsWith(" " + seedHash);

    if (stale) {
      say("removing the stale '" + CONTAINER_NAME + "' container (seed changed)");
      run(60, "docker", "rm", "-f", CONTAINER_NAME);
      present = false;
      running = false;
    }

    if (!present) {
      say("spawning a throwaway OpenLDAP container '" + CONTAINER_NAME + "' (" + IMAGE
          + ", ephemeral host port) — the first start initializes the directory, this can take a minute");
      java.util.List<String> command = new java.util.ArrayList<>(java.util.List.of(
          "docker", "run", "-d", "--name", CONTAINER_NAME,
          "-e", "LDAP_INIT_ORG_DN=" + ORGANIZATION_DN,
          "-e", "LDAP_INIT_ORG_NAME=EPFL",
          "-e", "LDAP_INIT_ROOT_USER_DN=" + ADMIN_DN,
          "-e", "LDAP_INIT_ROOT_USER_PW=" + ADMIN_PASSWORD,
          "--label", SEED_LABEL + "=" + seedHash,
          "-p", "127.0.0.1::389"));
      command.addAll(java.util.List.of(mountSeed()));
      command.add(IMAGE);
      String id = run(300, command.toArray(new String[0]));
      if (id == null) {
        throw new IllegalStateException("could not run the " + IMAGE + " container '"
            + CONTAINER_NAME + "' (image pull may have failed) — run it by hand to see why");
      }
    }
    else if (!running) {
      say("starting the existing '" + CONTAINER_NAME + "' container");
      run(60, "docker", "start", CONTAINER_NAME);
    }
    String portLine = run(30, "docker", "port", CONTAINER_NAME, "389/tcp");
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
   * Copy the seed LDIFs to a fresh host directory (docker needs real paths to
   * bind-mount) and return the {@code -v} arguments mounting each over the
   * image's first-init file.
   */
  private static String[] mountSeed() throws Exception {
    Path dir = Files.createTempDirectory("polywiki-test-ldap");
    String[] mounts = new String[SEED_FILES.length * 2];
    for (int i = 0; i < SEED_FILES.length; i++) {
      String name = SEED_FILES[i];
      try (InputStream in = PolywikiTestLdap.class.getResourceAsStream(SEED_RESOURCE_DIR + "/" + name)) {
        if (in == null) {
          throw new IllegalStateException(SEED_RESOURCE_DIR + "/" + name + " is not on the test classpath");
        }
        Files.copy(in, dir.resolve(name));
      }
      mounts[2 * i] = "-v";
      mounts[2 * i + 1] = dir.resolve(name) + ":/opt/ldifs/" + name + ":ro";
    }
    return mounts;
  }

  /** SHA-256 over the seed LDIFs, stamped on the container for staleness. */
  private static String seedHash() throws Exception {
    MessageDigest digest = MessageDigest.getInstance("SHA-256");
    for (String name : SEED_FILES) {
      digest.update(name.getBytes(StandardCharsets.UTF_8));
      try (InputStream in = PolywikiTestLdap.class.getResourceAsStream(SEED_RESOURCE_DIR + "/" + name)) {
        if (in == null) {
          throw new IllegalStateException(SEED_RESOURCE_DIR + "/" + name + " is not on the test classpath");
        }
        digest.update(in.readAllBytes());
      }
    }
    return HexFormat.of().formatHex(digest.digest());
  }

  //
  // Readiness
  //

  /**
   * Poll the container until it answers an anonymous seed lookup. A container
   * that exited (broken init, e.g. a bad LDIF) fails fast instead of burning
   * the deadline.
   */
  private static void waitReady(int port) throws Exception {
    long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(READY_DEADLINE_SECONDS);
    while (System.nanoTime() < deadline) {
      String state = run(30, "docker", "inspect", "-f", "{{.State.Running}}", CONTAINER_NAME);
      if (state == null || !state.trim().equals("true")) {
        throw new IllegalStateException("the self-spun OpenLDAP '" + CONTAINER_NAME
            + "' exited during initialization — check docker logs " + CONTAINER_NAME);
      }
      if (ready(port)) {
        return;
      }
      // The entrypoint is still initializing.
      TimeUnit.SECONDS.sleep(2);
    }
    throw new IllegalStateException("the self-spun OpenLDAP did not become ready within " + READY_DEADLINE_SECONDS
        + "s — check docker logs " + CONTAINER_NAME);
  }

  /** True when an anonymous search finds a seeded group (production access). */
  private static boolean ready(int port) {
    LDAPConnection connection = new LDAPConnection();
    try {
      LDAPConnectionOptions options = connection.getConnectionOptions();
      options.setConnectTimeoutMillis(3000);
      connection.setConnectionOptions(options);
      connection.connect("127.0.0.1", port);
      SearchResult result = connection.search("ou=groups," + ORGANIZATION_DN, SearchScope.SUB,
          "(uniqueIdentifier=555555)", "cn");
      return !result.getSearchEntries().isEmpty();
    }
    catch (LDAPException e) {
      return false;
    }
    finally {
      connection.close();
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
    System.out.println("[polywiki-test-ldap] " + message);
  }
}
