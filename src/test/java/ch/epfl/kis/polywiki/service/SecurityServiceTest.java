/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.service;

import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.util.*;
import ch.epfl.kis.polywiki.system.mvc.controller.*;
import ch.epfl.kis.polywiki.test.mvc.*;
import ch.epfl.kis.polywiki.role.*;
import ch.epfl.kis.polywiki.role.impl.datastore.*;
import ch.epfl.kis.polywiki.security.*;
import ch.epfl.kis.polywiki.system.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * SecurityServiceTestCase
 * 
 * Note: Tests use EntraIdGroupService which works with groups from OIDC claims.
 * Some tests may need to be adapted if specific group configurations are required.
 */
public class SecurityServiceTest extends BaseWikiTest
{
  private IObjectRoleService _objectRoleService;
  private WikiService _wikiService;

  private IRoleService _roleService;
  private PageArchiveService _pageArchiveService;

  @BeforeEach
  public void setUp() throws Exception
  {
    super.setUp();

    _objectRoleService = Factory.get(DatastoreObjectRoleService.class);
    _wikiService = Factory.get(WikiService.class);
    _roleService = Factory.roleService();
    _pageArchiveService = Factory.get(PageArchiveService.class);
  }

  @AfterEach
  public void after()
  {
    SecurityContextService.removeSecurityContext();
  }

  @Test
  public void canReadWiki() throws Exception
  {
    User owner = setValidUserContext();

    Wiki privateWiki = DataGenerator.insertPrivateWiki();
    Wiki publicWiki  = DataGenerator.insertPublicWiki();

    User other = setValidUserContext();

    // other - false
    assertFalse(SecurityService.canReadWiki(null));
    assertFalse(SecurityService.canReadWiki(null, null));
    assertFalse(SecurityService.canReadWiki(privateWiki));
    assertFalse(SecurityService.canReadWiki(privateWiki, null));
    assertFalse(SecurityService.canReadWiki(privateWiki, other));

    // other - true
    assertTrue(SecurityService.canReadWiki(publicWiki));
    assertTrue(SecurityService.canReadWiki(publicWiki, null));
    assertTrue(SecurityService.canReadWiki(publicWiki, other));

    // cleanup
    setUserContext(owner);

    _wikiService.delete(publicWiki);
    _wikiService.delete(privateWiki);
  }

  @Test
  public void root() throws Exception
  {
    User user = setValidUserContext();

    assertFalse(SecurityService.isRoot(null));
    assertFalse(SecurityService.isRoot(user));

    Wiki wiki = DataGenerator.insertWiki();

    User normal = new TestUser("normal");

    assertFalse(SecurityService.isRoot(normal));

    // cleanup
    _wikiService.delete(wiki);
  }

  @Test
  public void getISecurityContext()
  {
    try
    {
      SecurityService.getISecurityContext();

      fail();
    }
    catch (Exception e)
    {
      // expected
    }
  }

  @Test
  public void getUserIfAny()
  {
    assertNull(SecurityService.getUserIfAny());
  }

  @Test
  public void checkInsertWiki()
  {
    User guest = new EduIdUser("guest");

    setUserContext(guest);

    assertFalse(SecurityService.canInsertWiki());

    try
    {
      SecurityService.checkInsertWiki();

      fail();
    }
    catch (Exception e)
    {
      // expected
    }
  }

  @Test
  public void controllersNull() throws Exception
  {
    Controller controller = new MockController();

    assertEquals("404", SecurityService.controllerCanAdminObjectRole(controller));
    assertEquals("404", SecurityService.controllerCanAdminObjectRole(controller, null));
    assertEquals("404", SecurityService.controllerCanAdminWiki(controller, null));
    assertEquals("404", SecurityService.controllerCanEditPage(controller, 0));
    assertEquals("404", SecurityService.controllerCanEditWiki(controller, null));
    assertEquals("404", SecurityService.controllerCanReadPage(controller, 0));
    assertEquals("404", SecurityService.controllerCanReadWiki(controller, 0));
    assertEquals("404", SecurityService.controllerCanReadWiki(controller, null, null));
    assertEquals("404", SecurityService.controllerCanViewPageArchive(controller, 0));
  }

  @Test
  public void canNull()
  {
    assertFalse(SecurityService.canInsertComment(null));
    assertFalse(SecurityService.canAdminWiki(null));
    assertFalse(SecurityService.canDeleteComment(null));
    assertFalse(SecurityService.canEditWiki(null));
    assertFalse(SecurityService.canReadWiki(null));
  }

