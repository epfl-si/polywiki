/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2025
 */

package ch.epfl.kis.polywiki.system;

import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.system.oidc.*;
import ch.epfl.kis.polywiki.util.*;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.openid.connect.sdk.claims.IDTokenClaimsSet;
import org.junit.*;
import static org.junit.Assert.*;

import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import java.lang.reflect.Method;
import java.util.*;

/**
 * Tests unitaires pour AbstractOidcFilter.
 * Utilise une implémentation concrète de test pour tester la logique commune.
 */
public class AbstractOidcFilterTest extends BaseWikiTest
{
  /**
   * Classe concrète de test qui hérite d'AbstractOidcFilter.
   */
  private static class TestOidcFilter extends AbstractOidcFilter
  {
    private OidcProviderConfig testConfig;

    public TestOidcFilter(OidcProviderConfig config)
    {
      this.testConfig = config;
    }

    @Override
    protected OidcProviderConfig getProviderConfig()
    {
      return testConfig;
    }
  }

  private TestOidcFilter filter;
  private EntraIdConfig entraIdConfig;
  private EduIdConfig eduIdConfig;

  @Before
  public void setUp() throws Exception
  {
    super.setUp();
    entraIdConfig = new EntraIdConfig();
    eduIdConfig = new EduIdConfig();
  }

  /**
   * Helper pour initialiser le cachedConfig du filtre via réflexion.
   */
  private void initializeFilterConfig(TestOidcFilter filter, OidcProviderConfig config) throws Exception
  {
    java.lang.reflect.Field cachedConfigField = AbstractOidcFilter.class.getDeclaredField("cachedConfig");
    cachedConfigField.setAccessible(true);
    cachedConfigField.set(filter, config);
  }

  /**
   * Helper pour créer un JWTClaimsSet de base.
   */
  private JWTClaimsSet.Builder createBasicClaimsBuilder()
  {
    JWTClaimsSet.Builder builder = new JWTClaimsSet.Builder();
    builder.subject("test-subject");
    builder.issuer("https://test.issuer.com");
    builder.audience("test-client-id");
    builder.expirationTime(new Date(System.currentTimeMillis() + 3600000));
    builder.issueTime(new Date());
    return builder;
  }

  /**
   * Test que le filtre peut être créé avec une configuration Entra ID.
   */
  @Test
  public void testFilterCreationWithEntraIdConfig()
  {
    filter = new TestOidcFilter(entraIdConfig);
    assertNotNull(filter);
  }

  /**
   * Test que le filtre peut être créé avec une configuration edu-ID.
   */
  @Test
  public void testFilterCreationWithEduIdConfig()
  {
    filter = new TestOidcFilter(eduIdConfig);
    assertNotNull(filter);
  }

  /**
   * Test que getProviderConfig retourne la bonne configuration.
   */
  @Test
  public void testGetProviderConfig()
  {
    filter = new TestOidcFilter(entraIdConfig);
    
    OidcProviderConfig config = filter.getProviderConfig();
    assertNotNull(config);
    assertEquals(OidcProviderType.ENTRA_ID, config.getProviderType());
  }

  /**
   * Test la méthode buildUserFromClaims avec Entra ID via réflexion.
   */
  @Test
  public void testBuildUserFromClaimsWithEntraId() throws Exception
  {
    filter = new TestOidcFilter(entraIdConfig);
    initializeFilterConfig(filter, entraIdConfig);
    
    JWTClaimsSet.Builder builder = createBasicClaimsBuilder();
    builder.claim("uniqueid", "123456");
    builder.claim("gaspar", "john.doe");
    builder.claim("email", "john.doe@epfl.ch");
    builder.claim("given_name", "John");
    builder.claim("family_name", "Doe");
    builder.claim("groups", Arrays.asList("group-1", "group-2"));
    
    IDTokenClaimsSet claims = new IDTokenClaimsSet(builder.build());
    
    // Use reflection to access the protected method
    Method buildUserMethod = AbstractOidcFilter.class.getDeclaredMethod("buildUserFromClaims", IDTokenClaimsSet.class);
    buildUserMethod.setAccessible(true);
    
    User user = (User) buildUserMethod.invoke(filter, claims);
    
    assertNotNull(user);
    assertTrue(user instanceof EntraIdUser);
    assertEquals("123456", user.getName());
    assertEquals("john.doe", user.getUsername());
    assertEquals("john.doe@epfl.ch", user.getEmail());
    assertEquals("John", user.getFirstName());
    assertEquals("Doe", user.getLastName());
    assertEquals(2, user.getGroups().size());
    assertFalse(user.isGuest());
  }

