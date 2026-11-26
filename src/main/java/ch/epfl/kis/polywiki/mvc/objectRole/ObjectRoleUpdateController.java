/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.mvc.objectRole;

import ch.epfl.kis.polywiki.service.*;
import ch.epfl.kis.polywiki.validator.*;
import ch.epfl.kis.polywiki.system.mvc.controller.*;
import com.appilis.core.role.*;
import com.appilis.core.role.impl.datastore.*;

/**
 * ObjectRoleUpdateController
 */

public class ObjectRoleUpdateController extends UpdateController
{
  @Override
  public String securityCheck(Object object) throws Exception
  {
    ObjectRole objectRole = (ObjectRole) object;

    return SecurityService.controllerCanAdminObjectRole(this, objectRole);
  }
}