/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.mvc.auth;

import java.io.IOException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import ch.epfl.kis.polywiki.system.oidc.OidcProviderConfig;
import ch.epfl.kis.polywiki.system.oidc.OidcProviderType;
import ch.epfl.kis.polywiki.test.BaseTest;
import ch.epfl.kis.polywiki.test.NoSevereLogsExtension;
import ch.epfl.kis.polywiki.test.mvc.MockRequest;
import ch.epfl.kis.polywiki.test.mvc.MockResponse;
import ch.epfl.kis.polywiki.test.mvc.MockSession;

import org.junit.jupiter.api.Assertions;

/**
 * The OIDC initiate probe: for each provider, initiating the flow must
 * redirect (302) to the provider's authorization endpoint with
 * response_type=code, the client id, a state and a nonce, a PKCE S256
 * challenge — and store exactly those values (plus the original URL) in the
 * session under the provider's prefix. Drives
 * {@link OidcInitiateController} directly on the servlet mocks; no Tomcat,
 * no IdP.
 *
 * <p>The configuration values come from the shipped (token-unresolved)
 * application properties, like every app-booting test: the assertions are
 * structural — the endpoint, parameter names and session contract — never
 * the concrete provider values.</p>
 */
@ExtendWith(NoSevereLogsExtension.class)
public class OidcInitiateControllerTest extends BaseTest {

  @Test
  void initiateEntraIdFlow() throws IOException {
    initiateAndAssert(OidcProviderType.ENTRA_ID, "/wikis/42");
  }
  @Test
  void initiateEduIdFlow() throws IOException {
    initiateAndAssert(OidcProviderType.EDU_ID, "/wikis/42");
  }

  @Test
  void originalUrlDefaultsToTheHomePage() throws IOException {
    OidcProviderConfig config = OidcInitiateController.getConfigForProvider(OidcProviderType.ENTRA_ID);

    MockRequest request = new MockRequest();
    request.setContextPath("/polywiki");
    MockResponse response = new MockResponse();

    OidcInitiateController.initiateOidcFlow(config, request, response, null);

    MockSession session = (MockSession) request.getSession(false);
    Assertions.assertEquals("/polywiki/", session.getAttribute(config.getSessionAttributePrefix() + "ORIGINAL_URL"),
        "a null original URL falls back to the context root");
  }

  @Test
  void unknownProviderIsRejected() {
    Assertions.assertThrows(IllegalArgumentException.class, () -> OidcInitiateController.getConfigForProvider(null));
  }

  private void initiateAndAssert(OidcProviderType type, String originalUrl) throws IOException {
    OidcProviderConfig config = OidcInitiateController.getConfigForProvider(type);

    MockRequest request = new MockRequest();
    request.setContextPath("/polywiki");
    MockResponse response = new MockResponse();

    OidcInitiateController.initiateOidcFlow(config, request, response, originalUrl);

    // The redirect: 302 to the provider's authorization endpoint, PKCE S256,
    // state + nonce present, our client id and redirect uri echoed.
    Assertions.assertEquals(302, response.getStatus(), "initiating the flow redirects");
    String location = response.getRedirectedLocation();
    Assertions.assertNotNull(location, "the redirect target");
    Assertions.assertTrue(location.startsWith(config.getAuthorizationEndpoint().toString()),
        "the redirect targets the provider's authorization endpoint, got: " + location);

    Map<String, String> params = queryParams(location);
    Assertions.assertEquals("code", params.get("response_type"), "the flow is the authorization-code flow");
    Assertions.assertEquals(config.getClientId(), params.get("client_id"), "the client id");
    Assertions.assertEquals(config.getRedirectUri(), params.get("redirect_uri"), "the redirect uri");
    Assertions.assertEquals("S256", params.get("code_challenge_method"), "PKCE challenge method");
    Assertions.assertNotNull(params.get("code_challenge"), "the PKCE challenge");
    Assertions.assertNotNull(params.get("state"), "the state");
    Assertions.assertNotNull(params.get("nonce"), "the nonce");

    // The session holds exactly what the URL advertises, under the
    // provider's prefix — the callback half will verify against these.
    MockSession session = (MockSession) request.getSession(false);
    String prefix = config.getSessionAttributePrefix();
    Assertions.assertEquals(params.get("state"), session.getAttribute(prefix + "STATE"),
        "the state in the URL is the one stored in session");
    Assertions.assertEquals(params.get("nonce"), session.getAttribute(prefix + "NONCE"),
        "the nonce in the URL is the one stored in session");
    Assertions.assertNotNull(session.getAttribute(prefix + "CODE_VERIFIER"), "the PKCE verifier is stored");
    Assertions.assertEquals(originalUrl, session.getAttribute(prefix + "ORIGINAL_URL"), "the original URL is stored");
  }

  /** Parses the query string of a redirect location into decoded key/value pairs. */
  private Map<String, String> queryParams(String location) {
    Map<String, String> params = new HashMap<String, String>();
    int queryStart = location.indexOf('?');
    if (queryStart < 0) {
      return params;
    }
    for (String pair : location.substring(queryStart + 1).split("&")) {
      int equals = pair.indexOf('=');
      String key = equals < 0 ? pair : pair.substring(0, equals);
      String value = equals < 0 ? "" : pair.substring(equals + 1);
      params.put(URLDecoder.decode(key, StandardCharsets.UTF_8), URLDecoder.decode(value, StandardCharsets.UTF_8));
    }
    return params;
  }
}