  /**
   * testCanInsertComment
   *
   * @throws Exception on error.
   */
  @Test
  public void canInsertComment() throws Exception
  {
    // owner
    User owner = setValidUserContext();

    Wiki publicWiki = DataGenerator.insertWiki();
    Wiki privateWiki = DataGenerator.insertWiki();

    publicWiki.setIsPublic(true);
    privateWiki.setIsPublic(false);

    _wikiService.update(publicWiki);
    _wikiService.update(privateWiki);

    Page publicPage = DataGenerator.page(publicWiki);
    Page privatePage = DataGenerator.page(privateWiki);

    assertTrue(SecurityService.canInsertComment(publicPage));
    assertTrue(SecurityService.canInsertComment(privatePage));

    // every user should be able to insert a comment in a public wiki, not in a private one
    User other = DataGenerator.user();

    setUserContext(other);

    assertTrue(SecurityService.canInsertComment(publicPage));
    assertFalse(SecurityService.canInsertComment(privatePage));

    // reader
    ObjectRole role = _objectRoleService.addRole(SecurityService.ROLE_READER, other, other.getLabel(), privateWiki);

    assertTrue(SecurityService.canInsertComment(privatePage));

    // editor
    _objectRoleService.delete(role);

    role = _objectRoleService.addRole(SecurityService.ROLE_EDITOR, other, other.getLabel(), privateWiki);

    assertTrue(SecurityService.canInsertComment(privatePage));

    // administrator
    _objectRoleService.delete(role);

    _objectRoleService.addRole(SecurityService.ROLE_ADMINISTRATOR, other, other.getLabel(), privateWiki);

    assertTrue(SecurityService.canInsertComment(privatePage));

    setUserContext(owner);

    _wikiService.delete(publicWiki);
    _wikiService.delete(privateWiki);
  }

  @Test
  public void roles() throws Exception
  {
    // owner
    User owner = setValidUserContext();

    Wiki wiki = DataGenerator.insertPrivateWiki();
    Wiki otherWiki = DataGenerator.insertPrivateWiki();
    Page page = DataGenerator.insertPage(wiki);
    Page otherPage = DataGenerator.insertPage(otherWiki);
    DataGenerator.insertComment(page);

    // owner
    assertAdminRole(wiki, page);
    assertAdminRole(otherWiki, otherPage);

    // nobody
    User nobody = setValidUserContext();
    assertNoRole(wiki, page);

    // reader
    User reader = setValidUserContext();
    _objectRoleService.addRole(SecurityService.ROLE_READER, reader, reader.getLabel(), wiki);
    assertReaderRole(wiki, page);
    assertNoRole(otherWiki, otherPage);

    // editor
    User editor = setValidUserContext();
    _objectRoleService.addRole(SecurityService.ROLE_EDITOR, editor, editor.getLabel(), wiki);
    assertEditorRole(wiki, page);
    assertNoRole(otherWiki, otherPage);

    // admin
    User admin = setValidUserContext();
    _objectRoleService.addRole(SecurityService.ROLE_ADMINISTRATOR, admin, admin.getLabel(), wiki);
    assertAdminRole(wiki, page);
    assertNoRole(otherWiki, otherPage);

    // make sure it's still correct
    setUserContext(nobody);
    assertNoRole(wiki, page);
    assertNoRole(otherWiki, otherPage);

    setUserContext(reader);
    assertReaderRole(wiki, page);
    assertNoRole(otherWiki, otherPage);

    setUserContext(editor);
    assertEditorRole(wiki, page);
    assertNoRole(otherWiki, otherPage);

    setUserContext(admin);
    assertAdminRole(wiki, page);
    assertNoRole(otherWiki, otherPage);

    setUserContext(owner);
    assertAdminRole(wiki, page);

    // cleanup
    setUserContext(owner);

    _wikiService.delete(wiki);
  }