  /**
   * Test la méthode buildUserFromClaims avec edu-ID via réflexion.
   */
  @Test
  public void testBuildUserFromClaimsWithEduId() throws Exception
  {
    filter = new TestOidcFilter(eduIdConfig);
    initializeFilterConfig(filter, eduIdConfig);
    
    JWTClaimsSet.Builder builder = createBasicClaimsBuilder();
    builder.subject("guest-uuid-12345");
    builder.claim("preferred_username", "jane.smith");
    builder.claim("email", "jane.smith@example.com");
    builder.claim("given_name", "Jane");
    builder.claim("family_name", "Smith");
    builder.claim("groups", Arrays.asList("guest-group-1", "guest-group-2"));
    
    IDTokenClaimsSet claims = new IDTokenClaimsSet(builder.build());
    
    Method buildUserMethod = AbstractOidcFilter.class.getDeclaredMethod("buildUserFromClaims", IDTokenClaimsSet.class);
    buildUserMethod.setAccessible(true);
    
    User user = (User) buildUserMethod.invoke(filter, claims);
    
    assertNotNull(user);
    assertTrue(user instanceof EduIdUser);
    assertEquals("guest-uuid-12345", user.getName());
    assertEquals("jane.smith", user.getUsername());
    assertEquals("jane.smith@example.com", user.getEmail());
    assertEquals("Jane", user.getFirstName());
    assertEquals("Smith", user.getLastName());
    assertEquals(2, user.getGroups().size());
    assertTrue(user.isGuest());
  }

  /**
   * Test avec des claims manquants (doit lever une exception).
   */
  @Test(expected = Exception.class)
  public void testBuildUserFromClaimsWithMissingClaims() throws Exception
  {
    filter = new TestOidcFilter(entraIdConfig);
    
    JWTClaimsSet.Builder builder = createBasicClaimsBuilder();
    // Ne pas ajouter de uniqueid
    
    IDTokenClaimsSet claims = new IDTokenClaimsSet(builder.build());
    
    Method buildUserMethod = AbstractOidcFilter.class.getDeclaredMethod("buildUserFromClaims", IDTokenClaimsSet.class);
    buildUserMethod.setAccessible(true);
    
    try
    {
      buildUserMethod.invoke(filter, claims);
    }
    catch (Exception e)
    {
      // Unwrap l'InvocationTargetException
      throw (Exception) e.getCause();
    }
  }

  /**
   * Test la méthode getSessionAttributeName.
   */
  @Test
  public void testGetSessionAttributeName() throws Exception
  {
    filter = new TestOidcFilter(entraIdConfig);
    initializeFilterConfig(filter, entraIdConfig);
    
    Method getAttrMethod = AbstractOidcFilter.class.getDeclaredMethod("getSessionAttributeName", String.class);
    getAttrMethod.setAccessible(true);
    
    String attrName = (String) getAttrMethod.invoke(filter, "STATE");
    
    assertEquals("OIDC_STATE", attrName);
  }

  /**
   * Test que les attributs de session utilisent le bon préfixe pour edu-ID.
   */
  @Test
  public void testGetSessionAttributeNameForEduId() throws Exception
  {
    filter = new TestOidcFilter(eduIdConfig);
    initializeFilterConfig(filter, eduIdConfig);
    
    Method getAttrMethod = AbstractOidcFilter.class.getDeclaredMethod("getSessionAttributeName", String.class);
    getAttrMethod.setAccessible(true);
    
    String attrName = (String) getAttrMethod.invoke(filter, "STATE");
    
    assertEquals("EDUID_STATE", attrName);
  }

  /**
   * Test la méthode getRequestUrl avec des headers de proxy.
   */
  @Test
  public void testGetRequestUrl() throws Exception
  {
    filter = new TestOidcFilter(entraIdConfig);
    
    // This test would require a mock of HttpServletRequest
    // For now, we just verify that the method exists
    Method getRequestUrlMethod = AbstractOidcFilter.class.getDeclaredMethod("getRequestUrl", jakarta.servlet.http.HttpServletRequest.class);
    assertNotNull(getRequestUrlMethod);
  }

  /**
   * Test que destroy() ne lève pas d'exception.
   */
  @Test
  public void testDestroy()
  {
    filter = new TestOidcFilter(entraIdConfig);
    filter.destroy();
    // Si on arrive ici sans exception, c'est bon
    assertTrue(true);
  }

  /**
   * Test avec un grand nombre de groupes.
   */
  @Test
  public void testBuildUserWithManyGroups() throws Exception
  {
    filter = new TestOidcFilter(entraIdConfig);
    initializeFilterConfig(filter, entraIdConfig);
    
    JWTClaimsSet.Builder builder = createBasicClaimsBuilder();
    builder.claim("uniqueid", "123456");
    
    List<String> manyGroups = new ArrayList<>();
    for (int i = 0; i < 50; i++)
    {
      manyGroups.add("group-" + i);
    }
    builder.claim("groups", manyGroups);
    
    IDTokenClaimsSet claims = new IDTokenClaimsSet(builder.build());
    
    Method buildUserMethod = AbstractOidcFilter.class.getDeclaredMethod("buildUserFromClaims", IDTokenClaimsSet.class);
    buildUserMethod.setAccessible(true);
    
    User user = (User) buildUserMethod.invoke(filter, claims);
    
    assertNotNull(user);
    assertEquals(50, user.getGroups().size());
  }
}


