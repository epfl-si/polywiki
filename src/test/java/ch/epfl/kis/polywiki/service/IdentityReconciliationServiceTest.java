/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2025
 */

package ch.epfl.kis.polywiki.service;

import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.util.*;
import ch.epfl.kis.polywiki.role.*;
import ch.epfl.kis.polywiki.role.impl.datastore.*;
import ch.epfl.kis.polywiki.security.*;
import ch.epfl.kis.polywiki.system.*;
import org.junit.*;

import java.util.List;

import static org.junit.Assert.*;

/**
 * Tests unitaires pour IdentityReconciliationService.
 */
public class IdentityReconciliationServiceTest extends BaseWikiTest
{
  private IdentityReconciliationService _reconciliationService;
  private IObjectRoleService _objectRoleService;
  private WikiService _wikiService;

  @Before
  public void setUp() throws Exception
  {
    super.setUp();
    _reconciliationService = new IdentityReconciliationService();
    _objectRoleService = Factory.get(DatastoreObjectRoleService.class);
    _wikiService = Factory.get(WikiService.class);
  }

  @After
  public void tearDown() throws Exception
  {
    SecurityContextService.removeSecurityContext();
  }

  /**
   * Test la réconciliation pour un utilisateur EduID.
   */
  @Test
  public void testReconcileEduIdUser() throws Exception
  {
    User owner = SecurityService.setValidUserContext();
    Wiki wiki = DataGenerator.insertWiki();

    // Créer un ObjectRole avec email comme principalName (simule ajout avant authentification)
    String email = "guest.user@example.com";
    String sub = "guest-uuid-12345";
    
    ObjectRole pendingRole = createPendingObjectRole(wiki, email, EduIdUser.class.getName(), SecurityService.ROLE_EDITOR);
    
    // Créer l'utilisateur authentifié
    EduIdUser user = new EduIdUser(sub);
    user.setEmail(email);
    user.setFirstName("John");
    user.setLastName("Doe");
    user.setUsername("john.doe");
    
    // Réconcilier
    int reconciled = _reconciliationService.reconcileNewWikiAccess(user, email);
    
    assertEquals(1, reconciled);
    
    // Vérifier que l'ObjectRole a été mis à jour
    ObjectRole updatedRole = _objectRoleService.get(pendingRole.getId());
    assertEquals(sub, updatedRole.getPrincipalName());
    assertEquals(EduIdUser.class.getName(), updatedRole.getPrincipalClassName());
    assertEquals("Doe John", updatedRole.getPrincipalLabel());
    
    // Cleanup
    _objectRoleService.delete(updatedRole);
    _wikiService.delete(wiki);
  }

  /**
   * Test la réconciliation pour un utilisateur EntraID.
   */
  @Test
  public void testReconcileEntraIdUser() throws Exception
  {
    User owner = SecurityService.setValidUserContext();
    Wiki wiki = DataGenerator.insertWiki();

    // Créer un ObjectRole avec email comme principalName
    String email = "epfl.user@epfl.ch";
    String uniqueId = "12345678-1234-1234-1234-123456789012";
    
    ObjectRole pendingRole = createPendingObjectRole(wiki, email, EntraIdUser.class.getName(), SecurityService.ROLE_READER);
    
    // Créer l'utilisateur authentifié
    EntraIdUser user = new EntraIdUser(uniqueId);
    user.setEmail(email);
    user.setFirstName("Jane");
    user.setLastName("Smith");
    user.setUsername("jane.smith");
    
    // Réconcilier
    int reconciled = _reconciliationService.reconcileNewWikiAccess(user, email);
    
    assertEquals(1, reconciled);
    
    // Vérifier que l'ObjectRole a été mis à jour
    ObjectRole updatedRole = _objectRoleService.get(pendingRole.getId());
    assertEquals(uniqueId, updatedRole.getPrincipalName());
    assertEquals(EntraIdUser.class.getName(), updatedRole.getPrincipalClassName());
    assertEquals("Smith Jane", updatedRole.getPrincipalLabel());
    
    // Cleanup
    _objectRoleService.delete(updatedRole);
    _wikiService.delete(wiki);
  }

