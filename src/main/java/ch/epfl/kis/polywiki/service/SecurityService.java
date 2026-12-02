/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.service;

import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.util.*;
import ch.epfl.kis.polywiki.system.mvc.controller.*;
import ch.epfl.kis.polywiki.role.IRoleService;
import ch.epfl.kis.polywiki.role.IObjectRoleService;
import ch.epfl.kis.polywiki.role.ObjectRole;
import ch.epfl.kis.polywiki.role.impl.datastore.DatastoreObjectRoleService;
import ch.epfl.kis.polywiki.security.*;
import ch.epfl.kis.polywiki.system.Factory;
import ch.epfl.kis.polywiki.system.*;
import ch.epfl.kis.polywiki.util.*;

import java.io.*;
import java.util.*;

/**
 * SecurityService.
 */
public final class SecurityService
{
  private static final PageService _pageService = Factory.get(PageService.class);
  private static final PageArchiveService _pageArchiveService = Factory.get(PageArchiveService.class);
  private static final WikiService _wikiService = Factory.get(WikiService.class);
  private static final IObjectRoleService _objectRoleService = Factory.get(DatastoreObjectRoleService.class);
  private static final IRoleService _roleService = Factory.roleService();

  /**
   * The values of the roles.
   */
  private static final Map<String, Integer> ROLE_WEIGHT = new HashMap<>();

  /**
   * The role used for a reader (can just read a non-public wiki).
   */
  public static final String ROLE_READER = "reader";

  /**
   * The role used for an editor.
   */
  public static final String ROLE_EDITOR = "editor";

  /**
   * The role used for the owner of an object.
   */
  public static final String ROLE_OWNER = "owner";

  /**
   * The role used for an administrator (can do everything).
   */
  public static final String ROLE_ADMINISTRATOR = "administrator";

  /**
   * All the roles.
   */
  public static final String[] ROLES = {ROLE_READER, ROLE_EDITOR, ROLE_OWNER, ROLE_ADMINISTRATOR};

  static
  {
    ROLE_WEIGHT.put(ROLE_READER, 1);
    ROLE_WEIGHT.put(ROLE_EDITOR, 2);
    ROLE_WEIGHT.put(ROLE_OWNER, 3);
    ROLE_WEIGHT.put(ROLE_ADMINISTRATOR, 4);
  }

  private static final String[] ROLES_WIKI_EDIT = {ROLE_ADMINISTRATOR, ROLE_EDITOR};
  private static final String[] ROLES_WIKI_ADMIN = {ROLE_ADMINISTRATOR};

  /**
   * Private constructor.
   */
  private SecurityService()
  {
  }

  /**
   * Returns the current ISecurityContext or throws a SecurityException if it's null.
   *
   * @return the current ISecurityContext.
   */
  public static ISecurityContext getISecurityContext()
  {
    ISecurityContext context = SecurityContextService.getISecurityContext();

    if (context == null)
    {
      throw new SecurityException("No security context");
    }

    return context;
  }

  /**
   * Returns the current Principal or throws a SecurityException if there is no
   * security context.
   *
   * @return the current Principal.
   */
  public static User getUser()
  {
    return (User) getISecurityContext().getPrincipal();
  }

  /**
   * Returns the current Principal or null if there is none.
   *
   * @return the current Principal or null if there is none.
   */
  public static User getUserIfAny()
  {
    ISecurityContext context = SecurityContextService.getISecurityContext();

    if (context == null)
    {
      return null;
    }

    return (User) context.getPrincipal();
  }

  /**
   * Checks if the current Principal can insert a wiki.
   */
  public static void checkInsertWiki()
  {
    if (!canInsertWiki())
    {
      throw new SecurityException("User has not the right to create a wiki");
    }
  }

  /**
   * Checks if the current Principal can edit the given Wiki and
   * throws a SecurityException if it's not the case.
   *
   * @param wiki the wiki.
   */
  public static void checkEditWiki(Wiki wiki)
  {
    checkRoles(ROLES_WIKI_EDIT, wiki);
  }

  /**
   * Returns true if the current User can edit the given Wiki.
   *
   * @param wiki the Wiki.
   * @return true if the current User can edit the given Wiki.
   */
  public static boolean canEditWiki(Wiki wiki)
  {
    return hasRoles(ROLES_WIKI_EDIT, wiki);
  }

  /**
   * Returns true if the current User can delete a Comment
   * for the given Wiki.
   *
   * @param wiki the Wiki.
   * @return true if the current User can delete a Comment
   *         for the given Wiki.
   */
  public static boolean canDeleteComment(Wiki wiki)
  {
    return hasRoles(ROLES_WIKI_ADMIN, wiki);
  }

