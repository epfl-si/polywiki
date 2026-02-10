/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2025
 */

package ch.epfl.kis.polywiki.system.oidc;

import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.util.*;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.openid.connect.sdk.claims.IDTokenClaimsSet;
import org.junit.*;
import static org.junit.Assert.*;

import java.util.*;

/**
 * Tests unitaires pour OidcUserFactory.
 * Vérifie la création d'utilisateurs OIDC en fonction du provider.
 */
public class OidcUserFactoryTest extends BaseWikiTest
{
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
   * Test la création d'un EntraIdUser avec la factory.
   */
  @Test
  public void testCreateEntraIdUser() throws Exception
  {
    // Create claims for an Entra ID user
    JWTClaimsSet.Builder builder = createBasicClaimsBuilder();
    builder.claim("uniqueid", "123456");
    builder.claim("gaspar", "john.doe");
    builder.claim("email", "john.doe@epfl.ch");
    builder.claim("given_name", "John");
    builder.claim("family_name", "Doe");
    builder.claim("groups", Arrays.asList("group-uuid-1", "group-uuid-2"));
    
    IDTokenClaimsSet claims = new IDTokenClaimsSet(builder.build());

    // Create the user via the factory
    User user = OidcUserFactory.createUser(entraIdConfig, claims);

    // Verifications
    assertNotNull(user);
    assertTrue(user instanceof EntraIdUser);
    assertEquals("123456", user.getName());
    assertEquals("john.doe", user.getUsername());
    assertEquals("john.doe@epfl.ch", user.getEmail());
    assertEquals("John", user.getFirstName());
    assertEquals("Doe", user.getLastName());
    assertFalse(user.isGuest());
    assertEquals(2, user.getGroups().size());
    assertTrue(user.getGroups().get(0) instanceof EntraIdGroup);
  }

  /**
   * Test la création d'un EduIdUser avec la factory.
   */
  @Test
  public void testCreateEduIdUser() throws Exception
  {
    // Create claims for an edu-ID user
    JWTClaimsSet.Builder builder = createBasicClaimsBuilder();
    builder.subject("guest-uuid-12345");
    builder.claim("preferred_username", "jane.smith");
    builder.claim("email", "jane.smith@example.com");
    builder.claim("given_name", "Jane");
    builder.claim("family_name", "Smith");
    builder.claim("groups", Arrays.asList("guest-group-1", "guest-group-2"));
    
    IDTokenClaimsSet claims = new IDTokenClaimsSet(builder.build());

    // Create the user via the factory
    User user = OidcUserFactory.createUser(eduIdConfig, claims);

    // Verifications
    assertNotNull(user);
    assertTrue(user instanceof EduIdUser);
    assertEquals("guest-uuid-12345", user.getName());
    assertEquals("jane.smith", user.getUsername());
    assertEquals("jane.smith@example.com", user.getEmail());
    assertEquals("Jane", user.getFirstName());
    assertEquals("Smith", user.getLastName());
    assertTrue(user.isGuest());
    assertEquals(2, user.getGroups().size());
    assertTrue(user.getGroups().get(0) instanceof EduIdGroup);
  }

  /**
   * Test avec des claims minimaux (uniquement l'ID).
   */
  @Test
  public void testCreateUserWithMinimalClaims() throws Exception
  {
    // Pour Entra ID
    JWTClaimsSet.Builder builder1 = createBasicClaimsBuilder();
    builder1.claim("uniqueid", "123456");
    IDTokenClaimsSet claims1 = new IDTokenClaimsSet(builder1.build());
    
    User user1 = OidcUserFactory.createUser(entraIdConfig, claims1);
    assertNotNull(user1);
    assertEquals("123456", user1.getName());
    assertEquals(0, user1.getGroups().size());

    // Pour edu-ID (utilise le subject)
    JWTClaimsSet.Builder builder2 = createBasicClaimsBuilder();
    builder2.subject("guest-uuid-12345");
    IDTokenClaimsSet claims2 = new IDTokenClaimsSet(builder2.build());
    
    User user2 = OidcUserFactory.createUser(eduIdConfig, claims2);
    assertNotNull(user2);
    assertEquals("guest-uuid-12345", user2.getName());
    assertEquals(0, user2.getGroups().size());
  }

  /**
   * Test avec un ID manquant (doit lever une exception).
   */
  @Test(expected = Exception.class)
  public void testCreateUserWithMissingId() throws Exception
  {
    JWTClaimsSet.Builder builder = createBasicClaimsBuilder();
    // Ne pas ajouter de uniqueid pour Entra ID
    IDTokenClaimsSet claims = new IDTokenClaimsSet(builder.build());
    
    OidcUserFactory.createUser(entraIdConfig, claims);
  }

