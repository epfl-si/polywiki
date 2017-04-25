/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.mvc.objectRole;

import ch.epfl.kis.polywiki.service.*;
import com.appilis.core.model.*;
import com.appilis.core.mvc.controller.*;
import com.appilis.core.role.*;
import com.appilis.core.role.impl.datastore.*;
import com.appilis.core.system.*;

import java.util.*;

/**
 * ObjectRoleListController
 */
@ControllerMeta
    (
        service = DatastoreObjectRoleService.class,
        sort = "principalLabel",
        navigation =
            {
                "${objectRoleBusinessObject.objectType}.my:/private/${objectRoleBusinessObject.objectType}/my.go",
                "${objectRoleBusinessObject.name}:/private/${objectRoleBusinessObject.objectType}/manage.go?id=${objectRoleBusinessObject.id}",
                "objectRole.manage"
            },
        title = "objectRole.manage.short"
    )
public class ObjectRoleListController extends ListController
{
  private static final IObjectRoleService _objectRoleService = Factory.get(DatastoreObjectRoleService.class);

  @Override
  public String securityCheck(Object object) throws Exception
  {
    return SecurityService.controllerCanAdminObjectRole(this);
  }

  @Override
  protected List find(String sort, int offset, int limit) throws Exception
  {
    BusinessObject businessObject = (BusinessObject) getAttribute("objectRoleBusinessObject");

    return _objectRoleService.byBusinessObject(businessObject, sort, offset, limit);
  }

  @Override
  protected long count() throws Exception
  {
    BusinessObject businessObject = (BusinessObject) getAttribute("objectRoleBusinessObject");

    return _objectRoleService.countByBusinessObject(businessObject);
  }
}