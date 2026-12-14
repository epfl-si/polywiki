/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2025
 */

package ch.epfl.kis.polywiki.model;

import ch.epfl.kis.polywiki.util.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.*;

/**
 * Tests unitaires pour EduIdUser.
 * Vérifie le comportement du modèle d'utilisateur guest authentifié via edu-ID.
 */
public class EduIdUserTest extends BaseWikiTest
{
  @BeforeEach
  public void setUp() throws Exception
  {
    super.setUp();
  }

  /**
   * Test la création d'un EduIdUser avec un sub.
   */
  @Test
  public void testCreateEduIdUser()
  {
    String sub = "guest-123456";
    EduIdUser user = new EduIdUser(sub);

    assertNotNull(user);
    assertEquals(sub, user.getName());
    assertNotNull(user.getGroups());
    assertEquals(0, user.getGroups().size());
  }

  /**
   * Test la création d'un EduIdUser avec un sub null.
   */
  @Test
  public void testCreateEduIdUserWithNullId()
  {
    EduIdUser user = new EduIdUser(null);

    assertNotNull(user);
    assertNull(user.getName());
    assertNotNull(user.getGroups());
  }

  /**
   * Test l'assignation et la récupération des groupes.
   */
  @Test
  public void testSetAndGetGroups()
  {
    EduIdUser user = new EduIdUser("guest-123456");

    // Test avec une liste de groupes
    List<Group> groups = new ArrayList<>();
    EduIdGroup group1 = new EduIdGroup("group-1");
    EduIdGroup group2 = new EduIdGroup("group-2");
    groups.add(group1);
    groups.add(group2);

    user.setGroups(groups);

    assertNotNull(user.getGroups());
    assertEquals(2, user.getGroups().size());
    assertEquals(group1, user.getGroups().get(0));
    assertEquals(group2, user.getGroups().get(1));
  }

  /**
   * Test l'assignation de groupes null.
   */
  @Test
  public void testSetGroupsWithNull()
  {
    EduIdUser user = new EduIdUser("guest-123456");

    user.setGroups(null);

    assertNotNull(user.getGroups());
    assertEquals(0, user.getGroups().size());
  }

  /**
   * Test l'assignation d'une liste vide de groupes.
   */
  @Test
  public void testSetGroupsWithEmptyList()
  {
    EduIdUser user = new EduIdUser("guest-123456");

    user.setGroups(new ArrayList<>());

    assertNotNull(user.getGroups());
    assertEquals(0, user.getGroups().size());
  }

  /**
   * Test que isGuest() retourne true pour un utilisateur edu-ID (guest).
   */
  @Test
  public void testIsGuest()
  {
    EduIdUser user = new EduIdUser("guest-123456");

    assertTrue(user.isGuest());
  }

  /**
   * Test l'assignation et la récupération du username.
   */
  @Test
  public void testSetAndGetUsername()
  {
    EduIdUser user = new EduIdUser("guest-123456");

    user.setUsername("john.doe@guest.com");

    assertEquals("john.doe@guest.com", user.getUsername());
  }

  /**
   * Test l'assignation et la récupération de l'email.
   */
  @Test
  public void testSetAndGetEmail()
  {
    EduIdUser user = new EduIdUser("guest-123456");

    user.setEmail("john.doe@example.com");

    assertEquals("john.doe@example.com", user.getEmail());
  }

  /**
   * Test l'assignation et la récupération du prénom.
   */
  @Test
  public void testSetAndGetFirstName()
  {
    EduIdUser user = new EduIdUser("guest-123456");

    user.setFirstName("John");

    assertEquals("John", user.getFirstName());
  }

  /**
   * Test l'assignation et la récupération du nom de famille.
   */
  @Test
  public void testSetAndGetLastName()
  {
    EduIdUser user = new EduIdUser("guest-123456");

    user.setLastName("Doe");

    assertEquals("Doe", user.getLastName());
  }

  /**
   * Test la création d'un utilisateur guest complet avec tous les attributs.
   */
  @Test
  public void testCompleteGuestUserAttributes()
  {
    EduIdUser user = new EduIdUser("guest-123456");

    user.setUsername("john.doe@guest.com");
    user.setEmail("john.doe@example.com");
    user.setFirstName("John");
    user.setLastName("Doe");

    List<Group> groups = new ArrayList<>();
    groups.add(new EduIdGroup("group-1"));
    groups.add(new EduIdGroup("group-2"));
    user.setGroups(groups);

    assertEquals("guest-123456", user.getName());
    assertEquals("john.doe@guest.com", user.getUsername());
    assertEquals("john.doe@example.com", user.getEmail());
    assertEquals("John", user.getFirstName());
    assertEquals("Doe", user.getLastName());
    assertEquals(2, user.getGroups().size());
    assertTrue(user.isGuest());
  }

  /**
   * Test que les groupes peuvent être modifiés après initialisation.
   */
  @Test
  public void testModifyGroups()
  {
    EduIdUser user = new EduIdUser("guest-123456");

    List<Group> groups1 = new ArrayList<>();
    groups1.add(new EduIdGroup("group-1"));
    user.setGroups(groups1);
    assertEquals(1, user.getGroups().size());

    List<Group> groups2 = new ArrayList<>();
    groups2.add(new EduIdGroup("group-2"));
    groups2.add(new EduIdGroup("group-3"));
    user.setGroups(groups2);
    assertEquals(2, user.getGroups().size());
  }

  /**
   * Test avec un sub très long (UUID format).
   */
  @Test
  public void testCreateGuestUserWithLongSub()
  {
    String longSub = "550e8400-e29b-41d4-a716-446655440000";
    EduIdUser user = new EduIdUser(longSub);

    assertNotNull(user);
    assertEquals(longSub, user.getName());
    assertTrue(user.isGuest());
  }

  /**
   * Test avec des caractères spéciaux dans le sub.
   */
  @Test
  public void testCreateGuestUserWithSpecialCharacters()
  {
    String specialId = "guest@eduid.ch";
    EduIdUser user = new EduIdUser(specialId);

    assertNotNull(user);
    assertEquals(specialId, user.getName());
    assertTrue(user.isGuest());
  }
}