  /**
   * Test avec plusieurs ObjectRole à réconcilier.
   */
  @Test
  public void testReconcileMultipleRoles() throws Exception
  {
    User owner = SecurityService.setValidUserContext();
    Wiki wiki1 = DataGenerator.insertWiki();
    Wiki wiki2 = DataGenerator.insertWiki();

    String email = "multi.user@example.com";
    String sub = "guest-uuid-multi";
    
    // Créer deux ObjectRole avec le même email
    ObjectRole role1 = createPendingObjectRole(wiki1, email, EduIdUser.class.getName(), SecurityService.ROLE_READER);
    ObjectRole role2 = createPendingObjectRole(wiki2, email, EduIdUser.class.getName(), SecurityService.ROLE_EDITOR);
    
    EduIdUser user = new EduIdUser(sub);
    user.setEmail(email);
    user.setFirstName("Multi");
    user.setLastName("User");
    
    // Réconcilier
    int reconciled = _reconciliationService.reconcileNewWikiAccess(user, email);
    
    assertEquals(2, reconciled);
    
    // Vérifier les deux ObjectRole
    ObjectRole updatedRole1 = _objectRoleService.get(role1.getId());
    ObjectRole updatedRole2 = _objectRoleService.get(role2.getId());
    
    assertEquals(sub, updatedRole1.getPrincipalName());
    assertEquals(sub, updatedRole2.getPrincipalName());
    
    // Cleanup
    _objectRoleService.delete(updatedRole1);
    _objectRoleService.delete(updatedRole2);
    _wikiService.delete(wiki1);
    _wikiService.delete(wiki2);
  }

  /**
   * Test avec un ObjectRole déjà réconcilié (ne doit pas être mis à jour).
   */
  @Test
  public void testReconcileAlreadyReconciled() throws Exception
  {
    User owner = SecurityService.setValidUserContext();
    Wiki wiki = DataGenerator.insertWiki();

    String email = "already.reconciled@example.com";
    String sub = "guest-uuid-already";
    
    // Créer un ObjectRole déjà réconcilié (principalName = sub, pas email)
    ObjectRole alreadyReconciled = createPendingObjectRole(wiki, sub, EduIdUser.class.getName(), SecurityService.ROLE_EDITOR);
    
    EduIdUser user = new EduIdUser(sub);
    user.setEmail(email);
    
    // Réconcilier
    int reconciled = _reconciliationService.reconcileNewWikiAccess(user, email);
    
    // Ne doit pas réconcilier car déjà fait
    assertEquals(0, reconciled);
    
    // Vérifier que l'ObjectRole n'a pas changé
    ObjectRole unchangedRole = _objectRoleService.get(alreadyReconciled.getId());
    assertEquals(sub, unchangedRole.getPrincipalName());
    
    // Cleanup
    _objectRoleService.delete(unchangedRole);
    _wikiService.delete(wiki);
  }

  /**
   * Test avec email null (ne doit rien faire).
   */
  @Test
  public void testReconcileWithNullEmail() throws Exception
  {
    EduIdUser user = new EduIdUser("test-sub");
    user.setEmail("test@example.com");
    
    int reconciled = _reconciliationService.reconcileNewWikiAccess(user, null);
    
    assertEquals(0, reconciled);
  }

  /**
   * Test avec email vide (ne doit rien faire).
   */
  @Test
  public void testReconcileWithEmptyEmail() throws Exception
  {
    EduIdUser user = new EduIdUser("test-sub");
    user.setEmail("test@example.com");
    
    int reconciled = _reconciliationService.reconcileNewWikiAccess(user, "");
    
    assertEquals(0, reconciled);
    
    reconciled = _reconciliationService.reconcileNewWikiAccess(user, "   ");
    
    assertEquals(0, reconciled);
  }

  /**
   * Test avec utilisateur null (ne doit rien faire).
   */
  @Test
  public void testReconcileWithNullUser() throws Exception
  {
    int reconciled = _reconciliationService.reconcileNewWikiAccess((EduIdUser) null, "test@example.com");
    
    assertEquals(0, reconciled);
  }

  /**
   * Test avec aucun ObjectRole à réconcilier (email non trouvé).
   */
  @Test
  public void testReconcileNoPendingRoles() throws Exception
  {
    EduIdUser user = new EduIdUser("test-sub");
    user.setEmail("not.found@example.com");
    
    int reconciled = _reconciliationService.reconcileNewWikiAccess(user, "not.found@example.com");
    
    assertEquals(0, reconciled);
  }

