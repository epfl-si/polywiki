/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.mvc.objectRole.group;

import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.service.*;
import com.appilis.core.mvc.controller.*;

import java.util.*;

/**
 * ObjectRoleGroupSelectController
 */
@ControllerMeta
    (
        path = "/private/objectRole/group/select.go",
        viewBase = "objectRole/group/select",
        navigation =
            {
                "${objectRoleBusinessObject.objectType}.my:/private/${objectRoleBusinessObject.objectType}/my.go",
                "${objectRoleBusinessObject.name}:/private/${objectRoleBusinessObject.objectType}/manage.go?id=${objectRoleBusinessObject.id}",
                "objectRole.manage:/private/objectRole/list.go?objectId=${objectRoleBusinessObject.id}",
                "objectRole.group.insert"
            },
        title = "objectRole.group.insert"
    )
public class ObjectRoleGroupSelectController extends ListController
{
  @Override
  public String securityCheck(Object object) throws Exception
  {
    return SecurityService.controllerCanAdminObjectRole(this);
  }

  @Override
  protected List find(String sort, int offset, int limit) throws Exception
  {
    User user = SecurityService.getUser();

    List<Group> results = user.getGroups();

    setAttribute(ATTRIBUTE_OBJECTS, results);

    return results;
  }

  @Override
  public long count() throws Exception
  {
    List results = (List) getAttribute(ATTRIBUTE_OBJECTS);

    return results.size();
  }
}