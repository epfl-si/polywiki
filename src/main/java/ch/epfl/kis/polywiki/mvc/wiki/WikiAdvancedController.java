/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.mvc.wiki;

import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.service.*;
import ch.epfl.kis.polywiki.validator.*;
import ch.epfl.kis.polywiki.system.mvc.controller.*;
import ch.epfl.kis.polywiki.system.Factory;
import ch.epfl.kis.polywiki.system.*;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import ch.epfl.kis.polywiki.service.WikiService;
import ch.epfl.kis.polywiki.validator.WikiAdvancedValidator;

/**
 * WikiAdvancedController
 */

@Controller
@RequestMapping("/private/wiki/advanced.go")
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

  @Override
  public Class<?> getDefaultService()
  {
    return WikiService.class;
  }

  @Override
  public String getDefaultViewBase()
  {
    return "wiki/advanced";
  }

  @Override
  public String getDefaultTitle()
  {
    return "wiki.advancedOptions";
  }

  @Override
  public String getDefaultSuccess()
  {
    return "/private/wiki/manage.go?id=${a6Object.id}";
  }

  @Override
  public Class<?> getDefaultValidator()
  {
    return WikiAdvancedValidator.class;
  }

  @Override
  public String[] getDefaultNavigation()
  {
    return new String[] { "wiki.my:/private/wiki/my.go", "${wiki.label}:/private/wiki/manage.go?id=${wiki.id}", "wiki.advancedOptions" };
  }
}
