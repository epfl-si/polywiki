/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.mvc.wiki;

import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.service.*;
import com.appilis.core.mvc.controller.*;

/**
 * WikiManageController
 */
@ControllerMeta
    (
        path = "/private/wiki/manage.go",
        viewBase = "wiki/manage"
    )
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
}