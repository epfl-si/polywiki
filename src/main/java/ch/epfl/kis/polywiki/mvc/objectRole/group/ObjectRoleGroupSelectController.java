/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.mvc.objectRole.group;

import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.service.*;
import ch.epfl.kis.polywiki.system.mvc.controller.*;

import java.util.*;

/**
 * ObjectRoleGroupSelectController
 */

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