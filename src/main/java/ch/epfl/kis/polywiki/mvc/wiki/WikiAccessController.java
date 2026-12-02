/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.mvc.wiki;

import ch.epfl.kis.polywiki.datastore.Sort;
import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.service.*;
import ch.epfl.kis.polywiki.system.*;
import ch.epfl.kis.polywiki.system.mvc.controller.*;
import ch.epfl.kis.polywiki.role.IObjectRoleService;
import ch.epfl.kis.polywiki.role.impl.datastore.DatastoreObjectRoleService;
import ch.epfl.kis.polywiki.system.Factory;
import com.appilis.core.system.*;
import ch.epfl.kis.polywiki.util.*;

import java.util.*;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * WikiAccessController
 */

@Controller
@RequestMapping("/private/wiki/access.go")
public class WikiAccessController extends PrivateNoTokenController
{
  private static final UserService _userService = Factory.get(UserService.class);
  private static final WikiService _wikiService = Factory.get(WikiService.class);
  private static final IObjectRoleService _objectRoleService = Factory.get(DatastoreObjectRoleService.class);

  @Override
  public String securityCheck(Object object) throws Exception
  {
    // nothing, it's tied to the logged User
    return null;
  }

  @Override
  public String afterSecurityCheck() throws Exception
  {
    User user;

    User loggedUser = SecurityService.getUser();

    boolean isRoot = SecurityService.isRoot(loggedUser);

    setAttribute("isRoot", isRoot);

    if (loggedUser.isGuest())
    {
      return "guest";
    }

    String username = getAlphanumericParameter("username", ".@");

    setAttribute("username", username);

    Locale locale = getLocale();

    String wikiName = getEscapedParameter("wikiName");

    if (Check.isEmpty(wikiName))
    {
      setAttribute("username", loggedUser.getUsername());

      return VIEW_INDEX;
    }

    setAttribute("wikiName", wikiName);

    // if the user is root he/she can see the Wiki access
    // of other users
    if (isRoot)
    {
      if (!Check.isEmpty(username))
      {
        user = _userService.get(username);

        if (user == null)
        {
          errorMessageRequest("error.user.principalName.invalid");

          return "index";
        }
      }
      else
      {
        setAttribute("username", loggedUser.getUsername());

        user = loggedUser;
      }
    }
    else
    {
      user = loggedUser;
    }

    // check the Wiki name
    if (!wikiName.matches(Constants.WIKI_NAME_REGEXP))
    {
      errorMessageRequest("error.wiki.name.invalid");

      return VIEW_INDEX;
    }

    Wiki wiki = _wikiService.byName(wikiName);

    if (wiki == null)
    {
      errorMessageRequest("error.wiki.name.404");

      return VIEW_INDEX;
    }

    setAttribute("wiki", wiki);

    // user role
    String role = SecurityService.getRole(wiki, user);

    // if we have a public wiki we set the role to reader, which is implicit
    if (wiki.getIsPublic() && role == null)
    {
      role = SecurityService.ROLE_READER;
    }

    setAttribute("userRole", role);

    // wiki roles
    List roles = _objectRoleService.byBusinessObject(wiki, Sort.asc("principalLabel"), 0, 100);

    // user role message
    String message = Message.format("wiki.access.yourLevel", locale, Message.format("user.role." + role + ".label.full", locale, wiki.getAbsoluteUrl()));
    setAttributeUnescaped("userRoleMessage", message);

    setAttribute("roles", roles);
    setAttribute("count", roles.size());

    return VIEW_INDEX;
  }

  @Override
  public String getDefaultViewBase()
  {
    return "wiki/access";
  }

  @Override
  public String getDefaultTitle()
  {
    return "wiki.access.list";
  }

  @Override
  public String[] getDefaultNavigation()
  {
    return new String[] { "wiki.my:/private/wiki/my.go", "wiki.access.list" };
  }
}
