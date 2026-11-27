/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.mvc.objectRole;

import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.service.*;
import ch.epfl.kis.polywiki.validator.*;
import ch.epfl.kis.polywiki.system.mvc.controller.*;
import ch.epfl.kis.polywiki.util.*;
import org.springframework.stereotype.Controller;
import ch.epfl.kis.polywiki.role.impl.datastore.DatastoreObjectRoleService;
import ch.epfl.kis.polywiki.validator.ObjectRoleValidator;

/**
 * ObjectRoleInsertController
 */

@Controller
public class ObjectRoleInsertController extends InsertController
{
  private static final LdapGroupService _ldapGroupService = LdapGroupService.instance();

  @Override
  public String securityCheck(Object object) throws Exception
  {
    return SecurityService.controllerCanAdminObjectRole(this);
  }

  @Override
  public void beforeIndex() throws Exception
  {
    // do we have a group?
    String groupId = getAlphanumericParameter("groupId", null);

    if (!Check.isEmpty(groupId))
    {
      Group group = _ldapGroupService.byUniqueIdentifier(groupId);

      if (group != null)
      {
        setAttribute("group", group);
      }
    }

    addLongValue("objectId");

    // default values
    if (!hasErrors())
    {
      addValue("role", SecurityService.ROLE_EDITOR);
    }
  }

  @Override
  public Class<?> getDefaultService()
  {
    return DatastoreObjectRoleService.class;
  }

  @Override
  public String getDefaultTitle()
  {
    return "objectRole.insert";
  }

  @Override
  public String getDefaultSuccess()
  {
    return "/private/objectRole/list.go?objectId=${objectRoleBusinessObject.id}";
  }

  @Override
  public Class<?> getDefaultValidator()
  {
    return ObjectRoleValidator.class;
  }

  @Override
  public String[] getDefaultNavigation()
  {
    return new String[] { "${objectRoleBusinessObject.objectType}.my:/private/${objectRoleBusinessObject.objectType}/my.go", "${objectRoleBusinessObject.name}:/private/${objectRoleBusinessObject.objectType}/manage.go?id=${objectRoleBusinessObject.id}", "objectRole.manage:/private/objectRole/list.go?objectId=${objectRoleBusinessObject.id}", "objectRole.insert" };
  }
}
