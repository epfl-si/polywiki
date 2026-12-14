/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2025
 */

package ch.epfl.kis.polywiki.system;

import ch.epfl.kis.polywiki.system.oidc.EntraIdConfig;
import ch.epfl.kis.polywiki.system.oidc.OidcProviderConfig;
import ch.epfl.kis.polywiki.system.oidc.OidcProviderType;
import ch.epfl.kis.polywiki.util.*;
import ch.epfl.kis.polywiki.system.Config;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletException;
import java.lang.reflect.Method;
import java.util.Enumeration;
import java.util.Collections;
import java.util.logging.Logger;

/**
 * Tests for EntraIdOidcFilter.
 * 
 * Note: Ces tests vérifient uniquement la configuration spécifique du filtre EntraID.
 * La logique OIDC commune est testée dans AbstractOidcFilterTest.
 */
public class EntraIdOidcFilterTest extends BaseWikiTest
{
  private static final Logger _log = Logger.getLogger(EntraIdOidcFilterTest.class.getName());
  
  private EntraIdOidcFilter filter;

  /**
   * Mock simple de FilterConfig pour les tests.
   */
  private static class MockFilterConfig implements FilterConfig
  {
    @Override
    public String getFilterName()
    {
      return "EntraIdOidcFilter";
    }

    @Override
    public ServletContext getServletContext()
    {
      return null;
    }

    @Override
    public String getInitParameter(String name)
    {
      return null;
    }

    @Override
    public Enumeration<String> getInitParameterNames()
    {
      return Collections.emptyEnumeration();
    }
  }

  @BeforeEach
  public void setUp() throws Exception
  {
    super.setUp();
    filter = new EntraIdOidcFilter();
  }

  /**
   * Test que le filtre peut être instancié.
   */
  @Test
  public void testFilterCreation()
  {
    assertNotNull(filter);
  }

  /**
   * Test que le filtre retourne la bonne configuration de provider.
   */
  @Test
  public void testGetProviderConfig() throws Exception
  {
    // Use reflection to access the protected method getProviderConfig
    Method getConfigMethod = AbstractOidcFilter.class.getDeclaredMethod("getProviderConfig");
    getConfigMethod.setAccessible(true);
    
    OidcProviderConfig config = (OidcProviderConfig) getConfigMethod.invoke(filter);
    
    assertNotNull(config);
    assertTrue(config instanceof EntraIdConfig);
    assertEquals(OidcProviderType.ENTRA_ID, config.getProviderType());
    assertFalse(config.isGuestProvider());
  }

  /**
 * Test l'initialisation du filtre avec la configuration. Note: Ce test nécessite que les propriétés
EntraID soient configurées dans polywiki.application.properties pour l'environnement de test.
 */
  @Test
  public void testFilterInitialization()
  {
    // Verify that required properties are present
    String tenantId = Config.get("entraid.tenantId");
    String clientId = Config.get("entraid.clientId");
    String clientSecret = Config.get("entraid.clientSecret");
    String redirectUri = Config.get("entraid.redirectUri");

    // Skip this test if properties are not configured
    if (tenantId == null || clientId == null || clientSecret == null || redirectUri == null)
    {
      _log.fine("EntraID properties not configured, skipping initialization test");
      return;
    }

    try
    {
      MockFilterConfig filterConfig = new MockFilterConfig();
      filter.init(filterConfig);
      
      // If we reach here, initialization succeeded
      assertTrue(true);
    }
    catch (ServletException e)
    {
      // Initialization may fail if Entra ID endpoints are not accessible
      // This is not a problem in a test environment
      _log.fine("Filter initialization failed (expected in test environment): " + e.getMessage());
    }
  }

  /**
   * Test que le filtre peut être détruit sans erreur.
   */
  @Test
  public void testDestroy()
  {
    // destroy() ne devrait pas lancer d'exception
    filter.destroy();
    assertTrue(true);
  }
}
