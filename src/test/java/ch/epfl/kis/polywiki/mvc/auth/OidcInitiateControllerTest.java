/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2025
 */

package ch.epfl.kis.polywiki.mvc.auth;

import ch.epfl.kis.polywiki.system.oidc.*;
import ch.epfl.kis.polywiki.util.*;
import org.junit.*;
import static org.junit.Assert.*;

/**
 * Tests unitaires pour OidcInitiateController.
 * Vérifie le démarrage du flow OIDC depuis des controllers spécifiques.
 */
public class OidcInitiateControllerTest extends BaseWikiTest
{
  @Before
  public void setUp() throws Exception
  {
    super.setUp();
  }

  /**
   * Test que la configuration peut être fournie via un provider type.
   */
  @Test
  public void testGetConfigForEntraId()
  {
    OidcProviderConfig config = OidcInitiateController.getConfigForProvider(OidcProviderType.ENTRA_ID);
    
    assertNotNull(config);
    assertEquals(OidcProviderType.ENTRA_ID, config.getProviderType());
    assertFalse(config.isGuestProvider());
  }

  /**
   * Test que la configuration peut être fournie pour edu-ID.
   */
  @Test
  public void testGetConfigForEduId()
  {
    OidcProviderConfig config = OidcInitiateController.getConfigForProvider(OidcProviderType.EDU_ID);
    
    assertNotNull(config);
    assertEquals(OidcProviderType.EDU_ID, config.getProviderType());
    assertTrue(config.isGuestProvider());
  }

  /**
   * Test qu'un provider null lève une exception.
   */
  @Test(expected = IllegalArgumentException.class)
  public void testGetConfigForNullProvider()
  {
    OidcInitiateController.getConfigForProvider(null);
  }

  /**
   * Test la création d'une requête d'autorisation Entra ID.
   */
  @Test
  public void testBuildAuthorizationRequestForEntraId() throws Exception
  {
    EntraIdConfig config = new EntraIdConfig();
    
    // Mock session attributes (would need actual HttpSession for full test)
    String state = "test-state-123";
    String nonce = "test-nonce-456";
    String codeVerifier = "test-code-verifier-789";
    
    // This would be called in the controller
    assertNotNull(config.getAuthorizationEndpoint());
    assertNotNull(config.getClientId());
    assertNotNull(config.getRedirectUri());
    assertNotNull(config.getScopes());
  }

  /**
   * Test la création d'une requête d'autorisation edu-ID.
   */
  @Test
  public void testBuildAuthorizationRequestForEduId() throws Exception
  {
    EduIdConfig config = new EduIdConfig();
    
    assertNotNull(config.getAuthorizationEndpoint());
    assertNotNull(config.getClientId());
    assertNotNull(config.getRedirectUri());
    assertNotNull(config.getScopes());
  }

  /**
   * Test que les attributs de session utilisent le bon préfixe.
   */
  @Test
  public void testSessionAttributePrefixes()
  {
    EntraIdConfig entraIdConfig = new EntraIdConfig();
    EduIdConfig eduIdConfig = new EduIdConfig();
    
    assertEquals("OIDC_", entraIdConfig.getSessionAttributePrefix());
    assertEquals("EDUID_", eduIdConfig.getSessionAttributePrefix());
  }
}