  /**
   * Returns true if the current Principal can administrate
   * the given Wiki.
   *
   * @param wiki the Wiki.
   */
  public static boolean canAdminWiki(Wiki wiki)
  {
    return hasRole(ROLE_ADMINISTRATOR, wiki);
  }

  /**
   * Checks if the User can view the given Wiki, and if not
   * returns the next view.
   *
   * @param controller the Controller.
   * @param wikiId the Wiki id.
   * @return the view.
   */
  public static String controllerCanReadWiki(Controller controller, long wikiId)
  {
    Wiki wiki = _wikiService.get(wikiId);

    if (wiki == null)
    {
      return controller.page404();
    }

    controller.setAttribute("wiki", wiki);

    if (!SecurityService.canReadWiki(wiki))
    {
      return controller.page403();
    }

    return null;
  }

  /**
   * Checks if the User can edit the given Page, and if not
   * returns the next view.
   *
   * @param controller the Controller.
   * @param pageId the Page id.
   * @return the view.
   */
  public static String controllerCanEditPage(Controller controller, long pageId)
  {
    Page page = _pageService.get(pageId);

    if (page == null)
    {
      return controller.page404();
    }

    Wiki wiki = page.getWiki();

    if (wiki == null)
    {
      return controller.page404();
    }

    controller.setAttribute("wiki", wiki);

    if (!SecurityService.canEditWiki(wiki))
    {
      return controller.page403();
    }

    controller.setAttribute("page", page);

    return null;
  }

  /**
   * Checks if the User can view the given PageArchive, and if not
   * returns the next view.
   *
   * @param controller the Controller.
   * @param id the PageArchive id.
   * @return the view.
   */
  public static String controllerCanViewPageArchive(Controller controller, long id)
  {
    PageArchive archive = _pageArchiveService.get(id);

    if (archive == null)
    {
      return controller.page404();
    }

    Page page = _pageService.get(archive.getPageId());

    if (page == null)
    {
      return controller.page404();
    }

    Wiki wiki = page.getWiki();

    if (wiki == null)
    {
      return controller.page404();
    }

    controller.setAttribute("archive", archive);
    controller.setAttribute("page", page);
    controller.setAttribute("wiki", wiki);

    if (!SecurityService.canReadWiki(wiki))
    {
      return controller.page403();
    }

    return null;
  }

  /**
   * Checks if the User can read the given Page, and if not
   * returns the next view.
   *
   * @param controller the Controller.
   * @param pageId the Page id.
   * @return the view.
   */
  public static String controllerCanReadPage(Controller controller, long pageId)
  {
    Page page = _pageService.get(pageId);

    if (page == null)
    {
      return controller.page404();
    }

    Wiki wiki = page.getWiki();

    if (wiki == null)
    {
      return controller.page404();
    }

    controller.setAttribute("wiki", wiki);

    if (!SecurityService.canReadWiki(wiki))
    {
      return controller.page403();
    }

    controller.setAttribute("page", page);

    return null;
  }

  /**
   * Checks if the User can edit the given Wiki, and if not
   * returns the next view.
   *
   * @param controller the Controller.
   * @param id the Wiki id.
   * @return the view.
   */
  public static String controllerCanEditWiki(Controller controller, long id)
  {
    return controllerCanEditWiki(controller, _wikiService.get(id));
  }

  /**
   * Checks if the User can edit the given Wiki, and if not
   * returns the next view.
   *
   * @param controller the Controller.
   * @param wiki the Wiki.
   * @return the view.
   */
  public static String controllerCanEditWiki(Controller controller, Wiki wiki)
  {
    if (wiki == null)
    {
      return controller.page404();
    }

    controller.setAttribute("wiki", wiki);

    if (!SecurityService.canEditWiki(wiki))
    {
      return controller.page403();
    }

    return null;
  }

  /**
   * Checks if the User can admin the given Wiki, and if not
   * returns the next view.
   *
   * @param controller the Controller.
   * @param wiki the Wiki.
   * @return the view.
   */
  public static String controllerCanAdminWiki(Controller controller, Wiki wiki)
  {
    if (wiki == null)
    {
      return controller.page404();
    }

    controller.setAttribute("wiki", wiki);

    if (!SecurityService.canAdminWiki(wiki))
    {
      return controller.page403();
    }

    return null;
  }

  /**
   * Checks if the current Principal can admin the given Wiki and
   * throws a SecurityException if it's not the case.
   *
   * @param wiki the wiki.
   */
  public static void checkAdminWiki(Wiki wiki)
  {
    checkRoles(ROLES_WIKI_ADMIN, wiki);
  }

  /**
   * Checks if the current principal has the right to insert a comment in the given page.
   *
   * @param page the Page;
   * * @return true if the current principal has the right to insert a comment in the given page.
   */
  public static boolean canInsertComment(Page page)
  {
    if (page == null)
    {
      return false;
    }

    User user = getUser();
    Wiki wiki = page.getWiki();

    // the wiki is public, everyone can insert comments
    if (wiki.getIsPublic())
    {
      return true;
    }

    return canReadWiki(wiki, user);
  }

