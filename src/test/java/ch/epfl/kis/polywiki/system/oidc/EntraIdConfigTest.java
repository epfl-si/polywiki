/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2025
 */

package ch.epfl.kis.polywiki.system.oidc;

import ch.epfl.kis.polywiki.util.*;
import ch.epfl.kis.polywiki.system.Config;
import org.junit.*;
import static org.junit.Assert.*;

import java.net.URI;

/**
 * Tests unitaires pour EntraIdConfig.
 * Vérifie la configuration du provider Entra ID (Azure AD).
 */
public class EntraIdConfigTest extends BaseWikiTest
{
  private EntraIdConfig config;

  @Before
  public void setUp() throws Exception
  {
    super.setUp();
    config = new EntraIdConfig();
  }

  /**
   * Test que la configuration peut être créée.
   */
  @Test
  public void testConfigCreation()
  {
    assertNotNull(config);
  }

  /**
   * Test que le provider type est correct.
   */
  @Test
  public void testGetProviderType()
  {
    assertEquals(OidcProviderType.ENTRA_ID, config.getProviderType());
  }

  /**
   * Test que le clientId est lu depuis la configuration.
   */
  @Test
  public void testGetClientId()
  {
    String expectedClientId = Config.get("entraid.clientId");
    assertEquals(expectedClientId, config.getClientId());
  }

  /**
   * Test que le clientSecret est lu depuis la configuration.
   */
  @Test
  public void testGetClientSecret()
  {
    String expectedClientSecret = Config.get("entraid.clientSecret");
    assertEquals(expectedClientSecret, config.getClientSecret());
  }

  /**
   * Test que le redirectUri est lu depuis la configuration.
   */
  @Test
  public void testGetRedirectUri()
  {
    String expectedRedirectUri = Config.get("entraid.redirectUri");
    assertEquals(expectedRedirectUri, config.getRedirectUri());
  }

  /**
   * Test que le callbackPath est correct avec valeur par défaut.
   */
  @Test
  public void testGetCallbackPath()
  {
    String callbackPath = config.getCallbackPath();
    assertNotNull(callbackPath);
    assertTrue(callbackPath.startsWith("/auth/"));
  }

  /**
   * Test que les scopes sont corrects.
   */
  @Test
  public void testGetScopes()
  {
    String scopes = config.getScopes();
    assertNotNull(scopes);
    assertTrue(scopes.contains("openid"));
  }

  /**
   * Test que l'issuer est correct pour Entra ID.
   */
  @Test
  public void testGetIssuer()
  {
    String issuer = config.getIssuer();
    assertNotNull(issuer);
    assertTrue(issuer.contains("microsoftonline.com"));
  }

  /**
   * Test que l'authorization endpoint est correct.
   */
  @Test
  public void testGetAuthorizationEndpoint()
  {
    URI endpoint = config.getAuthorizationEndpoint();
    assertNotNull(endpoint);
    assertTrue(endpoint.toString().contains("authorize"));
  }

  /**
   * Test que le token endpoint est correct.
   */
  @Test
  public void testGetTokenEndpoint()
  {
    URI endpoint = config.getTokenEndpoint();
    assertNotNull(endpoint);
    assertTrue(endpoint.toString().contains("token"));
  }

  /**
   * Test que le JWKS URI est correct.
   */
  @Test
  public void testGetJwksUri()
  {
    URI jwksUri = config.getJwksUri();
    assertNotNull(jwksUri);
    assertTrue(jwksUri.toString().contains("keys"));
  }

  /**
   * Test que les attributs de session ont le bon préfixe.
   */
  @Test
  public void testGetSessionAttributePrefix()
  {
    String prefix = config.getSessionAttributePrefix();
    assertEquals("OIDC_", prefix);
  }

  /**
   * Test que le claim pour l'unique ID est correct.
   */
  @Test
  public void testGetClaimUniqueId()
  {
    String claim = config.getClaimUniqueId();
    assertNotNull(claim);
    assertEquals("uniqueid", claim);
  }

  /**
   * Test que le claim pour le username est correct.
   */
  @Test
  public void testGetClaimUsername()
  {
    String claim = config.getClaimUsername();
    assertNotNull(claim);
    assertEquals("gaspar", claim);
  }

  /**
   * Test que isGuestProvider retourne false pour Entra ID.
   */
  @Test
  public void testIsGuestProvider()
  {
    assertFalse(config.isGuestProvider());
  }
}
