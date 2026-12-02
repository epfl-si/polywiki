/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.mvc.maskedWiki;

import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.service.*;
import ch.epfl.kis.polywiki.system.mvc.controller.*;
import ch.epfl.kis.polywiki.system.Factory;
import ch.epfl.kis.polywiki.system.*;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * MaskedWikiInsertController
 */

@Controller
@RequestMapping("/private/maskedWiki/insert.go")
public class MaskedWikiInsertController extends PrivateNoTokenController
{
  private static final WikiService _wikiService = Factory.get(WikiService.class);
  private static final MaskedWikiService _maskedWikiService = Factory.get(MaskedWikiService.class);

  @Override
  public String securityCheck(Object object) throws Exception
  {
    // no need for a special security check because
    // the Controller is tied to the user
    return null;
  }

  @Override
  public String afterSecurityCheck() throws Exception
  {
    User user = SecurityService.getUser();

    int[] ids = getIntsParameter(PARAMETER_ID);

    if (ids == null)
    {
      return redirect("/private/wiki/my.go");
    }

    for (int id : ids)
    {
      Wiki wiki = _wikiService.get(id);

      if (wiki == null)
      {
        continue;
      }

      _maskedWikiService.mask(wiki, user);
    }

    successMessageSession("wiki.mask.confirmation", ids.length);

    return redirect("/private/wiki/my.go");
  }
}
