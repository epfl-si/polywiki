/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.mvc.objectRole.group;

import ch.epfl.kis.polywiki.datastore.Sort;
import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.service.*;
import ch.epfl.kis.polywiki.system.mvc.controller.*;

import java.util.*;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * ObjectRoleGroupSelectController
 */

@Controller
@RequestMapping("/private/objectRole/group/select.go")
public class ObjectRoleGroupSelectController extends ListController
{
  @Override
  public String securityCheck(Object object) throws Exception
  {
    return SecurityService.controllerCanAdminObjectRole(this);
  }

  @Override
  protected List find(Sort sort, int offset, int limit) throws Exception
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

  @Override
  public String getDefaultViewBase()
  {
    return "objectRole/group/select";
  }

  @Override
  public String getDefaultTitle()
  {
    return "objectRole.group.insert";
  }

  @Override
  public String[] getDefaultNavigation()
  {
    return new String[] { "${objectRoleBusinessObject.objectType}.my:/private/${objectRoleBusinessObject.objectType}/my.go", "${objectRoleBusinessObject.name}:/private/${objectRoleBusinessObject.objectType}/manage.go?id=${objectRoleBusinessObject.id}", "objectRole.manage:/private/objectRole/list.go?objectId=${objectRoleBusinessObject.id}", "objectRole.group.insert" };
  }
}
