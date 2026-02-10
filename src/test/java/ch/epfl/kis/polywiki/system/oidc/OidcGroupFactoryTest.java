/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2025
 */

package ch.epfl.kis.polywiki.system.oidc;

import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.util.*;
import org.junit.*;
import static org.junit.Assert.*;

import java.util.*;

/**
 * Tests unitaires pour OidcGroupFactory.
 * Vérifie la création de groupes OIDC en fonction du provider.
 */
public class OidcGroupFactoryTest extends BaseWikiTest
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
   * Test la création d'un EntraIdGroup avec la factory.
   */
  @Test
  public void testCreateEntraIdGroup()
  {
    String groupId = "group-uuid-123";
    
    Group group = OidcGroupFactory.createGroup(entraIdConfig, groupId);
    
    assertNotNull(group);
    assertTrue(group instanceof EntraIdGroup);
    assertEquals(groupId, group.getName());
    assertEquals(groupId, ((EntraIdGroup) group).getGroupId());
    assertFalse(group.isGuest());
  }

  /**
   * Test la création d'un EduIdGroup avec la factory.
   */
  @Test
  public void testCreateEduIdGroup()
  {
    String groupId = "guest-group-uuid-123";
    
    Group group = OidcGroupFactory.createGroup(eduIdConfig, groupId);
    
    assertNotNull(group);
    assertTrue(group instanceof EduIdGroup);
    assertEquals(groupId, group.getName());
    assertEquals(groupId, ((EduIdGroup) group).getGroupId());
    assertTrue(group.isGuest());
  }

  /**
   * Test la création de plusieurs groupes Entra ID.
   */
  @Test
  public void testCreateMultipleEntraIdGroups()
  {
    List<String> groupIds = Arrays.asList("group-1", "group-2", "group-3");
    
    List<Group> groups = OidcGroupFactory.createGroups(entraIdConfig, groupIds);
    
    assertNotNull(groups);
    assertEquals(3, groups.size());
    
    for (int i = 0; i < groups.size(); i++)
    {
      assertTrue(groups.get(i) instanceof EntraIdGroup);
      assertEquals(groupIds.get(i), groups.get(i).getName());
      assertFalse(groups.get(i).isGuest());
    }
  }

  /**
   * Test la création de plusieurs groupes edu-ID.
   */
  @Test
  public void testCreateMultipleEduIdGroups()
  {
    List<String> groupIds = Arrays.asList("guest-group-1", "guest-group-2", "guest-group-3");
    
    List<Group> groups = OidcGroupFactory.createGroups(eduIdConfig, groupIds);
    
    assertNotNull(groups);
    assertEquals(3, groups.size());
    
    for (int i = 0; i < groups.size(); i++)
    {
      assertTrue(groups.get(i) instanceof EduIdGroup);
      assertEquals(groupIds.get(i), groups.get(i).getName());
      assertTrue(groups.get(i).isGuest());
    }
  }

  /**
   * Test avec une liste vide.
   */
  @Test
  public void testCreateGroupsWithEmptyList()
  {
    List<Group> groups = OidcGroupFactory.createGroups(entraIdConfig, new ArrayList<String>());
    
    assertNotNull(groups);
    assertEquals(0, groups.size());
  }

  /**
   * Test avec une liste null.
   */
  @Test
  public void testCreateGroupsWithNullList()
  {
    List<Group> groups = OidcGroupFactory.createGroups(entraIdConfig, null);
    
    assertNotNull(groups);
    assertEquals(0, groups.size());
  }

  /**
   * Test avec des IDs null ou vides (doivent être filtrés).
   */
  @Test
  public void testCreateGroupsWithInvalidIds()
  {
    List<String> groupIds = Arrays.asList("group-1", null, "", "  ", "group-2");
    
    List<Group> groups = OidcGroupFactory.createGroups(entraIdConfig, groupIds);
    
    assertNotNull(groups);
    assertEquals(2, groups.size());
    assertEquals("group-1", groups.get(0).getName());
    assertEquals("group-2", groups.get(1).getName());
  }

  /**
   * Test avec un ID de groupe null (doit retourner null ou lever une exception).
   */
  @Test
  public void testCreateGroupWithNullId()
  {
    Group group = OidcGroupFactory.createGroup(entraIdConfig, null);
    
    // May return null or a group with a null name depending on the implementation
    if (group != null)
    {
      assertNull(group.getName());
    }
  }

  /**
   * Test avec un ID de groupe vide.
   */
  @Test
  public void testCreateGroupWithEmptyId()
  {
    Group group = OidcGroupFactory.createGroup(entraIdConfig, "");
    
    assertNotNull(group);
    assertTrue(group.getName().isEmpty());
  }

  /**
   * Test avec différents formats d'UUID.
   */
  @Test
  public void testCreateGroupsWithDifferentIdFormats()
  {
    // UUID standard
    Group group1 = OidcGroupFactory.createGroup(entraIdConfig, "550e8400-e29b-41d4-a716-446655440000");
    assertNotNull(group1);
    assertTrue(group1 instanceof EntraIdGroup);

    // UUID sans tirets
    Group group2 = OidcGroupFactory.createGroup(entraIdConfig, "550e8400e29b41d4a716446655440000");
    assertNotNull(group2);
    assertTrue(group2 instanceof EntraIdGroup);

    // ID court
    Group group3 = OidcGroupFactory.createGroup(entraIdConfig, "grp123");
    assertNotNull(group3);
    assertTrue(group3 instanceof EntraIdGroup);
  }

  /**
   * Test avec un grand nombre de groupes.
   */
  @Test
  public void testCreateManyGroups()
  {
    List<String> manyGroupIds = new ArrayList<>();
    for (int i = 0; i < 100; i++)
    {
      manyGroupIds.add("group-" + i);
    }
    
    List<Group> groups = OidcGroupFactory.createGroups(entraIdConfig, manyGroupIds);
    
    assertNotNull(groups);
    assertEquals(100, groups.size());
    
    for (int i = 0; i < groups.size(); i++)
    {
      assertTrue(groups.get(i) instanceof EntraIdGroup);
      assertEquals("group-" + i, groups.get(i).getName());
    }
  }

  /**
   * Test que les groupes créés ont le bon type selon le provider.
   */
  @Test
  public void testGroupTypeMatchesProvider()
  {
    String groupId = "test-group-123";
    
    // Entra ID must create an EntraIdGroup (non-guest)
    Group entraIdGroup = OidcGroupFactory.createGroup(entraIdConfig, groupId);
    assertTrue(entraIdGroup instanceof EntraIdGroup);
    assertFalse(entraIdGroup.isGuest());
    
    // edu-ID must create an EduIdGroup (guest)
    Group eduIdGroup = OidcGroupFactory.createGroup(eduIdConfig, groupId);
    assertTrue(eduIdGroup instanceof EduIdGroup);
    assertTrue(eduIdGroup.isGuest());
  }

  /**
   * Test avec des caractères spéciaux dans les IDs de groupe.
   */
  @Test
  public void testCreateGroupsWithSpecialCharacters()
  {
    List<String> specialIds = Arrays.asList(
        "group@domain.com",
        "group-with-dashes",
        "group_with_underscores",
        "group.with.dots"
    );
    
    List<Group> groups = OidcGroupFactory.createGroups(entraIdConfig, specialIds);
    
    assertEquals(4, groups.size());
    for (int i = 0; i < groups.size(); i++)
    {
      assertEquals(specialIds.get(i), groups.get(i).getName());
    }
  }
}


