/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.mvc.objectRole;

import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.service.*;
import ch.epfl.kis.polywiki.validator.*;
import ch.epfl.kis.polywiki.system.mvc.controller.*;
import com.appilis.core.role.impl.datastore.*;
import ch.epfl.kis.polywiki.util.*;

/**
 * ObjectRoleInsertController
 */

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
}