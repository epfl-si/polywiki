/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.mvc.wiki;

import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.service.*;
import ch.epfl.kis.polywiki.system.mvc.controller.*;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * WikiManageController
 */

@Controller
@RequestMapping("/private/wiki/manage.go")
public class WikiManageController extends PrivateNoTokenController
{
  @Override
  public String securityCheck(Object object) throws Exception
  {
    return SecurityService.controllerCanReadWiki(this, getLongParameter("id"));
  }

  @Override
  public String afterSecurityCheck() throws Exception
  {
    Wiki wiki = (Wiki) getAttribute("wiki");

    String role = SecurityService.getRole(wiki);

    setAttribute("role", role);

    return VIEW_INDEX;
  }

  @Override
  public String getDefaultViewBase()
  {
    return "wiki/manage";
  }
}
