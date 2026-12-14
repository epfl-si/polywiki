/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2025
 */

package ch.epfl.kis.polywiki.model;

import ch.epfl.kis.polywiki.util.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.security.Principal;
import java.util.List;

/**
 * Tests unitaires pour EduIdGroup.
 * Vérifie le comportement du modèle de groupe guest edu-ID en lecture seule.
 */
public class EduIdGroupTest extends BaseWikiTest
{
  @BeforeEach
  public void setUp() throws Exception
  {
    super.setUp();
  }

  /**
   * Test la création d'un EduIdGroup avec un ID valide.
   */
  @Test
  public void testCreateEduIdGroup()
  {
    String groupId = "guest-group-123";
    EduIdGroup group = new EduIdGroup(groupId);

    assertNotNull(group);
    assertEquals(groupId, group.getGroupId());
    assertEquals(groupId, group.getName());
    assertEquals(groupId, group.getGroupname());
  }

  /**
   * Test la création d'un EduIdGroup avec un ID null.
   */
  @Test
  public void testCreateEduIdGroupWithNull()
  {
    EduIdGroup group = new EduIdGroup(null);

    assertNotNull(group);
    assertNull(group.getGroupId());
    assertNull(group.getName());
  }

  /**
   * Test que getGroupId() retourne l'ID du groupe.
   */
  @Test
  public void testGetGroupId()
  {
    String groupId = "guest-group-123";
    EduIdGroup group = new EduIdGroup(groupId);

    assertEquals(groupId, group.getGroupId());
  }

  /**
   * Test que isGuest() retourne true pour un groupe edu-ID (guest).
   */
  @Test
  public void testIsGuest()
  {
    EduIdGroup group = new EduIdGroup("guest-group-123");

    assertTrue(group.isGuest());
  }

  /**
   * Test que getGroups() retourne une liste vide.
   */
  @Test
  public void testGetGroups()
  {
    EduIdGroup group = new EduIdGroup("guest-group-123");

    List<Group> groups = group.getGroups();

    assertNotNull(groups);
    assertEquals(0, groups.size());
  }

  /**
   * Test que addMember() lève une UnsupportedOperationException.
   */
  @Test
  public void testAddMemberThrowsException()
  {
    EduIdGroup group = new EduIdGroup("guest-group-123");
    EduIdUser user = new EduIdUser("guest-user-123");

    assertThrows(UnsupportedOperationException.class, () -> group.addMember(user));
  }

  /**
   * Test que removeMember() lève une UnsupportedOperationException.
   */
  @Test
  public void testRemoveMemberThrowsException()
  {
    EduIdGroup group = new EduIdGroup("guest-group-123");
    EduIdUser user = new EduIdUser("guest-user-123");

    assertThrows(UnsupportedOperationException.class, () -> group.removeMember(user));
  }

  /**
   * Test que isMember() lève une UnsupportedOperationException.
   */
  @Test
  public void testIsMemberThrowsException()
  {
    EduIdGroup group = new EduIdGroup("guest-group-123");
    EduIdUser user = new EduIdUser("guest-user-123");

    assertThrows(UnsupportedOperationException.class, () -> group.isMember(user));
  }

  /**
   * Test que members() lève une UnsupportedOperationException.
   */
  @Test
  public void testMembersThrowsException()
  {
    EduIdGroup group = new EduIdGroup("guest-group-123");

    assertThrows(UnsupportedOperationException.class, () -> group.members());
  }

  /**
   * Test avec différents formats d'ID.
   */
  @Test
  public void testCreateGroupWithDifferentIdFormats()
  {
    // UUID standard
    EduIdGroup group1 = new EduIdGroup("550e8400-e29b-41d4-a716-446655440000");
    assertEquals("550e8400-e29b-41d4-a716-446655440000", group1.getGroupId());
    assertTrue(group1.isGuest());

    // UUID sans tirets
    EduIdGroup group2 = new EduIdGroup("550e8400e29b41d4a716446655440000");
    assertEquals("550e8400e29b41d4a716446655440000", group2.getGroupId());
    assertTrue(group2.isGuest());

    // ID court
    EduIdGroup group3 = new EduIdGroup("guest-group-123");
    assertEquals("guest-group-123", group3.getGroupId());
    assertTrue(group3.isGuest());
  }

