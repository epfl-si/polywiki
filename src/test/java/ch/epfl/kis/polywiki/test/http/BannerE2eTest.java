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
import java.util.Date;

import org.apache.catalina.Context;
import org.apache.catalina.startup.Tomcat;
import org.apache.catalina.loader.WebappLoader;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ch.epfl.kis.polywiki.model.Banner;
import ch.epfl.kis.polywiki.model.Page;
import ch.epfl.kis.polywiki.model.TestUser;
import ch.epfl.kis.polywiki.model.Wiki;
import ch.epfl.kis.polywiki.security.SecurityContextService;
import ch.epfl.kis.polywiki.security.TestSecurityContext;
import ch.epfl.kis.polywiki.system.Factory;
import ch.epfl.kis.polywiki.test.PolywikiTestDb;
import ch.epfl.kis.polywiki.util.DataGenerator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * End-to-end tests of the banner: a time-windowed row of the banners table
 * — inserted straight through the datastore, since there is no back-office
 * form yet — must render at the top of the front-office pages through the
 * WebViewService.getBanner() hook of the web2010 template, and the
 * selection rule is the one BannerService.current() implements: of the
 * banners matching the current time, the one with the highest id wins. The
 * webapp shares this JVM's datastore (see EmbeddedTomcatTest for the boot
 * mechanics); the `banner` table is cleared before every test because the
 * suite's MariaDB container is reused across runs.
 */
public class BannerE2eTest {

  private static final Path EXPLODED_WAR =
      Path.of("build", "classes", "artifacts", "polywiki", "exploded", "polywiki.war");

  private static final HttpClient _client = HttpClient.newBuilder()
      .connectTimeout(Duration.ofSeconds(10))
      .followRedirects(HttpClient.Redirect.NEVER)
      .build();

  private static Tomcat _tomcat;
  private static int _port;
  private static Wiki _wiki;
  private static Page _page;

  static {
    // The suite's hermetic MariaDB; the webapp connects through the seam.
    PolywikiTestDb.ensure();
  }

  @BeforeAll
  static void bootTomcat() throws Exception {
    Tomcat tomcat = new Tomcat();
    tomcat.setBaseDir(Files.createTempDirectory("polywiki-banner-tomcat").toString());
    tomcat.setPort(0);
    tomcat.getConnector();
    Context context = tomcat.addWebapp("", EXPLODED_WAR.toAbsolutePath().toString());
    // Parent-first classloading: the webapp shares this JVM's booted
    // singletons — the datastore the suite built from the resolved test cfg
    // through the polywiki.db.* seam (same mechanics as EmbeddedTomcatTest).
    WebappLoader loader = new WebappLoader();
    loader.setDelegate(true);
    context.setLoader(loader);
    tomcat.start();
    _port = tomcat.getConnector().getLocalPort();
    _tomcat = tomcat;

    // A public wiki with a page, so the banner can be asserted on a live
    // wiki page too (private wikis answer 404 by design).
    TestSecurityContext securityContext = new TestSecurityContext("bannerposter", 1, null, "127.0.0.1");
    securityContext.setPrincipal(new TestUser("bannerposter"));
    SecurityContextService.setSecurityContext(securityContext);
    _wiki = DataGenerator.insertPublicWiki();
    _page = DataGenerator.insertPage(_wiki);
  }

  @AfterAll
  static void stopTomcat() throws Exception {
    SecurityContextService.removeSecurityContext();
    if (_tomcat != null) {
      _tomcat.stop();
      _tomcat.destroy();
    }
  }

  @BeforeEach
  void clearBanners() {
    // The suite's MariaDB container is reused across runs: stale rows (and
    // their ever-growing auto-increment ids) must not leak into the
    // highest-id-wins expectations.
    Factory.datastore().deleteAll(Banner.class);
  }

  @Test
  void activeBannerShowsOnTheHomepage() throws Exception {
    insertBanner("Scheduled maintenance tonight from 22:00 to 23:00", "notice", hoursFromNow(-1), hoursFromNow(1));

    HttpResponse<byte[]> response = get("/");
    assertEquals(200, response.statusCode(), "the home page");
    assertTrue(bodyOf(response)
            .contains("<div class=\"banner notice\">Scheduled maintenance tonight from 22:00 to 23:00</div>"),
        "the active banner renders at the top of the page");
  }

  @Test
  void expiredAndFutureBannersDoNotShow() throws Exception {
    insertBanner("This one is over", "alert", hoursFromNow(-2), hoursFromNow(-1));
    insertBanner("This one is not yet", "alert", hoursFromNow(1), hoursFromNow(2));

    assertFalse(bodyOf(get("/")).contains("class=\"banner"),
        "no banner renders outside the time windows");
  }

  @Test
  void theHighestIdActiveBannerWins() throws Exception {
    insertBanner("Older announcement", "notice", hoursFromNow(-1), hoursFromNow(1));
    insertBanner("Newer announcement wins", "alert", hoursFromNow(-1), hoursFromNow(1));

    String body = bodyOf(get("/"));
    assertTrue(body.contains("<div class=\"banner alert\">Newer announcement wins</div>"),
        "the highest-id active banner is the one displayed");
    assertFalse(body.contains("Older announcement"), "the lower-id banner is not displayed");
  }

  @Test
  void bannerShowsOnLiveWikiPagesAndEscapesItsMessage() throws Exception {
    // The message is operator-provided through SQL: it renders as escaped
    // plain text with newlines kept, never as raw HTML.
    insertBanner("<b>Planned works</b>\nCheck the status page", "alert", hoursFromNow(-1), hoursFromNow(1));

    HttpResponse<byte[]> response = get("/" + _wiki.getName() + "/" + _page.getName());
    assertEquals(200, response.statusCode(), "the live wiki page");
    String body = bodyOf(response);
    assertTrue(body.contains("<div class=\"banner alert\">&lt;b&gt;Planned works&lt;/b&gt;<br/>Check the status page</div>"),
        "the banner renders on the live wiki page, escaped");
    assertFalse(body.contains("<b>Planned works</b>"), "the raw message is not injected as HTML");
  }

  private static void insertBanner(String message, String style, Date start, Date end) {
    Banner banner = new Banner();
    banner.setMessage(message);
    banner.setStyle(style);
    banner.setStart(start);
    banner.setEnd(end);
    Factory.datastore().insert(banner);
  }

  private static Date hoursFromNow(int hours) {
    return new Date(System.currentTimeMillis() + hours * 3600_000L);
  }

  private static String bodyOf(HttpResponse<byte[]> response) {
    return new String(response.body(), StandardCharsets.UTF_8);
  }

  private HttpResponse<byte[]> get(String path) throws Exception {
    HttpRequest request = HttpRequest.newBuilder(URI.create("http://localhost:" + _port + path))
        .timeout(Duration.ofSeconds(30))
        .GET()
        .build();
    return _client.send(request, HttpResponse.BodyHandlers.ofByteArray());
  }
}
