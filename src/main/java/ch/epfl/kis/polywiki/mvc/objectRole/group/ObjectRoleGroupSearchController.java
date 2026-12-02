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
 * ObjectGroupSearchController
 */

@Controller
@RequestMapping("/private/objectRole/group/search.go")
public class ObjectRoleGroupSearchController extends ListController
{
  private static final LdapGroupService _ldapGroupService = LdapGroupService.instance();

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

    // user groups
    setAttribute(ATTRIBUTE_OBJECTS, results);

    // searched groups
    String q = getAlphanumericParameter("q", " '-.");

    setAttribute("q", q);

    Collection<Group> searches = _ldapGroupService.byQueryString(q);

    setAttribute("searches", searches);
    setAttribute("countSearches", searches.size());

    return results;
  }

  @Override
  public long count() throws Exception
  {
    Collection<Group> searches = (Collection<Group>) getAttribute("searches");

    return searches.size();
  }

  @Override
  public String getDefaultViewBase()
  {
    return "objectRole/group/search";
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