  /**
   * Test avec des caractères spéciaux dans le groupId.
   */
  @Test
  public void testCreateGroupWithSpecialCharacters()
  {
    String specialId = "guest-group@eduid.ch";
    EduIdGroup group = new EduIdGroup(specialId);

    assertNotNull(group);
    assertEquals(specialId, group.getGroupId());
    assertEquals(specialId, group.getName());
    assertTrue(group.isGuest());
  }

  /**
   * Test avec un groupId très long.
   */
  @Test
  public void testCreateGroupWithLongId()
  {
    // Construire une chaîne longue (compatible Java 7/8)
    StringBuilder sb = new StringBuilder("very-long-guest-group-id-with-many-characters-");
    for (int i = 0; i < 100; i++)
    {
      sb.append("x");
    }
    String longId = sb.toString();
    
    EduIdGroup group = new EduIdGroup(longId);

    assertNotNull(group);
    assertEquals(longId, group.getGroupId());
    assertTrue(group.isGuest());
  }

  /**
   * Test avec une chaîne vide comme groupId.
   */
  @Test
  public void testCreateGroupWithEmptyString()
  {
    String emptyId = "";
    EduIdGroup group = new EduIdGroup(emptyId);

    assertNotNull(group);
    assertEquals(emptyId, group.getGroupId());
    assertEquals(emptyId, group.getName());
    assertTrue(group.isGuest());
  }

  /**
   * Test que le groupname est correctement initialisé.
   */
  @Test
  public void testGroupnameInitialization()
  {
    String groupId = "test-guest-group";
    EduIdGroup group = new EduIdGroup(groupId);

    // Le groupname doit être initialisé avec le groupId
    assertEquals(groupId, group.getGroupname());
    assertEquals(group.getName(), group.getGroupname());
  }

  /**
   * Test que deux groupes avec le même ID sont considérés différents
   * (car ce sont des instances différentes).
   */
  @Test
  public void testDifferentInstancesWithSameId()
  {
    String groupId = "same-id";
    EduIdGroup group1 = new EduIdGroup(groupId);
    EduIdGroup group2 = new EduIdGroup(groupId);

    // Les instances sont différentes
    assertNotSame(group1, group2);

    // Mais elles ont le même groupId
    assertEquals(group1.getGroupId(), group2.getGroupId());
    
    // Et toutes deux sont des groupes guests
    assertTrue(group1.isGuest());
    assertTrue(group2.isGuest());
  }

  /**
   * Test que toutes les opérations de modification lèvent bien des exceptions.
   */
  @Test
  public void testAllModificationOperationsThrowExceptions()
  {
    EduIdGroup group = new EduIdGroup("guest-group");
    EduIdUser user = new EduIdUser("guest-user-123");

    // Tester addMember
    try
    {
      group.addMember(user);
      fail("addMember devrait lever UnsupportedOperationException");
    }
    catch (UnsupportedOperationException e)
    {
      // Attendu
      assertTrue(e.getMessage().contains("read-only"));
    }

    // Tester removeMember
    try
    {
      group.removeMember(user);
      fail("removeMember devrait lever UnsupportedOperationException");
    }
    catch (UnsupportedOperationException e)
    {
      // Attendu
      assertTrue(e.getMessage().contains("read-only"));
    }

    // Tester isMember
    try
    {
      group.isMember(user);
      fail("isMember devrait lever UnsupportedOperationException");
    }
    catch (UnsupportedOperationException e)
    {
      // Attendu
      assertTrue(e.getMessage().contains("read-only"));
    }

    // Tester members
    try
    {
      group.members();
      fail("members devrait lever UnsupportedOperationException");
    }
    catch (UnsupportedOperationException e)
    {
      // Attendu
      assertTrue(e.getMessage().contains("read-only"));
    }
  }
}

