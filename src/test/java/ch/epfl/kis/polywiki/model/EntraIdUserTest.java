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
 * Unit tests for EntraIdUser.
 * Verifies the behavior of the user model authenticated via Entra ID.
 */
public class EntraIdUserTest extends BaseWikiTest
{
  @BeforeEach
  public void setUp() throws Exception
  {
    super.setUp();
  }

  /**
   * Test creating an EntraIdUser with a uniqueId.
   */
  @Test
  public void testCreateEntraIdUser()
  {
    String uniqueId = "123456";
    EntraIdUser user = new EntraIdUser(uniqueId);

    assertNotNull(user);
    assertEquals(uniqueId, user.getName());
    assertNotNull(user.getGroups());
    assertEquals(0, user.getGroups().size());
  }

  /**
   * Test creating an EntraIdUser with a null uniqueId.
   */
  @Test
  public void testCreateEntraIdUserWithNullId()
  {
    EntraIdUser user = new EntraIdUser(null);

    assertNotNull(user);
    assertNull(user.getName());
    assertNotNull(user.getGroups());
  }

  /**
   * Test setting and getting groups.
   */
  @Test
  public void testSetAndGetGroups()
  {
    EntraIdUser user = new EntraIdUser("123456");

    // Test with a list of groups
    List<Group> groups = new ArrayList<>();
    EntraIdGroup group1 = new EntraIdGroup("group-uuid-1");
    EntraIdGroup group2 = new EntraIdGroup("group-uuid-2");
    groups.add(group1);
    groups.add(group2);

    user.setGroups(groups);

    assertNotNull(user.getGroups());
    assertEquals(2, user.getGroups().size());
    assertEquals(group1, user.getGroups().get(0));
    assertEquals(group2, user.getGroups().get(1));
  }

  /**
   * Test setting null groups.
   */
  @Test
  public void testSetGroupsWithNull()
  {
    EntraIdUser user = new EntraIdUser("123456");

    user.setGroups(null);

    assertNotNull(user.getGroups());
    assertEquals(0, user.getGroups().size());
  }

  /**
   * Test setting an empty list of groups.
   */
  @Test
  public void testSetGroupsWithEmptyList()
  {
    EntraIdUser user = new EntraIdUser("123456");

    user.setGroups(new ArrayList<>());

    assertNotNull(user.getGroups());
    assertEquals(0, user.getGroups().size());
  }

  /**
   * Test that isGuest() returns false for an EntraId user.
   */
  @Test
  public void testIsGuest()
  {
    EntraIdUser user = new EntraIdUser("123456");

    assertFalse(user.isGuest());
  }

  /**
   * Test setting and getting username.
   */
  @Test
  public void testSetAndGetUsername()
  {
    EntraIdUser user = new EntraIdUser("123456");

    user.setUsername("john.doe");

    assertEquals("john.doe", user.getUsername());
  }

  /**
   * Test setting and getting email.
   */
  @Test
  public void testSetAndGetEmail()
  {
    EntraIdUser user = new EntraIdUser("123456");

    user.setEmail("john.doe@epfl.ch");

    assertEquals("john.doe@epfl.ch", user.getEmail());
  }

  /**
   * Test setting and getting first name.
   */
  @Test
  public void testSetAndGetFirstName()
  {
    EntraIdUser user = new EntraIdUser("123456");

    user.setFirstName("John");

    assertEquals("John", user.getFirstName());
  }

  /**
   * Test setting and getting last name.
   */
  @Test
  public void testSetAndGetLastName()
  {
    EntraIdUser user = new EntraIdUser("123456");

    user.setLastName("Doe");

    assertEquals("Doe", user.getLastName());
  }

  /**
   * Test setting and getting numeric ID.
   */
  @Test
  public void testSetAndGetId()
  {
    EntraIdUser user = new EntraIdUser("123456");

    user.setId(999);

    assertEquals(999, user.getId());
  }

  /**
   * Test creating a complete user with all attributes.
   */
  @Test
  public void testCompleteUserAttributes()
  {
    EntraIdUser user = new EntraIdUser("123456");

    user.setId(999);
    user.setUsername("john.doe");
    user.setEmail("john.doe@epfl.ch");
    user.setFirstName("John");
    user.setLastName("Doe");

    List<Group> groups = new ArrayList<>();
    groups.add(new EntraIdGroup("group-1"));
    groups.add(new EntraIdGroup("group-2"));
    user.setGroups(groups);

    assertEquals("123456", user.getName());
    assertEquals(999, user.getId());
    assertEquals("john.doe", user.getUsername());
    assertEquals("john.doe@epfl.ch", user.getEmail());
    assertEquals("John", user.getFirstName());
    assertEquals("Doe", user.getLastName());
    assertEquals(2, user.getGroups().size());
    assertFalse(user.isGuest());
  }

  /**
   * Test that groups can be modified after initialization.
   */
  @Test
  public void testModifyGroups()
  {
    EntraIdUser user = new EntraIdUser("123456");

    List<Group> groups1 = new ArrayList<>();
    groups1.add(new EntraIdGroup("group-1"));
    user.setGroups(groups1);
    assertEquals(1, user.getGroups().size());

    List<Group> groups2 = new ArrayList<>();
    groups2.add(new EntraIdGroup("group-2"));
    groups2.add(new EntraIdGroup("group-3"));
    user.setGroups(groups2);
    assertEquals(2, user.getGroups().size());
  }

  /**
   * Test with a very long uniqueId (UUID format).
   */
  @Test
  public void testCreateUserWithLongUniqueId()
  {
    String longUniqueId = "550e8400-e29b-41d4-a716-446655440000";
    EntraIdUser user = new EntraIdUser(longUniqueId);

    assertNotNull(user);
    assertEquals(longUniqueId, user.getName());
  }

  /**
   * Test with special characters in uniqueId.
   */
  @Test
  public void testCreateUserWithSpecialCharacters()
  {
    String specialId = "user@domain.com";
    EntraIdUser user = new EntraIdUser(specialId);

    assertNotNull(user);
    assertEquals(specialId, user.getName());
  }
}

