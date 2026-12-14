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
 * Unit tests for EntraIdGroup.
 * Verifies the behavior of the read-only Entra ID group model.
 */
public class EntraIdGroupTest extends BaseWikiTest
{
  @BeforeEach
  public void setUp() throws Exception
  {
    super.setUp();
  }

  /**
   * Test creating an EntraIdGroup with a valid UUID.
   */
  @Test
  public void testCreateEntraIdGroup()
  {
    String groupId = "550e8400-e29b-41d4-a716-446655440000";
    EntraIdGroup group = new EntraIdGroup(groupId);

    assertNotNull(group);
    assertEquals(groupId, group.getGroupId());
    assertEquals(groupId, group.getName());
    assertEquals(groupId, group.getGroupname());
  }

  /**
   * Test creating an EntraIdGroup with a null UUID.
   */
  @Test
  public void testCreateEntraIdGroupWithNull()
  {
    EntraIdGroup group = new EntraIdGroup(null);

    assertNotNull(group);
    assertNull(group.getGroupId());
    assertNull(group.getName());
  }

  /**
   * Test that getGroupId() returns the group UUID.
   */
  @Test
  public void testGetGroupId()
  {
    String groupId = "group-uuid-123";
    EntraIdGroup group = new EntraIdGroup(groupId);

    assertEquals(groupId, group.getGroupId());
  }

  /**
   * Test that isGuest() returns false for an EntraId group.
   */
  @Test
  public void testIsGuest()
  {
    EntraIdGroup group = new EntraIdGroup("group-uuid-123");

    assertFalse(group.isGuest());
  }

  /**
   * Test that getGroups() returns an empty list.
   */
  @Test
  public void testGetGroups()
  {
    EntraIdGroup group = new EntraIdGroup("group-uuid-123");

    List<Group> groups = group.getGroups();

    assertNotNull(groups);
    assertEquals(0, groups.size());
  }

  /**
   * Test that addMember() throws an UnsupportedOperationException.
   */
  @Test
  public void testAddMemberThrowsException()
  {
    EntraIdGroup group = new EntraIdGroup("group-uuid-123");
    EntraIdUser user = new EntraIdUser("user-123");

    assertThrows(UnsupportedOperationException.class, () -> group.addMember(user));
  }

  /**
   * Test that removeMember() throws an UnsupportedOperationException.
   */
  @Test
  public void testRemoveMemberThrowsException()
  {
    EntraIdGroup group = new EntraIdGroup("group-uuid-123");
    EntraIdUser user = new EntraIdUser("user-123");

    assertThrows(UnsupportedOperationException.class, () -> group.removeMember(user));
  }

  /**
   * Test that isMember() throws an UnsupportedOperationException.
   */
  @Test
  public void testIsMemberThrowsException()
  {
    EntraIdGroup group = new EntraIdGroup("group-uuid-123");
    EntraIdUser user = new EntraIdUser("user-123");

    assertThrows(UnsupportedOperationException.class, () -> group.isMember(user));
  }

  /**
   * Test that members() throws an UnsupportedOperationException.
   */
  @Test
  public void testMembersThrowsException()
  {
    EntraIdGroup group = new EntraIdGroup("group-uuid-123");

    assertThrows(UnsupportedOperationException.class, () -> group.members());
  }

  /**
   * Test with different UUID formats.
   */
  @Test
  public void testCreateGroupWithDifferentUuidFormats()
  {
    // Standard UUID
    EntraIdGroup group1 = new EntraIdGroup("550e8400-e29b-41d4-a716-446655440000");
    assertEquals("550e8400-e29b-41d4-a716-446655440000", group1.getGroupId());

    // UUID without dashes
    EntraIdGroup group2 = new EntraIdGroup("550e8400e29b41d4a716446655440000");
    assertEquals("550e8400e29b41d4a716446655440000", group2.getGroupId());

    // Short ID
    EntraIdGroup group3 = new EntraIdGroup("group-123");
    assertEquals("group-123", group3.getGroupId());
  }

  /**
   * Test with special characters in groupId.
   */
  @Test
  public void testCreateGroupWithSpecialCharacters()
  {
    String specialId = "group@domain.com";
    EntraIdGroup group = new EntraIdGroup(specialId);

    assertNotNull(group);
    assertEquals(specialId, group.getGroupId());
    assertEquals(specialId, group.getName());
  }

  /**
   * Test with a very long groupId.
   */
  @Test
  public void testCreateGroupWithLongId()
  {
    // Build a long string (Java 7/8 compatible)
    StringBuilder sb = new StringBuilder("very-long-group-id-with-many-characters-");
    for (int i = 0; i < 100; i++)
    {
      sb.append("x");
    }
    String longId = sb.toString();
    
    EntraIdGroup group = new EntraIdGroup(longId);

    assertNotNull(group);
    assertEquals(longId, group.getGroupId());
  }

  /**
   * Test with an empty string as groupId.
   */
  @Test
  public void testCreateGroupWithEmptyString()
  {
    String emptyId = "";
    EntraIdGroup group = new EntraIdGroup(emptyId);

    assertNotNull(group);
    assertEquals(emptyId, group.getGroupId());
    assertEquals(emptyId, group.getName());
  }

  /**
   * Test that groupname is correctly initialized.
   */
  @Test
  public void testGroupnameInitialization()
  {
    String groupId = "test-group-uuid";
    EntraIdGroup group = new EntraIdGroup(groupId);

    // Groupname must be initialized with groupId
    assertEquals(groupId, group.getGroupname());
    assertEquals(group.getName(), group.getGroupname());
  }

  /**
   * Test that two groups with the same UUID are considered different
   * (because they are different instances).
   */
  @Test
  public void testDifferentInstancesWithSameUuid()
  {
    String groupId = "same-uuid";
    EntraIdGroup group1 = new EntraIdGroup(groupId);
    EntraIdGroup group2 = new EntraIdGroup(groupId);

    // Instances are different
    assertNotSame(group1, group2);

    // But they have the same groupId
    assertEquals(group1.getGroupId(), group2.getGroupId());
  }

  /**
   * Test that all modification operations throw exceptions.
   */
  @Test
  public void testAllModificationOperationsThrowExceptions()
  {
    EntraIdGroup group = new EntraIdGroup("group-uuid");
    EntraIdUser user = new EntraIdUser("user-123");

    // Test addMember
    try
    {
      group.addMember(user);
      fail("addMember should throw UnsupportedOperationException");
    }
    catch (UnsupportedOperationException e)
    {
      // Expected
      assertTrue(e.getMessage().contains("read-only"));
    }

    // Test removeMember
    try
    {
      group.removeMember(user);
      fail("removeMember should throw UnsupportedOperationException");
    }
    catch (UnsupportedOperationException e)
    {
      // Expected
      assertTrue(e.getMessage().contains("read-only"));
    }

    // Test isMember
    try
    {
      group.isMember(user);
      fail("isMember should throw UnsupportedOperationException");
    }
    catch (UnsupportedOperationException e)
    {
      // Expected
      assertTrue(e.getMessage().contains("read-only"));
    }

    // Test members
    try
    {
      group.members();
      fail("members should throw UnsupportedOperationException");
    }
    catch (UnsupportedOperationException e)
    {
      // Expected
      assertTrue(e.getMessage().contains("read-only"));
    }
  }
}

