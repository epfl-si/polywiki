/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.test.http;

import java.net.CookieManager;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.catalina.Context;
import org.apache.catalina.startup.Tomcat;
import org.apache.catalina.loader.WebappLoader;
import org.apache.tomcat.util.descriptor.web.FilterDef;
import org.apache.tomcat.util.descriptor.web.FilterMap;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import ch.epfl.kis.core.ldap.LdapConnector;
import ch.epfl.kis.polywiki.model.Comment;
import ch.epfl.kis.polywiki.model.EntraIdUser;
import ch.epfl.kis.polywiki.model.Page;
import ch.epfl.kis.polywiki.model.PageArchive;
import ch.epfl.kis.polywiki.model.Wiki;
import ch.epfl.kis.polywiki.role.ObjectRole;
import ch.epfl.kis.polywiki.security.SecurityContextService;
import ch.epfl.kis.polywiki.security.TestSecurityContext;
import ch.epfl.kis.polywiki.service.LdapGroupService;
import ch.epfl.kis.polywiki.service.LdapUserService;
import ch.epfl.kis.polywiki.service.PageArchiveService;
import ch.epfl.kis.polywiki.service.PageService;
import ch.epfl.kis.polywiki.service.SecurityService;
import ch.epfl.kis.polywiki.service.WikiService;
import ch.epfl.kis.polywiki.system.Factory;
import ch.epfl.kis.polywiki.test.PolywikiTestDb;
import ch.epfl.kis.polywiki.test.PolywikiTestLdap;
import ch.epfl.kis.polywiki.util.DataGenerator;
import ch.epfl.kis.polywiki.util.StringUtil;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * End-to-end tests over the write parts of the web app: the HTTP client logs
 * in through the forged-session filter ({@link TestLoginFilter}, the
 * stand-in for the provisioned OIDC IdP), then drives the form flows — GET
 * renders the form (the {@link ch.epfl.kis.polywiki.form.Form} family
 * against its JSP), POST carries the CSRF token back — and each test asserts
 * both the HTTP behavior (statuses, redirects, re-rendered errors) and the
 * datastore side effects. The webapp shares this JVM's datastore (see
 * {@link EmbeddedTomcatTest} for the boot mechanics), so the asserts read
 * through the services.
 *
 * <p>Covered: {@link ch.epfl.kis.polywiki.form.PageForm} (insert + update
 * modes, including the prefill from the object and the validation-error
 * re-render), {@link ch.epfl.kis.polywiki.form.WikiForm},
 * {@link ch.epfl.kis.polywiki.form.CommentForm},
 * {@link ch.epfl.kis.polywiki.form.ObjectRoleForm} (its principal resolved
 * through the suite's LDAP container), {@link ch.epfl.kis.polywiki.form.WikiAdvancedForm},
 * {@link ch.epfl.kis.polywiki.form.SubscriptionForm} (render only: its POST
 * would send a real confirmation email through the production SMTP host, so
 * the write stays with the manual runbook until the suite gains an SMTP
 * stub), the CSRF token machinery (single-name and random token-N names),
 * the {@link ch.epfl.kis.polywiki.validator.Validator} population of the
 * models and the PageService/WikiService/CommentService write paths with
 * their archive side effects.</p>
 */
public class FormsE2eTest {

  private static final Path EXPLODED_WAR =
      Path.of("build", "classes", "artifacts", "polywiki", "exploded", "polywiki.war");

  /** The forged principal: an Entra ID user, exactly what a real callback would store. */
  private static final String USER_NAME = "testpilot";
  private static final long USER_ID = 424242L;

  /**
   * The CSRF token hidden input: the fixed name (single-token controllers)
   * or a random token-N name (multiple-token controllers like the page ones).
   */
  private static final Pattern TOKEN_INPUT =
      Pattern.compile("<input type=\"hidden\" name=\"(a6Token|token-[0-9a-zA-Z]+)\" value=\"([^\"]*)\"");

  private static Tomcat _tomcat;
  private static int _port;
  private static Wiki _wiki;
  private static Page _page;

  static {
    // The suite's hermetic MariaDB; the webapp connects through the seam.
    PolywikiTestDb.ensure();
    // The objectRole flow resolves its principal through the directory.
    PolywikiTestLdap.ensure();
  }

  @BeforeAll
  static void bootTomcat() throws Exception {
    Tomcat tomcat = new Tomcat();
    tomcat.setBaseDir(Files.createTempDirectory("polywiki-form-write-tomcat").toString());
    tomcat.setPort(0);
    tomcat.getConnector();
    Context context = tomcat.addWebapp("", EXPLODED_WAR.toAbsolutePath().toString());
    // Parent-first classloading: the webapp shares this JVM's booted
    // singletons — the datastore the suite built from the resolved test cfg
    // through the polywiki.db.* seam (same mechanics as EmbeddedTomcatTest).
    WebappLoader loader = new WebappLoader();
    loader.setDelegate(true);
    context.setLoader(loader);

    // The forged-login filter runs ahead of every web.xml filter — the
    // SecurityContextFilter and the (unconfigured, pass-through) OIDC
    // filters — so the write paths see the session state a real login
    // would have left.
    FilterDef loginFilter = new FilterDef();
    loginFilter.setFilterName("TestLoginFilter");
    loginFilter.setFilterClass(TestLoginFilter.class.getName());
    context.addFilterDef(loginFilter);
    FilterMap loginMapping = new FilterMap();
    loginMapping.setFilterName("TestLoginFilter");
    loginMapping.addURLPattern("/*");
    context.addFilterMapBefore(loginMapping);

    tomcat.start();
    _port = tomcat.getConnector().getLocalPort();
    _tomcat = tomcat;

    // The LDAP seam (the LdapConnectorTest idiom): force the service statics
    // to load with the production target, then aim the whole JVM at the
    // seeded container — the last constructor wins, and the singleton-backed
    // services follow it at connect time.
    new LdapUserService();
    LdapGroupService.instance();
    new LdapConnector(PolywikiTestLdap.host(), PolywikiTestLdap.port(), 3,
        PolywikiTestLdap.username(), PolywikiTestLdap.password(), PolywikiTestLdap.organizations());

    // Seed through the services as the very principal the HTTP client will
    // forge (same class, same name): the wiki-insert listener grants the
    // creator the administrator ObjectRole and creates the homepage, which
    // is what authorizes every seeded write path.
    TestSecurityContext securityContext = new TestSecurityContext(USER_NAME, USER_ID, null, "127.0.0.1");
    EntraIdUser user = new EntraIdUser(USER_NAME);
    user.setId(USER_ID);
    securityContext.setPrincipal(user);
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

  @Test
  void pageInsertRoundTripPersistsThePage() throws Exception {
    HttpClient client = newClient();
    String pageName = "e2e-insert-" + StringUtil.randomString(8).toLowerCase();

    HttpResponse<String> form = get(client, "/private/page/insert.go?wikiId=" + _wiki.getId());
    assertEquals(200, form.statusCode(), "the page insert form renders");
    assertTrue(form.body().contains("name=\"pageForm\""), "the PageForm markup");
    assertTrue(form.body().contains("name=\"title\"") && form.body().contains("name=\"content\""),
        "the title and content fields");
    String[] token = tokenOf(form.body(), "page insert form");

    HttpResponse<String> submit = post(client, "/private/page/insert.go", params(
        token[0], token[1],
        "wikiId", String.valueOf(_wiki.getId()),
        "name", pageName,
        "title", "Inserted by the e2e run",
        "content", "A page born from an HTTP form post.",
        "saveAndClose", "1"));
    assertEquals(302, submit.statusCode(), "the insert redirects on success");
    assertTrue(locationOf(submit).contains("/" + _wiki.getName() + "/" + pageName),
        "the redirect lands on the new page: " + locationOf(submit));

    Page inserted = pageService().byNameAndWiki(pageName, _wiki);
    assertNotNull(inserted, "the page lands in the datastore");
    assertEquals("Inserted by the e2e run", inserted.getTitle(), "the posted title is persisted");
    assertTrue(inserted.getContent().contains("HTTP form post"), "the posted content is persisted");
    assertNotNull(archiveService().getLastRevision(inserted), "the insert is archived");
  }

  @Test
  void pageUpdateRoundTripPersistsTheEdit() throws Exception {
    HttpClient client = newClient();
    String originalTitle = _page.getTitle();

    HttpResponse<String> form = get(client, "/private/page/update.go?id=" + _page.getId());
    assertEquals(200, form.statusCode(), "the page update form renders");
    assertTrue(form.body().contains("name=\"pageForm\""), "the PageForm markup");
    assertTrue(form.body().contains("value=\"" + originalTitle + "\""),
        "the form is prefilled with the page's current title");
    String[] token = tokenOf(form.body(), "page update form");

    HttpResponse<String> submit = post(client, "/private/page/update.go", params(
        token[0], token[1],
        "id", String.valueOf(_page.getId()),
        "name", _page.getName(),
        "title", "Updated by the e2e run",
        "content", "The e2e update marker content.",
        "saveAndClose", "1"));
    assertEquals(302, submit.statusCode(), "the update redirects on success");
    assertTrue(locationOf(submit).contains("/" + _wiki.getName() + "/" + _page.getName()),
        "the redirect lands on the page: " + locationOf(submit));

    Page updated = pageService().get(_page.getId());
    assertEquals("Updated by the e2e run", updated.getTitle(), "the posted title is persisted");
    assertTrue(updated.getContent().contains("e2e update marker"), "the posted content is persisted");
    PageArchive lastRevision = archiveService().getLastRevision(updated);
    assertNotNull(lastRevision, "the update is archived");
  }

  @Test
  void wikiInsertRoundTripPersistsTheWiki() throws Exception {
    HttpClient client = newClient();
    String wikiName = "test-e2e-" + StringUtil.randomString(12).toLowerCase();

    HttpResponse<String> form = get(client, "/private/wiki/insert.go");
    assertEquals(200, form.statusCode(), "the wiki insert form renders");
    assertTrue(form.body().contains("name=\"wikiForm\""), "the WikiForm markup");
    assertTrue(form.body().contains("name=\"label\"") && form.body().contains("name=\"name\""),
        "the label and name fields");
    String[] token = tokenOf(form.body(), "wiki insert form");

    HttpResponse<String> submit = post(client, "/private/wiki/insert.go", params(
        token[0], token[1],
        "label", "E2E wiki",
        "name", wikiName,
        "description", "A wiki created by the e2e form run.",
        "templateId", "2",
        "themeId", "5",
        "isPublic", "true"));
    assertEquals(302, submit.statusCode(), "the insert redirects on success");
    assertTrue(locationOf(submit).contains("/private/wiki/manage.go?id="),
        "the redirect lands on the manage view: " + locationOf(submit));

    Wiki inserted = wikiService().byName(wikiName);
    assertNotNull(inserted, "the wiki lands in the datastore");
    assertEquals(USER_NAME, inserted.getUserId(), "the creator is recorded as the owner");
    assertTrue(inserted.getIsPublic(), "the posted visibility is persisted");
  }

  @Test
  void objectRoleInsertRoundTripPersistsTheRole() throws Exception {
    HttpClient client = newClient();

    HttpResponse<String> form = get(client, "/private/objectRole/insert.go?objectId=" + _wiki.getId());
    assertEquals(200, form.statusCode(), "the objectRole insert form renders");
    assertTrue(form.body().contains("name=\"objectRoleForm\""), "the ObjectRoleForm markup");
    assertTrue(form.body().contains("name=\"principalName\"") && form.body().contains("name=\"role\""),
        "the principal and role fields");
    String[] token = tokenOf(form.body(), "objectRole insert form");

    // the principal resolves through the suite's LDAP container (the seed
    // user ldap-test-user1, whose uniqueIdentifier is 111111)
    HttpResponse<String> submit = post(client, "/private/objectRole/insert.go", params(
        token[0], token[1],
        "objectId", String.valueOf(_wiki.getId()),
        "principalName", "111111",
        "role", SecurityService.ROLE_READER));
    assertEquals(302, submit.statusCode(), "the insert redirects on success");
    assertTrue(locationOf(submit).contains("/private/objectRole/list.go?objectId=" + _wiki.getId()),
        "the redirect lands on the role list: " + locationOf(submit));

    List<ObjectRole> roles = Factory.datastore().byAttribute(ObjectRole.class, "businessObjectId", _wiki.getId());
    assertTrue(roles.stream().anyMatch(role -> "111111".equals(role.getPrincipalName())
            && SecurityService.ROLE_READER.equals(role.getRole())),
        "the role is persisted with its resolved principal");
  }

  @Test
  void wikiAdvancedRoundTripPersistsTheSettings() throws Exception {
    HttpClient client = newClient();

    HttpResponse<String> form = get(client, "/private/wiki/advanced.go?id=" + _wiki.getId());
    assertEquals(200, form.statusCode(), "the wiki advanced options form renders");
    assertTrue(form.body().contains("name=\"wikiAdvancedForm\""), "the WikiAdvancedForm markup");
    assertTrue(form.body().contains("name=\"contactEmail\"") && form.body().contains("name=\"head\""),
        "the contactEmail and head fields");
    String[] token = tokenOf(form.body(), "wiki advanced form");

    HttpResponse<String> submit = post(client, "/private/wiki/advanced.go", params(
        token[0], token[1],
        "id", String.valueOf(_wiki.getId()),
        "contactEmail", "e2e-test@epfl.ch",
        "head", "The e2e head marker.",
        "footer", "The e2e footer marker."));
    assertEquals(302, submit.statusCode(), "the update redirects on success");
    assertTrue(locationOf(submit).contains("/private/wiki/manage.go?id=" + _wiki.getId()),
        "the redirect lands on the manage view: " + locationOf(submit));

    Wiki updated = wikiService().get(_wiki.getId());
    assertEquals("e2e-test@epfl.ch", updated.getContactEmail(), "the posted contact email is persisted");
    assertTrue(updated.getHead().contains("e2e head marker"), "the posted head is persisted");
    assertTrue(updated.getFooter().contains("e2e footer marker"), "the posted footer is persisted");
  }

  @Test
  void subscriptionSubmitFormRenders() throws Exception {
    HttpClient client = newClient();

    // render only: the submit POST would call
    // EmailService.sendSubscribeForWikiConfirmation, which ships through the
    // production SMTP host (mail.smtp.host = mail.epfl.ch, never re-pointed
    // by the suite) — exerting it would send real email, so the write stays
    // with the manual runbook until the suite gains an SMTP stub
    HttpResponse<String> form = get(client,
        "/public/subscription/submit.go?wikiId=" + _wiki.getId() + "&pageId=" + _page.getId());
    assertEquals(200, form.statusCode(), "the subscription form renders");
    assertTrue(form.body().contains("name=\"subscriptionForm\""), "the SubscriptionForm markup");
    assertTrue(form.body().contains("name=\"email\"") && form.body().contains("name=\"typeId\""),
        "the email and typeId fields");
    tokenOf(form.body(), "subscription form");
  }

  @Test
  void invalidPageInsertRerendersTheFormAndWritesNothing() throws Exception {
    HttpClient client = newClient();
    String pageName = "e2e-invalid-" + StringUtil.randomString(8).toLowerCase();

    HttpResponse<String> form = get(client, "/private/page/insert.go?wikiId=" + _wiki.getId());
    assertEquals(200, form.statusCode(), "the page insert form renders");
    String[] token = tokenOf(form.body(), "page insert form");

    // an empty title fails the required-attribute check
    HttpResponse<String> submit = post(client, "/private/page/insert.go", params(
        token[0], token[1],
        "wikiId", String.valueOf(_wiki.getId()),
        "name", pageName,
        "title", "",
        "content", "This content must never be persisted."));
    assertEquals(200, submit.statusCode(), "the form re-renders instead of redirecting");
    assertTrue(submit.body().contains("formErrorHeader"), "the error header is rendered");
    assertTrue(submit.body().contains("formError"), "the field error is rendered");
    assertNull(pageService().byNameAndWiki(pageName, _wiki), "nothing was written");
  }

  @Test
  void commentInsertRoundTripPersistsTheComment() throws Exception {
    HttpClient client = newClient();

    HttpResponse<String> form = get(client, "/private/comment/insert.go?pageId=" + _page.getId());
    assertEquals(200, form.statusCode(), "the comment insert form renders");
    assertTrue(form.body().contains("name=\"commentForm\""), "the CommentForm markup");
    assertTrue(form.body().contains("name=\"content\""), "the content field");
    String[] token = tokenOf(form.body(), "comment insert form");

    HttpResponse<String> submit = post(client, "/private/comment/insert.go", params(
        token[0], token[1],
        "pageId", String.valueOf(_page.getId()),
        "content", "A comment from the e2e run."));
    assertEquals(302, submit.statusCode(), "the insert redirects on success");
    assertTrue(locationOf(submit).contains("/public/comment/list.go?pageId=" + _page.getId()),
        "the redirect lands on the comment list: " + locationOf(submit));

    List<Comment> comments = Factory.datastore().byAttribute(Comment.class, "pageId", _page.getId());
    assertTrue(comments.stream().anyMatch(comment -> "A comment from the e2e run.".equals(comment.getContent())),
        "the comment is persisted");
  }

  @Test
  void commentPostWithoutTokenRerendersAndWritesNothing() throws Exception {
    HttpClient client = newClient();

    // no token parameter at all: the fresh session carries none, so the
    // token status is INVALID and the controller re-renders the form
    HttpResponse<String> submit = post(client, "/private/comment/insert.go", params(
        "pageId", String.valueOf(_page.getId()),
        "content", "This comment must never be persisted."));
    assertEquals(200, submit.statusCode(), "the missing token re-renders the form (invalid token view)");

    List<Comment> comments = Factory.datastore().byAttribute(Comment.class, "pageId", _page.getId());
    assertTrue(comments.stream().noneMatch(comment -> comment.getContent().contains("must never be persisted")),
        "nothing was written without the CSRF token");
  }

  // -------------------------------------------------------------------------
  // Plumbing
  // -------------------------------------------------------------------------

  /** A fresh client per test: its own cookie jar, so its own HTTP session. */
  private static HttpClient newClient() {
    return HttpClient.newBuilder()
        .cookieHandler(new CookieManager())
        .connectTimeout(Duration.ofSeconds(10))
        .followRedirects(HttpClient.Redirect.NEVER)
        .build();
  }

  private static HttpRequest.Builder requestBuilder(String path) {
    return HttpRequest.newBuilder(URI.create("http://localhost:" + _port + path))
        .timeout(Duration.ofSeconds(30))
        .header(TestLoginFilter.HEADER_USER, USER_NAME)
        .header(TestLoginFilter.HEADER_USER_ID, String.valueOf(USER_ID));
  }

  private static HttpResponse<String> get(HttpClient client, String path) throws Exception {
    return client.send(requestBuilder(path).GET().build(),
        HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
  }

  private static HttpResponse<String> post(HttpClient client, String path, Map<String, String> params)
      throws Exception {
    StringBuilder body = new StringBuilder();
    for (Map.Entry<String, String> entry : params.entrySet()) {
      if (body.length() > 0) {
        body.append('&');
      }
      body.append(URLEncoder.encode(entry.getKey(), StandardCharsets.UTF_8));
      body.append('=');
      body.append(URLEncoder.encode(entry.getValue(), StandardCharsets.UTF_8));
    }
    return client.send(requestBuilder(path)
            .header("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8")
            .POST(HttpRequest.BodyPublishers.ofString(body.toString(), StandardCharsets.UTF_8))
            .build(),
        HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
  }

  private static Map<String, String> params(String... keyValuePairs) {
    Map<String, String> map = new LinkedHashMap<String, String>();
    for (int i = 0; i < keyValuePairs.length; i += 2) {
      map.put(keyValuePairs[i], keyValuePairs[i + 1]);
    }
    return map;
  }

  private static String[] tokenOf(String html, String what) {
    Matcher matcher = TOKEN_INPUT.matcher(html);
    assertTrue(matcher.find(), "the " + what + " carries the CSRF token hidden input");
    return new String[] { matcher.group(1), matcher.group(2) };
  }

  private static String locationOf(HttpResponse<String> response) {
    return response.headers().firstValue("Location").orElse("");
  }

  private static PageService pageService() {
    return Factory.get(PageService.class);
  }

  private static WikiService wikiService() {
    return Factory.get(WikiService.class);
  }

  private static PageArchiveService archiveService() {
    return Factory.get(PageArchiveService.class);
  }
}