  /**
   * Asserts that the current User has a no role
   * for the given Wiki.
   *
   * @param wiki the Wiki.
   */
  private void assertNoRole(Wiki wiki, Page page) throws Exception
  {
    User user = SecurityService.getUser();

    // not root
    assertFalse(SecurityService.isRoot(user));

    // user
    assertEquals(user, SecurityService.getUserIfAny());

    // role
    assertNull(SecurityService.getRole(wiki));

    // wiki - can forbidden
    assertFalse(SecurityService.canReadWiki(wiki));
    assertFalse(SecurityService.canReadWiki(wiki, user));
    assertFalse(SecurityService.canReadWiki(wiki, user));
    assertFalse(SecurityService.canEditWiki(wiki));
    assertFalse(SecurityService.canAdminWiki(wiki));

    // comment - can forbidden
    assertFalse(SecurityService.canInsertComment(page));

    // comment - can forbidden
    assertFalse(SecurityService.canDeleteComment(wiki));

    // wiki - check allowed
    SecurityService.checkInsertWiki();

    // wiki - check forbidden
    try
    {
      SecurityService.checkAdminWiki(wiki);

      fail();
    }
    catch (Exception e)
    {
      // expected
    }

    try
    {
      SecurityService.checkEditWiki(wiki);

      fail();
    }
    catch (Exception e)
    {
      // expected
    }


    // controller
    MockController controller = new MockController();

    controller.getMockRequest().setParameter("objectId", String.valueOf(wiki.getId()));

    // wiki - controller forbidden
    assertEquals("403", SecurityService.controllerCanReadWiki(controller, wiki.getId()));
    assertEquals("403", SecurityService.controllerCanReadWiki(controller, wiki, "/"));
    assertEquals("403", SecurityService.controllerCanEditWiki(controller, wiki.getId()));
    assertEquals("403", SecurityService.controllerCanAdminWiki(controller, wiki));

    // page - controller forbidden
    assertEquals("403", SecurityService.controllerCanReadPage(controller, page.getId()));
    assertEquals("403", SecurityService.controllerCanEditPage(controller, page.getId()));

    // pageArchive - controller forbidden
    PageArchive archive = _pageArchiveService.byPage(page.getId(), null, 0, 1).get(0);
    assertEquals("403", SecurityService.controllerCanViewPageArchive(controller, archive.getId()));

    // objectRole - controller forbidden
    ObjectRole objectRole = _objectRoleService.byBusinessObject(wiki).get(0);

    assertEquals("403", SecurityService.controllerCanAdminObjectRole(controller));
    assertEquals("403", SecurityService.controllerCanAdminObjectRole(controller, objectRole));
  }

  /**
   * Asserts that the current User has a reader role
   * for the given Wiki.
   *
   * @param wiki the Wiki.
   */
  private void assertReaderRole(Wiki wiki, Page page) throws Exception
  {
    User user = SecurityService.getUser();

    // not root
    assertFalse(SecurityService.isRoot(user));

    // user
    assertEquals(user, SecurityService.getUserIfAny());

    // role
    assertEquals(SecurityService.ROLE_READER, SecurityService.getRole(wiki));

    // wiki - can allowed
    assertTrue(SecurityService.canReadWiki(wiki));
    assertTrue(SecurityService.canReadWiki(wiki, user));
    assertTrue(SecurityService.canReadWiki(wiki, user));

    // wiki - can forbidden
    assertFalse(SecurityService.canEditWiki(wiki));
    assertFalse(SecurityService.canAdminWiki(wiki));

    // comment - can allowed
    assertTrue(SecurityService.canInsertComment(page));

    // comment - can forbidden
    assertFalse(SecurityService.canDeleteComment(wiki));

    // wiki - check allowed
    SecurityService.checkInsertWiki();

    // wiki - check forbidden
    try
    {
      SecurityService.checkAdminWiki(wiki);

      fail();
    }
    catch (Exception e)
    {
      // expected
    }

    try
    {
      SecurityService.checkEditWiki(wiki);

      fail();
    }
    catch (Exception e)
    {
      // expected
    }


    // controller
    MockController controller = new MockController();

    controller.getMockRequest().setParameter("objectId", String.valueOf(wiki.getId()));

    // wiki - controller allowed
    assertNull(SecurityService.controllerCanReadWiki(controller, wiki.getId()));
    assertNull(SecurityService.controllerCanReadWiki(controller, wiki, "/"));

    // wiki - controller forbidden
    assertEquals("403", SecurityService.controllerCanEditWiki(controller, wiki.getId()));
    assertEquals("403", SecurityService.controllerCanAdminWiki(controller, wiki));

    // page - controller allowed
    assertNull(SecurityService.controllerCanReadPage(controller, page.getId()));

    // page - controller forbidden
    assertEquals("403", SecurityService.controllerCanEditPage(controller, page.getId()));

    // pageArchive - controller allowed
    PageArchive archive = _pageArchiveService.byPage(page.getId(), null, 0, 1).get(0);
    assertNull(SecurityService.controllerCanViewPageArchive(controller, archive.getId()));

    // objectRole - controller forbidden
    ObjectRole objectRole = _objectRoleService.byBusinessObject(wiki).get(0);

    assertEquals("403", SecurityService.controllerCanAdminObjectRole(controller));
    assertEquals("403", SecurityService.controllerCanAdminObjectRole(controller, objectRole));
  }

