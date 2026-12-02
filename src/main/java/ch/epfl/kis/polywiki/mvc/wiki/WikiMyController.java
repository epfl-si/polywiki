/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.mvc.wiki;

import ch.epfl.kis.polywiki.datastore.Sort;
import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.service.*;
import ch.epfl.kis.polywiki.system.mvc.controller.*;
import ch.epfl.kis.polywiki.system.Factory;
import ch.epfl.kis.polywiki.system.*;

import java.util.*;
import org.springframework.stereotype.Controller;
import ch.epfl.kis.polywiki.service.WikiService;

/**
 * WikiMyController
 */

@Controller
public class WikiMyController extends MyController
{
  private static final WikiService _wikiService = Factory.get(WikiService.class);
  private static final MaskedWikiService _maskedWikiService = Factory.get(MaskedWikiService.class);

  @Override
  public String securityCheck(Object object) throws Exception
  {
    // logged User related Controller
    return null;
  }

  @Override
  protected List find(Sort sort, int offset, int limit) throws Exception
  {
    User user = SecurityService.getUser();

    List<Wiki> wikis = _wikiService.byUser(user, true);
    List<Wiki> wikisPurged = new ArrayList<Wiki>();
    wikisPurged.addAll(wikis);

    Collection<MaskedWiki> maskeds = _maskedWikiService.byUser(user);

    for (MaskedWiki masked : maskeds)
    {
      for (Wiki wiki : wikis)
      {
        if (wiki.getId() == masked.getWikiId())
        {
          wikisPurged.remove(wiki);
        }
      }
    }

    String maskedMessage = null;

    Locale locale = getLocale();

    if (maskeds.size() > 1)
    {
      maskedMessage = Message.format("wiki.masked.plural", locale, getContextPath() + "/private/maskedWiki/list.go", maskeds.size());
    }
    else
    {
      if (maskeds.size() == 1)
      {
        maskedMessage = Message.format("wiki.masked.singular", locale, getContextPath() + "/private/maskedWiki/list.go");
      }
    }

    setAttributeUnescaped("maskedMessage", maskedMessage);

    setAttribute(ATTRIBUTE_COUNT, wikisPurged.size());

    return wikisPurged;
  }

  @Override
  protected long count() throws Exception
  {
    return getLongAttribute(ATTRIBUTE_COUNT);
  }

  @Override
  public Class<?> getDefaultService()
  {
    return WikiService.class;
  }
}