  /**
   * Test la construction du label avec prénom et nom.
   */
  @Test
  public void testBuildPrincipalLabelWithFirstAndLastName() throws Exception
  {
    User owner = SecurityService.setValidUserContext();
    Wiki wiki = DataGenerator.insertWiki();

    String email = "label.test@example.com";
    String sub = "guest-uuid-label";
    
    ObjectRole pendingRole = createPendingObjectRole(wiki, email, EduIdUser.class.getName(), SecurityService.ROLE_EDITOR);
    
    EduIdUser user = new EduIdUser(sub);
    user.setEmail(email);
    user.setFirstName("First");
    user.setLastName("Last");
    
    _reconciliationService.reconcileNewWikiAccess(user, email);
    
    ObjectRole updatedRole = _objectRoleService.get(pendingRole.getId());
    assertEquals("Last First", updatedRole.getPrincipalLabel());
    
    // Cleanup
    _objectRoleService.delete(updatedRole);
    _wikiService.delete(wiki);
  }

  /**
   * Test la construction du label avec seulement le nom.
   */
  @Test
  public void testBuildPrincipalLabelWithLastNameOnly() throws Exception
  {
    User owner = SecurityService.setValidUserContext();
    Wiki wiki = DataGenerator.insertWiki();

    String email = "label.last@example.com";
    String sub = "guest-uuid-label-last";
    
    ObjectRole pendingRole = createPendingObjectRole(wiki, email, EduIdUser.class.getName(), SecurityService.ROLE_EDITOR);
    
    EduIdUser user = new EduIdUser(sub);
    user.setEmail(email);
    user.setLastName("LastName");
    
    _reconciliationService.reconcileNewWikiAccess(user, email);
    
    ObjectRole updatedRole = _objectRoleService.get(pendingRole.getId());
    assertEquals("LastName", updatedRole.getPrincipalLabel());
    
    // Cleanup
    _objectRoleService.delete(updatedRole);
    _wikiService.delete(wiki);
  }

  /**
   * Test la construction du label avec seulement l'email (pas de prénom/nom).
   */
  @Test
  public void testBuildPrincipalLabelWithEmailOnly() throws Exception
  {
    User owner = SecurityService.setValidUserContext();
    Wiki wiki = DataGenerator.insertWiki();

    String email = "email.only@example.com";
    String sub = "guest-uuid-email-only";
    
    ObjectRole pendingRole = createPendingObjectRole(wiki, email, EduIdUser.class.getName(), SecurityService.ROLE_EDITOR);
    
    EduIdUser user = new EduIdUser(sub);
    user.setEmail(email);
    // Pas de firstName ni lastName
    
    _reconciliationService.reconcileNewWikiAccess(user, email);
    
    ObjectRole updatedRole = _objectRoleService.get(pendingRole.getId());
    assertEquals(email, updatedRole.getPrincipalLabel());
    
    // Cleanup
    _objectRoleService.delete(updatedRole);
    _wikiService.delete(wiki);
  }

  /**
   * Test la construction du label avec getName() comme fallback.
   */
  @Test
  public void testBuildPrincipalLabelWithNameFallback() throws Exception
  {
    User owner = SecurityService.setValidUserContext();
    Wiki wiki = DataGenerator.insertWiki();

    String email = "fallback@example.com";
    String sub = "guest-uuid-fallback";
    
    ObjectRole pendingRole = createPendingObjectRole(wiki, email, EduIdUser.class.getName(), SecurityService.ROLE_EDITOR);
    
    EduIdUser user = new EduIdUser(sub);
    // Pas d'email, pas de firstName, pas de lastName
    
    _reconciliationService.reconcileNewWikiAccess(user, email);
    
    ObjectRole updatedRole = _objectRoleService.get(pendingRole.getId());
    assertEquals(sub, updatedRole.getPrincipalLabel());
    
    // Cleanup
    _objectRoleService.delete(updatedRole);
    _wikiService.delete(wiki);
  }

  /**
   * Helper pour créer un ObjectRole en attente de réconciliation.
   */
  private ObjectRole createPendingObjectRole(Wiki wiki, String email, String userClassName, String role) throws Exception
  {
    ObjectRole objectRole = new ObjectRole();
    objectRole.setPrincipalName(email);
    objectRole.setPrincipalClassName(userClassName);
    objectRole.setPrincipalLabel(email);
    objectRole.setBusinessObjectId(wiki.getId());
    objectRole.setBusinessObjectClassName(Wiki.class.getName());
    objectRole.setRole(role);
    
    Factory.datastore().insert(objectRole);
    
    return objectRole;
  }
}

