/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.mvc.wiki;

import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.service.*;
import ch.epfl.kis.polywiki.validator.*;
import com.appilis.core.mvc.controller.*;
import com.appilis.core.system.*;

/**
 * WikiAdvancedController
 */
@ControllerMeta
    (
        service = WikiService.class,
        path = "/private/wiki/advanced.go",
        viewBase = "wiki/advanced",
        validator = WikiAdvancedValidator.class,
        title = "wiki.advancedOptions",
        success = "/private/wiki/manage.go?id=${a6Object.id}",
        navigation =
            {
            "wiki.my:/private/wiki/my.go",
            "${wiki.label}:/private/wiki/manage.go?id=${wiki.id}",
            "wiki.advancedOptions"}

    )
public class WikiAdvancedController extends UpdateController
{
  private static final WikiService _wikiService = Factory.get(WikiService.class);

  @Override
  public String securityCheck(Object object) throws Exception
  {
    return SecurityService.controllerCanAdminWiki(this, (Wiki) object);
  }

  @Override
  protected Object get(long id) throws Exception
  {
    return _wikiService.get(id);
  }

  @Override
  protected void update(Object object) throws Exception
  {
    _wikiService.update((Wiki) object);
  }
}