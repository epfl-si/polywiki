/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.mvc.wiki;

import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.service.*;
import com.appilis.core.mvc.controller.*;
import com.appilis.core.system.*;

/**
 * WikiDeleteController
 */
@ControllerMeta
    (
        service = WikiService.class,
        success = "/private/wiki/my.go",
        navigation =
            {
                "wiki.my:/private/wiki/my.go",
                "${a6Object.label}:/private/wiki/manage.go?id=${a6Object.id}",
                "common.delete"
            }
    )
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
}