/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.validator;

import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.service.*;
import ch.epfl.kis.polywiki.role.IObjectRoleService;
import ch.epfl.kis.polywiki.role.ObjectRole;
import ch.epfl.kis.polywiki.role.impl.datastore.DatastoreObjectRoleService;
import ch.epfl.kis.polywiki.system.Factory;
import ch.epfl.kis.polywiki.system.*;
import com.appilis.core.validator.*;

import java.util.*;

/**
 * ObjectRoleValidator
 */
public class ObjectRoleValidator extends Validator
{
  private static final UserService _userService = Factory.get(UserService.class);
  private static final IObjectRoleService _objectRoleService = Factory.get(DatastoreObjectRoleService.class);
  private static final WikiService _wikiService = Factory.get(WikiService.class);
  private static final LdapGroupService _ldapGroupService = LdapGroupService.instance();

  public ObjectRoleValidator(Object object, Map<String, Object> values, int mode, Locale locale)
  {
    super(object, values, mode, locale);

    // objectId is set only in insert mode
    if (isInsertMode())
    {
      attribute("objectId", true);
      numeric();
      checkBusinessObject(getValueAsLong("objectId"));
    }
    // in update mode we don't check the objectId
    // so we must load it by hand
    else
    {
      ObjectRole objectRole = (ObjectRole) getObject();

      setAttribute("wiki", _wikiService.get(objectRole.getBusinessObjectId()));
    }

    // user / group is set only in insert mode
    if (isInsertMode())
    {
      attribute("principalName", true);
      alphanumeric("@.- _");

      boolean isGroup = getValueAsBoolean("isGroup");

      // group
      if (isGroup)
      {
        validateGroup(getValueAsString("principalName"));
      }
      // user
      else
      {
        validateUser(getValueAsString("principalName"));
      }
    }

    validateRole(getValueAsString("role"));
  }

  @Override
  public void completeObject()
  {
    // after the ObjectRole is validated we sets it's
    // calculated attributes
    ObjectRole objectRole = (ObjectRole) getObject();

    boolean isGroup = getValueAsBoolean("isGroup");

    String principalClassName;
    String principalName;
    String principalLabel;

    // group
    if (isGroup)
    {
      Group group = (Group) getAttribute("group");

      principalClassName = group.getClass().getName();
      principalName = group.getName();
      principalLabel = group.getLabel();
    }
    // user
    else
    {
      User user = (User) getAttribute("user");

      principalClassName = user.getClass().getName();
      principalName = user.getName();
      principalLabel = user.getLabel();
    }

    Wiki wiki = (Wiki) getAttribute("wiki");

    objectRole.setBusinessObjectClassName(Wiki.class.getName());
    objectRole.setBusinessObjectId(wiki.getId());

    // principal
    objectRole.setPrincipalClassName(principalClassName);
    objectRole.setPrincipalName(principalName);
    objectRole.setPrincipalLabel(principalLabel);
  }

  /**
   * Checks that the BusinessObject exists.
   *
   * @param id the BusinessObject id.
   */
  private void checkBusinessObject(long id)
  {
    if (attributeHasError())
    {
      return;
    }

    Wiki wiki = _wikiService.get(id);

    if (wiki == null)
    {
      error("error.wiki.name.404");
    }

    setAttribute("wiki", wiki);
  }

  /**
   * Validates the user.
   *
   * @param username the user identifier.
   */
  private void validateUser(String username)
  {
    if (attributeHasError())
    {
      return;
    }

    User user = _userService.get(username);

    if (user == null)
    {
      error("error.user.principalName.invalid");

      return;
    }

    setAttribute("user", user);

    Wiki wiki = (Wiki) getAttribute("wiki");

    // The principal can not have already a role in the wiki
    List roles = _objectRoleService.byPrincipalAndBusinessObject(user, wiki);

    if (!roles.isEmpty())
    {
      error("objectRole.error.principalName.existant", _locale);

      return;
    }
  }

  /**
   * Checks the group.
   *
   * @param name the group name.
   */
  private void validateGroup(String name)
  {
    if (attributeHasError())
    {
      return;
    }

    Group group = _ldapGroupService.byUniqueIdentifier(name);

    if (group == null)
    {
      error("error.user.principalName.invalid");

      return;
    }

    setAttribute("group", group);

    Wiki wiki = (Wiki) getAttribute("wiki");

    // The principal can not have already a role in the wiki
    List roles = _objectRoleService.byPrincipalAndBusinessObject(group, wiki);

    if (!roles.isEmpty())
    {
      error("objectRole.error.group.principalName.existant", _locale);

      return;
    }
  }

  /**
   * Validates the role.
   *
   * @param role the role.
   */
  private void validateRole(String role)
  {
    attribute("role", true);
    allowedValues(SecurityService.ROLES);

    if (attributeHasError())
    {
      return;
    }

    if (isUpdateMode())
    {
      Wiki wiki = (Wiki) getAttribute("wiki");

      if (!_objectRoleService.isUpdatePossible((ObjectRole) getObject(), role, wiki))
      {
        error("objectRole.error.principalName.notEnoughAdministrators", _locale);

        return;
      }
    }
  }
}