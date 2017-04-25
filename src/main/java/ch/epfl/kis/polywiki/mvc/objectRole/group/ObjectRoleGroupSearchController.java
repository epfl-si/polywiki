/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.mvc.objectRole.group;

import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.service.*;
import com.appilis.core.mvc.controller.*;

import java.util.*;

/**
 * ObjectGroupSearchController
 */
@ControllerMeta
    (
        path = "/private/objectRole/group/search.go",
        viewBase = "objectRole/group/search",
        navigation =
            {
                "${objectRoleBusinessObject.objectType}.my:/private/${objectRoleBusinessObject.objectType}/my.go",
                "${objectRoleBusinessObject.name}:/private/${objectRoleBusinessObject.objectType}/manage.go?id=${objectRoleBusinessObject.id}",
                "objectRole.manage:/private/objectRole/list.go?objectId=${objectRoleBusinessObject.id}",
                "objectRole.group.insert"
            },
        title = "objectRole.group.insert"
    )
public class ObjectRoleGroupSearchController extends ListController
{
  private static final LdapGroupService _ldapGroupService = LdapGroupService.instance();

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
}