  /**
   * Returns true if the current Principal can insert a wiki.
   *
   * @return true if the current Principal can insert a wiki.
   */
  public static boolean canInsertWiki()
  {
    return !getUser().isGuest();
  }

  /**
   * Returns true if the current Principal has the right to read the given wiki.
   *
   * @param wiki the wiki.
   * @return true if the current Principal has the right to read the given wiki.
   */
  public static boolean canReadWiki(Wiki wiki)
  {
    ISecurityContext context = SecurityContextService.getISecurityContext();

    User user = null;

    if (context != null)
    {
      user = (User) context.getPrincipal();
    }

    return canReadWiki(wiki, user);
  }

  /**
   * Returns true if the given User is root.
   *
   * @param user the user.
   * @return true if the given User is root.
   */
  public static boolean isRoot(User user)
  {
    if (user == null)
    {
      return false;
    }

    return _roleService.isUserInRole(user.getId(), "root");
  }

  /**
   * Checks if the given Principal has one of the required roles for the
   * given BusinessObject.
   *
   * @param requiredRoles the required roles.
   * @param businessObject the business object.
   */
  private static void checkRoles(String[] requiredRoles, BusinessObject businessObject)
  {
    // check if the user is root
    if (_roleService.isUserInRole(getUser().getId(), "root"))
    {
      return;
    }

    if (!hasRoles(requiredRoles, businessObject))
    {
      StringBuilder message = new StringBuilder("Principal " + getUser() + " has not at least one of the required roles (");

      for (int i = 0; i < requiredRoles.length; i++)
      {
        message.append(requiredRoles[i]);

        if (i + 1 != requiredRoles.length)
        {
          message.append(", ");
        }
      }

      message.append(") for businessObject ").append(businessObject);

      throw new SecurityException(message.toString());
    }
  }

  /**
   * Returns true if the given user (or one of his groups) has the given
   * objectRole.
   *
   * @param objectRole the ObjectRole to check.
   * @param user the user.
   * @return true if the given user (or one of his groups) has the given
   *         objectRole.
   */
  public static boolean belongsToUser(ObjectRole objectRole, User user)
  {
    // we check the user first
    if (objectRole.getPrincipalName().equals(user.getName()) &&
        objectRole.getPrincipalClassName().equals(user.getClass().getName()))
    {
      return true;
    }

    Collection<Group> groups = user.getGroups();

    if (groups == null)
    {
      return false;
    }

    for (Group group : groups)
    {
      if (objectRole.getPrincipalName().equals(group.getName()) &&
          objectRole.getPrincipalClassName().equals(group.getClass().getName()))
      {
        return true;
      }
    }

    return false;
  }

  /**
   * Returns true if the current Principal has the require role on the
   * given BusinessObject.
   *
   * @param requiredRole the required role.
   * @param businessObject the business object.
   * @return true if the current Principal has the require role on the
   *         given BusinessObject.
   */
  private static boolean hasRole(String requiredRole, BusinessObject businessObject)
  {
    String role = getRole(businessObject);

    return requiredRole.equals(role);
  }

  /**
   * Checks if the current Principal has one of the required roles for the
   * given BusinessObject.
   *
   * @param requiredRoles the required roles.
   * @param businessObject the business object.
   * @return true if the current Principal has one of the required roles for the
   *         given BusinessObject.
   */
  private static boolean hasRoles(String[] requiredRoles, BusinessObject businessObject)
  {
    if (businessObject == null)
    {
      return false;
    }

    String role = getRole(businessObject);

    if (role == null)
    {
      return false;
    }

    for (String requiredRole : requiredRoles)
    {
      if (requiredRole.equals(role))
      {
        return true;
      }
    }

    return false;
  }

  /**
   * Returns the security view for the User trying to read the given Wiki.
   * It's null if the User as read access, the login page if the User is
   * not logged, or "403" if the User has not read access.
   *
   * @param controller the Controller.
   * @param wiki the Wiki.
   * @param url the url to redirect the User to after authentication.
   * @return the security view, if any.
   * @throws java.io.IOException on IO error.
   */
  public static String controllerCanReadWiki(Controller controller, Wiki wiki, String url) throws IOException
  {
    if (wiki == null)
    {
      return controller.page404();
    }

    controller.setAttribute("wiki", wiki);

    // public Wiki
    if (wiki.getIsPublic())
    {
      return null;
    }

    User user = SecurityService.getUser();

    // User is not logged in, redirect to the private url (login page)
    if (user == null)
    {
      return controller.redirect(UrlService.privateUrl(wiki, url));
    }

    // User has read access
    if (canReadWiki(wiki))
    {
      return null;
    }

    return controller.page403();
  }

