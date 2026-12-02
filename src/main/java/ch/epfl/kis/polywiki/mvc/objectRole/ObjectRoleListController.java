/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.mvc.objectRole;

import ch.epfl.kis.polywiki.datastore.Sort;
import ch.epfl.kis.polywiki.service.*;
import ch.epfl.kis.polywiki.model.BusinessObject;
import ch.epfl.kis.polywiki.system.mvc.controller.*;
import ch.epfl.kis.polywiki.role.IObjectRoleService;
import ch.epfl.kis.polywiki.role.ObjectRole;
import ch.epfl.kis.polywiki.role.impl.datastore.DatastoreObjectRoleService;
import ch.epfl.kis.polywiki.system.Factory;
import ch.epfl.kis.polywiki.system.*;

import java.util.*;
import org.springframework.stereotype.Controller;
import ch.epfl.kis.polywiki.role.impl.datastore.DatastoreObjectRoleService;

/**
 * ObjectRoleListController
 */

@Controller
public class ObjectRoleListController extends ListController
{
  private static final IObjectRoleService _objectRoleService = Factory.get(DatastoreObjectRoleService.class);

  @Override
  public String securityCheck(Object object) throws Exception
  {
    return SecurityService.controllerCanAdminObjectRole(this);
  }

  @Override
  protected List find(Sort sort, int offset, int limit) throws Exception
  {
    BusinessObject businessObject = (BusinessObject) getAttribute("objectRoleBusinessObject");

    return _objectRoleService.byBusinessObject(businessObject, sort, offset, limit);
  }

  @Override
  protected Sort getSortDefault()
  {
    return Sort.asc("principalLabel");
  }

  @Override
  protected long count() throws Exception
  {
    BusinessObject businessObject = (BusinessObject) getAttribute("objectRoleBusinessObject");

    return _objectRoleService.countByBusinessObject(businessObject);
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
  public String[] getDefaultNavigation()
  {
    return new String[] { "${objectRoleBusinessObject.objectType}.my:/private/${objectRoleBusinessObject.objectType}/my.go", "${objectRoleBusinessObject.name}:/private/${objectRoleBusinessObject.objectType}/manage.go?id=${objectRoleBusinessObject.id}", "objectRole.manage" };
  }
}