  /**
   * Asserts that the current User has an editor role
   * for the given Wiki.
   *
   * @param wiki the Wiki.
   */
  private void assertEditorRole(Wiki wiki, Page page) throws Exception
  {
    User user = SecurityService.getUser();

    // not root
    assertFalse(SecurityService.isRoot(user));

    // user
    assertEquals(user, SecurityService.getUserIfAny());

    // role
    assertEquals(SecurityService.ROLE_EDITOR, SecurityService.getRole(wiki));

    // wiki - can allowed
    assertTrue(SecurityService.canReadWiki(wiki));
    assertTrue(SecurityService.canReadWiki(wiki, user));
    assertTrue(SecurityService.canReadWiki(wiki, user));
    assertTrue(SecurityService.canEditWiki(wiki));

    // wiki - can forbidden
    assertFalse(SecurityService.canAdminWiki(wiki));

    // comment - can allowed
    assertTrue(SecurityService.canInsertComment(page));

    // comment - can forbidden
    assertFalse(SecurityService.canDeleteComment(wiki));

    // wiki - check allowed
    SecurityService.checkEditWiki(wiki);
    SecurityService.checkInsertWiki();

    // wiki - check forbidden
    try
    {
      SecurityService.checkAdminWiki(wiki);

      fail();
    }
    catch (Exception e)
    {
      // expected
    }

    // controller
    MockController controller = new MockController();

    controller.getMockRequest().setParameter("objectId", String.valueOf(wiki.getId()));

    // wiki - controller allowed
    assertNull(SecurityService.controllerCanReadWiki(controller, wiki.getId()));
    assertNull(SecurityService.controllerCanReadWiki(controller, wiki, "/"));
    assertNull(SecurityService.controllerCanEditWiki(controller, wiki.getId()));

    // wiki - controller forbidden
    assertEquals("403", SecurityService.controllerCanAdminWiki(controller, wiki));

    // page - controller allowed
    assertNull(SecurityService.controllerCanReadPage(controller, page.getId()));
    assertNull(SecurityService.controllerCanEditPage(controller, page.getId()));

    // pageArchive - controller allowed
    PageArchive archive = _pageArchiveService.byPage(page.getId(), null, 0, 1).get(0);
    assertNull(SecurityService.controllerCanViewPageArchive(controller, archive.getId()));

    // objectRole - controller forbidden
    ObjectRole objectRole = _objectRoleService.byBusinessObject(wiki).get(0);

    assertEquals("403", SecurityService.controllerCanAdminObjectRole(controller));
    assertEquals("403", SecurityService.controllerCanAdminObjectRole(controller, objectRole));
  }

  /**
   * Asserts that the current User has an admin role
   * for the given Wiki.
   *
   * @param wiki the Wiki.
   */
  private void assertAdminRole(Wiki wiki, Page page) throws Exception
  {
    assertAdminRole(wiki, page, false);
  }

  /**
   * Asserts that the current User has an admin role
   * for the given Wiki.
   *
   * @param wiki the Wiki.
   */
  private void assertAdminRole(Wiki wiki, Page page, boolean isRoot) throws Exception
  {
    User user = SecurityService.getUser();

    // isRoot
    assertEquals(isRoot, SecurityService.isRoot(user));

    // user
    assertEquals(user, SecurityService.getUserIfAny());

    // role
    assertEquals(SecurityService.ROLE_ADMINISTRATOR, SecurityService.getRole(wiki));

    // wiki - can allowed
    assertTrue(SecurityService.canReadWiki(wiki));
    assertTrue(SecurityService.canReadWiki(wiki, user));
    assertTrue(SecurityService.canReadWiki(wiki, user));
    assertTrue(SecurityService.canEditWiki(wiki));
    assertTrue(SecurityService.canAdminWiki(wiki));

    // comment - can allowed
    assertTrue(SecurityService.canInsertComment(page));
    assertTrue(SecurityService.canDeleteComment(wiki));

    // wiki - check allowed
    SecurityService.checkEditWiki(wiki);
    SecurityService.checkInsertWiki();
    SecurityService.checkAdminWiki(wiki);

    // controller
    MockController controller = new MockController();

    controller.getMockRequest().setParameter("objectId", String.valueOf(wiki.getId()));

    // wiki - controller allowed
    assertNull(SecurityService.controllerCanReadWiki(controller, wiki.getId()));
    assertNull(SecurityService.controllerCanReadWiki(controller, wiki, "/"));
    assertNull(SecurityService.controllerCanEditWiki(controller, wiki.getId()));
    assertNull(SecurityService.controllerCanAdminWiki(controller, wiki));

    // page - controller allowed
    assertNull(SecurityService.controllerCanReadPage(controller, page.getId()));
    assertNull(SecurityService.controllerCanEditPage(controller, page.getId()));

    // pageArchive - controller allowed
    PageArchive archive = _pageArchiveService.byPage(page.getId(), null, 0, 1).get(0);
    assertNull(SecurityService.controllerCanViewPageArchive(controller, archive.getId()));

    // objectRole - controller allowed
    ObjectRole objectRole = _objectRoleService.byBusinessObject(wiki).get(0);

    assertNull(SecurityService.controllerCanAdminObjectRole(controller));
    assertNull(SecurityService.controllerCanAdminObjectRole(controller, objectRole));
  }
}
