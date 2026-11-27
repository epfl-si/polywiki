/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.mvc.objectRole;

import ch.epfl.kis.polywiki.service.*;
import ch.epfl.kis.polywiki.validator.*;
import ch.epfl.kis.polywiki.system.mvc.controller.*;
import ch.epfl.kis.polywiki.role.ObjectRole;
import org.springframework.stereotype.Controller;
import ch.epfl.kis.polywiki.role.impl.datastore.DatastoreObjectRoleService;
import ch.epfl.kis.polywiki.validator.ObjectRoleValidator;

/**
 * ObjectRoleUpdateController
 */

@Controller
public class ObjectRoleUpdateController extends UpdateController
{
  @Override
  public String securityCheck(Object object) throws Exception
  {
    ObjectRole objectRole = (ObjectRole) object;

    return SecurityService.controllerCanAdminObjectRole(this, objectRole);
  }

  @Override
  public Class<?> getDefaultService()
  {
    return DatastoreObjectRoleService.class;
  }

  @Override
  public String getDefaultTitle()
  {
    return "objectRole.manage.short";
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
    return new String[] { "${objectRoleBusinessObject.objectType}.my:/private/${objectRoleBusinessObject.objectType}/my.go", "${objectRoleBusinessObject.name}:/private/${objectRoleBusinessObject.objectType}/manage.go?id=${objectRoleBusinessObject.id}", "objectRole.manage:/private/objectRole/list.go?objectId=${objectRoleBusinessObject.id}", "common.update" };
  }
}