  /**
   * Test avec un ID vide (doit lever une exception).
   */
  @Test(expected = Exception.class)
  public void testCreateUserWithEmptyId() throws Exception
  {
    JWTClaimsSet.Builder builder = createBasicClaimsBuilder();
    builder.claim("uniqueid", "   ");
    IDTokenClaimsSet claims = new IDTokenClaimsSet(builder.build());
    
    OidcUserFactory.createUser(entraIdConfig, claims);
  }

  /**
   * Test avec un ID numérique pour Entra ID.
   */
  @Test
  public void testCreateEntraIdUserWithNumericId() throws Exception
  {
    JWTClaimsSet.Builder builder = createBasicClaimsBuilder();
    builder.claim("uniqueid", "999888777");
    IDTokenClaimsSet claims = new IDTokenClaimsSet(builder.build());
    
    User user = OidcUserFactory.createUser(entraIdConfig, claims);
    
    assertNotNull(user);
    assertEquals("999888777", user.getName());
    assertEquals(999888777, user.getId());
  }

  /**
   * Test avec différents formats de groupes.
   */
  @Test
  public void testCreateUserWithDifferentGroupFormats() throws Exception
  {
    // Test avec un tableau de groupes
    JWTClaimsSet.Builder builder1 = createBasicClaimsBuilder();
    builder1.claim("uniqueid", "123456");
    builder1.claim("groups", new String[]{"group-1", "group-2"});
    IDTokenClaimsSet claims1 = new IDTokenClaimsSet(builder1.build());
    
    User user1 = OidcUserFactory.createUser(entraIdConfig, claims1);
    assertEquals(2, user1.getGroups().size());

    // Test avec un groupe unique (String)
    JWTClaimsSet.Builder builder2 = createBasicClaimsBuilder();
    builder2.claim("uniqueid", "123456");
    builder2.claim("groups", "single-group");
    IDTokenClaimsSet claims2 = new IDTokenClaimsSet(builder2.build());
    
    User user2 = OidcUserFactory.createUser(entraIdConfig, claims2);
    assertEquals(1, user2.getGroups().size());
  }

  /**
   * Test avec des groupes contenant des valeurs null ou vides.
   */
  @Test
  public void testCreateUserWithInvalidGroups() throws Exception
  {
    JWTClaimsSet.Builder builder = createBasicClaimsBuilder();
    builder.claim("uniqueid", "123456");
    builder.claim("groups", Arrays.asList("group-1", null, "", "  ", "group-2"));
    IDTokenClaimsSet claims = new IDTokenClaimsSet(builder.build());
    
    User user = OidcUserFactory.createUser(entraIdConfig, claims);
    
    // Only valid groups should be added
    assertEquals(2, user.getGroups().size());
  }

  /**
   * Test que le fallback du username fonctionne pour edu-ID.
   * 
   * Note: Pour les utilisateurs edu-ID, si preferred_username n'est pas disponible,
   * le username est "guest". L'affichage dans l'UI utilise getName() (le sub/uniqueid),
   * pas le username.
   */
  @Test
  public void testEduIdUsernameFallback() throws Exception
  {
    // Test sans preferred_username (doit utiliser "guest" comme fallback)
    JWTClaimsSet.Builder builder = createBasicClaimsBuilder();
    builder.subject("guest-uuid-12345");
    builder.claim("email", "test@example.com");
    IDTokenClaimsSet claims = new IDTokenClaimsSet(builder.build());
    
    User user = OidcUserFactory.createUser(eduIdConfig, claims);
    
    assertNotNull(user);
    assertEquals("guest", user.getUsername());
    // L'email doit être défini
    assertEquals("test@example.com", user.getEmail());
    // getName() (le sub) est utilisé pour l'affichage dans l'UI
    assertEquals("guest-uuid-12345", user.getName());
  }

  /**
   * Test avec un grand nombre de groupes.
   */
  @Test
  public void testCreateUserWithManyGroups() throws Exception
  {
    JWTClaimsSet.Builder builder = createBasicClaimsBuilder();
    builder.claim("uniqueid", "123456");
    
    List<String> manyGroups = new ArrayList<>();
    for (int i = 0; i < 50; i++)
    {
      manyGroups.add("group-" + i);
    }
    builder.claim("groups", manyGroups);
    
    IDTokenClaimsSet claims = new IDTokenClaimsSet(builder.build());
    User user = OidcUserFactory.createUser(entraIdConfig, claims);
    
    assertEquals(50, user.getGroups().size());
  }
}


