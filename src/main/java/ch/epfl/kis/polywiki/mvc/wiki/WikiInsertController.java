/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.mvc.wiki;

import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.service.*;
import com.appilis.core.mvc.controller.*;
import com.appilis.core.system.*;

/**
 * WikiInsertController
 */
@ControllerMeta
    (
        service = WikiService.class,
        success = "/private/wiki/manage.go?id=${a6Object.id}"
    )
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
}