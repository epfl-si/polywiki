/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.mvc.account;

import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.service.*;
import ch.epfl.kis.polywiki.system.mvc.controller.*;
import ch.epfl.kis.polywiki.system.Factory;
import ch.epfl.kis.polywiki.util.*;

import java.util.*;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * AccountGroupsController
 */

@Controller
@RequestMapping("/private/account/groups.go")
public class AccountGroupsController extends PrivateNoTokenController
{
  private static final UserService _userService = Factory.get(UserService.class);

  @Override
  public String securityCheck(Object object) throws Exception
  {
    // the User just need to be authenticated
    return null;
  }

  @Override
  public String afterSecurityCheck() throws Exception
  {
    User user;

    User loggedUser = SecurityService.getUser();

    boolean isRoot = SecurityService.isRoot(loggedUser);

    String query = getAlphanumericParameter("q", ".@");

    setAttribute("q", query);

    // if the user is root he/she can see the groups of other users
    if (isRoot)
    {
      setAttribute("isRoot", true);

      if (!Check.isEmpty(query))
      {
        user = _userService.get(query);

        if (user == null)
        {
          errorMessageRequest("error.user.principalName.invalid");

          return "index";
        }
      }
      else
      {
        setAttribute("q", loggedUser.getUsername());

        user = loggedUser;
      }
    }
    else
    {
      user = loggedUser;
    }

    Collection<Group> groups = user.getGroups();

    setAttribute("loggedUserId", user.getName());
    setAttribute(ATTRIBUTE_COUNT, groups.size());
    setAttribute(ATTRIBUTE_OBJECTS, groups);

    return "groups";
  }

  @Override
  public String getDefaultViewBase()
  {
    return "account";
  }

  @Override
  public String getDefaultTitle()
  {
    return "common.account.myGroups";
  }

  @Override
  public String[] getDefaultNavigation()
  {
    return new String[] { "wiki.my:/private/wiki/my.go", "common.account.myGroups" };
  }
}
