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
 * WikiInsertController
 */

@Controller
public class WikiInsertController extends InsertController
{
  private static final WikiService _wikiService = Factory.get(WikiService.class);

  @Override
  public String securityCheck(Object object) throws Exception
  {
    // security check
    if (!SecurityService.canInsertWiki())
    {
      return "403";
    }

    return null;
  }

  @Override
  public void beforeIndex() throws Exception
  {
    // default values
    if (!hasErrors())
    {
      addValue("isPublic", "true");
      addValue("templateId", Config.get("template.default.id"));
      addValue("themeId", Config.get("theme.default.id"));
    }
  }

  @Override
  protected void insert(Object object) throws Exception
  {
    _wikiService.insert((Wiki) object);
  }

  @Override
  public Class<?> getDefaultService()
  {
    return WikiService.class;
  }

  @Override
  public String getDefaultSuccess()
  {
    return "/private/wiki/manage.go?id=${a6Object.id}";
  }
}
