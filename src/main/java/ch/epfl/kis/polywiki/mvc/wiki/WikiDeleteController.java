/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.mvc.wiki;

import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.service.*;
import ch.epfl.kis.polywiki.system.mvc.controller.*;
import ch.epfl.kis.polywiki.system.Factory;
import ch.epfl.kis.polywiki.system.*;
import org.springframework.stereotype.Controller;
import ch.epfl.kis.polywiki.service.WikiService;

/**
 * WikiDeleteController
 */

@Controller
public class WikiDeleteController extends DeleteSingleController
{
  private static final WikiService _wikiService = Factory.get(WikiService.class);

  @Override
  public String securityCheck(Object object) throws Exception
  {
    return SecurityService.controllerCanAdminWiki(this, (Wiki) object);
  }

  @Override
  public String getCancelView() throws Exception
  {
    return redirect("/private/wiki/manage.go?id=" + getIntParameter(PARAMETER_ID, 0));
  }

  @Override
  public Class<?> getDefaultService()
  {
    return WikiService.class;
  }

  @Override
  public String getDefaultSuccess()
  {
    return "/private/wiki/my.go";
  }

  @Override
  public String[] getDefaultNavigation()
  {
    return new String[] { "wiki.my:/private/wiki/my.go", "${a6Object.label}:/private/wiki/manage.go?id=${a6Object.id}", "common.delete" };
  }
}
