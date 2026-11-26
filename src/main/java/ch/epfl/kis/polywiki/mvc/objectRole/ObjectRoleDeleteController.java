/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.mvc.objectRole;

import ch.epfl.kis.polywiki.service.*;
import ch.epfl.kis.polywiki.model.BusinessObject;
import ch.epfl.kis.polywiki.system.mvc.controller.*;
import ch.epfl.kis.polywiki.role.IObjectRoleService;
import ch.epfl.kis.polywiki.role.ObjectRole;
import ch.epfl.kis.polywiki.role.impl.datastore.DatastoreObjectRoleService;
import ch.epfl.kis.polywiki.system.Factory;
import com.appilis.core.system.*;

/**
 * ObjectRoleDeleteController
 */

public class ObjectRoleDeleteController extends DeleteWithoutConfirmationController
{
  private static final IObjectRoleService _objectRoleService = Factory.get(DatastoreObjectRoleService.class);

  @Override
  public String securityCheck(Object object) throws Exception
  {
    ObjectRole objectRole = (ObjectRole) object;

    String security = SecurityService.controllerCanAdminObjectRole(this, objectRole);

    if (security != null)
    {
      return security;
    }

    // check if we have enough administrators, do the check only once
    if (!getBooleanAttribute("administratorsChecked"))
    {
      setAttribute("administratorsChecked", true);

      long[] ids = getLongsParameter("id");

      if (!_objectRoleService.isDeletePossible((BusinessObject) getAttribute("objectRoleBusinessObject"), ids))
      {
        return "notEnoughAdministrators";
      }
    }

    return null;
  }

  @Override
  public String getCancelView()
  {
    return redirect("/private/objectRole/list.go?objectId=" + getLongParameter("objectId"));
  }

  @Override
  protected void delete(Object object) throws Exception
  {
    _objectRoleService.delete((ObjectRole) object);
  }
}