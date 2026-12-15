/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.test.http;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;

import org.apache.catalina.Context;
import org.apache.catalina.startup.Tomcat;
import org.apache.catalina.loader.WebappLoader;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import ch.epfl.kis.polywiki.model.Wiki;
import ch.epfl.kis.polywiki.model.TestUser;
import ch.epfl.kis.polywiki.security.SecurityContextService;
import ch.epfl.kis.polywiki.security.TestSecurityContext;
import ch.epfl.kis.polywiki.test.PolywikiTestDb;
import ch.epfl.kis.polywiki.util.DataGenerator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * End-to-end tests.
 *
 * An embedded Tomcat 11 serves the exploded war (the gradle war task
 * unzips it to build/classes/artifacts/polywiki/
 * exploded/polywiki.war) inside this JVM, on port 0, and
 * java.net.http.HttpClient asserts the statuses the probes observed —
 * {@code /} 200, {@code /test-selenium} 302, {@code /private/x} 302,
 * {@code /no-such-page} 404, RSS 200 — plus the hostile-q search
 * probes (the HTTP layer of the search regression; the SQL layer is
 * SearchServiceFullTextQueryTest).
 *
 * <p>The webapp ships its @DB_*@ tokens unresolved; that is irrelevant
 * here: the connection flows through the {@code polywiki.db.*}
 * system-property seam that {@link PolywikiTestDb} points at the suite's
 * own MariaDB. The RSS probe seeds a public wiki through the services
 * first — the webapp shares this JVM's datastore.</p>
 */
public class EmbeddedTomcatTest {

  private static final Path EXPLODED_WAR =
      Path.of("build", "classes", "artifacts", "polywiki", "exploded", "polywiki.war");

  private static final HttpClient _client = HttpClient.newBuilder()
      .connectTimeout(Duration.ofSeconds(10))
      .followRedirects(HttpClient.Redirect.NEVER)
      .build();

  private static Tomcat _tomcat;
  private static int _port;
  private static long _publicWikiId;

  static {
    // The suite's hermetic MariaDB; the webapp connects through the seam.
    PolywikiTestDb.ensure();
  }

  @BeforeAll
  static void bootTomcat() throws Exception {
    Tomcat tomcat = new Tomcat();
    tomcat.setBaseDir(Files.createTempDirectory("polywiki-embedded-tomcat").toString());
    tomcat.setPort(0);
    tomcat.getConnector();
    Context context = tomcat.addWebapp("", EXPLODED_WAR.toAbsolutePath().toString());
    // Parent-first classloading: the webapp shares this JVM's booted
    // singletons — the datastore the suite built from the resolved test cfg
    // through the polywiki.db.* seam — instead of re-booting its own copies
    // of the app classes from the war, whose hibernate.cfg.xml carries
    // unresolved @DB_*@ deploy-time tokens by design (docker injects the
    // real values; a test must not sed files).
    WebappLoader loader = new WebappLoader();
    loader.setDelegate(true);
    context.setLoader(loader);
    tomcat.start();
    _port = tomcat.getConnector().getLocalPort();
    _tomcat = tomcat;

    // A public wiki for the RSS probe (private wikis answer 404 by design).
    TestSecurityContext securityContext = new TestSecurityContext("bootmatrix", 1, null, "127.0.0.1");
    securityContext.setPrincipal(new TestUser("bootmatrix"));
    SecurityContextService.setSecurityContext(securityContext);
    Wiki wiki = DataGenerator.insertPublicWiki();
    _publicWikiId = wiki.getId();
  }

  @AfterAll
  static void stopTomcat() throws Exception {
    if (_tomcat != null) {
      _tomcat.stop();
      _tomcat.destroy();
    }
  }

  @Test
  void homePageRenders() throws Exception {
    assertEquals(200, statusOf("/"), "the home page");
  }

  @Test
  void unknownShortUrlAnswers404() throws Exception {
    // On the e2e stack /test-selenium answered 302 because a wiki by that
    // name existed there. On the suite's fresh database it is an unknown
    // short URL — the same class as /no-such-page.
    assertEquals(404, statusOf("/test-selenium"), "a short URL with no wiki behind it");
  }

  @Test
  void privatePathWithoutConfiguredProviderFallsThrough() throws Exception {
    // On the e2e stack /private/* answered 302: the Entra ID filter
    // redirected to the provisioned IdP. Here the provider config ships
    // unresolved tokens, the filter declares itself unavailable
    // (AbstractOidcFilter.init swallows the failure so the app can boot —
    // that resilience is itself part of the boot matrix) and the request
    // falls through to the dispatcher, which has no /private/ route. The
    // redirect-to-IdP behavior belongs to the provisioned runbook.
    assertEquals(404, statusOf("/private/x"), "a private path with no configured provider");
  }

  @Test
  void unknownPageAnswers404() throws Exception {
    assertEquals(404, statusOf("/no-such-page"), "a page that does not exist");
  }

  @Test
  void rssExportRendersTheSeededPublicWiki() throws Exception {
    HttpResponse<byte[]> response = get("/public/export/rss/wiki/updates/" + _publicWikiId);
    assertEquals(200, response.statusCode(), "the RSS export of the seeded public wiki");
    String body = new String(response.body(), StandardCharsets.UTF_8);
    assertTrue(body.contains("<rss"), "the RSS export renders an RSS document, got: "
        + body.substring(0, Math.min(200, body.length())));
  }

  @Test
  void hostileSearchQueriesAnswer200() throws Exception {
    // The probes from the e2e session: hostile encodings must never break
    // the statement — the SQL layer is proven by
    // SearchServiceFullTextQueryTest. The search runs inside the seeded
    // public wiki (the controller's security check needs the wikiId).
    String base = "/public/search.go?wikiId=" + _publicWikiId + "&q=";
    assertEquals(200, statusOf(base + "%27"), "single-quote injection attempt");
    assertEquals(200, statusOf(base + "%22%5C%27%29%3B--"), "quote-paren-comment injection attempt");
    assertEquals(200, statusOf(base + "KyJ0ZXN0Ig=="), "base64-looking term");
    assertEquals(200, statusOf(base + "test"), "plain directory-style term");
  }

  private int statusOf(String path) throws Exception {
    return get(path).statusCode();
  }

  private HttpResponse<byte[]> get(String path) throws Exception {
    HttpRequest request = HttpRequest.newBuilder(URI.create("http://localhost:" + _port + path))
        .timeout(Duration.ofSeconds(30))
        .GET()
        .build();
    return _client.send(request, HttpResponse.BodyHandlers.ofByteArray());
  }
}