  /**
   * Returns true if the given user has the right to read the given wiki.
   *
   * @param user the user.
   * @param wiki the wiki.
   * @return true if the given Principal has the right to read the given wiki.
   */
  public static boolean canReadWiki(Wiki wiki, User user)
  {
    if (wiki == null)
    {
      return false;
    }

    if (wiki.getIsPublic())
    {
      return true;
    }

    if (user == null)
    {
      return false;
    }

    // check if the user is root
    if (_roleService.isUserInRole(user.getId(), "root"))
    {
      return true;
    }

    // we search all the ObjectRoles of the wiki
    Collection<ObjectRole> objectRolesByWiki;

    try
    {
      objectRolesByWiki = _objectRoleService.byBusinessObject(wiki);
    }
    catch (Exception e)
    {
      throw new RuntimeException(e);
    }

    for (ObjectRole objectRole : objectRolesByWiki)
    {
      if (belongsToUser(objectRole, user))
      {
        return true;
      }
    }

    return false;
  }

  /**
   * Checks if the current User can administrate the ObjectRole
   * and returns the corresponding view.
   *
   * @param controller the Controller.
   * @return the view.
   */
  public static String controllerCanAdminObjectRole(Controller controller)
  {
    // get the Wiki
    Wiki wiki = _wikiService.get(controller.getLongParameter("objectId"));

    if (wiki == null)
    {
      return controller.page404();
    }

    controller.setAttribute("wiki", wiki);

    // set the generic "objectRoleBusinessObject" attribute
    // for the ObjectRole view
    controller.setAttribute("objectRoleBusinessObject", wiki);

    // security check
    if (!canAdminWiki(wiki))
    {
      return controller.page403();
    }

    return null;
  }

  /**
   * Checks if the User can administrate the ObjectRole and
   * returns the corresponding view.
   *
   * @param controller the Controller.
   * @return the view.
   */
  public static String controllerCanAdminObjectRole(Controller controller, ObjectRole objectRole)
  {
    if (objectRole == null)
    {
      return controller.page404();
    }

    Wiki wiki = _wikiService.get(objectRole.getBusinessObjectId());

    if (wiki == null)
    {
      return controller.page404();
    }

    controller.setAttribute("wiki", wiki);

    // also set the generic "objectRoleBusinessObject" attribute for the ObjectRole view
    controller.setAttribute("objectRoleBusinessObject", wiki);

    if (!canAdminWiki(wiki))
    {
      return controller.page403();
    }

    return null;
  }

  /**
   * Returns the role that the current Principal have on the given BusinessObject.
   *
   * @param bo the BusinessObject.
   * @return the role that the current Principal have on the given BusinessObject.
   */
  public static String getRole(BusinessObject bo)
  {
    ISecurityContext context = SecurityContextService.getISecurityContext();

    if (context == null)
    {
      return null;
    }

    return getRole(bo, (User) context.getPrincipal());
  }

  /**
   * Returns the role that given User have on the given BusinessObject.
   *
   * @param bo the BusinessObject.
   * @param user the User.
   * @return the role that the given User have on the given BusinessObject.
   */
  public static String getRole(BusinessObject bo, User user)
  {
    // check if the user is root
    if (_roleService.isUserInRole(user.getId(), "root"))
    {
      return ROLE_ADMINISTRATOR;
    }

    String role = null;

    Collection objectRoles = _objectRoleService.byBusinessObject((Wiki) bo);

    for (Object object : objectRoles)
    {
      ObjectRole objectRole = (ObjectRole) object;

      // the role for the user itself always takes precedence over the role
      // assigned to one of it's group.
      if (objectRole.getPrincipalClassName().equals(user.getClass().getName()) &&
          objectRole.getPrincipalName().equals(user.getName()))
      {
        return objectRole.getRole();
      }

      if (belongsToUser(objectRole, user))
      {
        if (role == null)
        {
          role = objectRole.getRole();
        }
        else
        {
          // the role of a user is equals to the stronger role of it's groups
          int previousRoleValue = ROLE_WEIGHT.get(role);
          int currentRoleValue = ROLE_WEIGHT.get(objectRole.getRole());

          if (currentRoleValue > previousRoleValue)
          {
            role = objectRole.getRole();
          }
        }
      }
    }

    return role;
  }

  /**
   * Sets a valid user context (for test cases);
   *
   * @return the User used in the SecurityContext.
   */
  public static User setValidUserContext()
  {
    User user = DataGenerator.user();

    SecurityContextService.setSecurityContext(new TestSecurityContext(user.getName(), user.getId(), null, StringUtil.randomString(8)));

    TestSecurityContext context = (TestSecurityContext) SecurityContextService.getISecurityContext();

    context.setPrincipal(user);

    return user;
  }
}