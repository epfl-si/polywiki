/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.mvc.objectRole;

import ch.epfl.kis.polywiki.service.*;
import ch.epfl.kis.polywiki.validator.*;
import com.appilis.core.mvc.controller.*;
import com.appilis.core.role.*;
import com.appilis.core.role.impl.datastore.*;

/**
 * ObjectRoleUpdateController
 */
@ControllerMeta
    (
        service = DatastoreObjectRoleService.class,
        validator = ObjectRoleValidator.class,
        success = "/private/objectRole/list.go?objectId=${objectRoleBusinessObject.id}",
        navigation =
            {
                "${objectRoleBusinessObject.objectType}.my:/private/${objectRoleBusinessObject.objectType}/my.go",
                "${objectRoleBusinessObject.name}:/private/${objectRoleBusinessObject.objectType}/manage.go?id=${objectRoleBusinessObject.id}",
                "objectRole.manage:/private/objectRole/list.go?objectId=${objectRoleBusinessObject.id}",
                "common.update"
            },
        title = "objectRole.manage.short"
    )
public class ObjectRoleUpdateController extends UpdateController
{
  @Override
  public String securityCheck(Object object) throws Exception
  {
    ObjectRole objectRole = (ObjectRole) object;

    return SecurityService.controllerCanAdminObjectRole(this, objectRole);
  }
}