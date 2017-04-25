/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.mvc.page;

import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.service.*;
import com.appilis.core.mvc.controller.*;
import com.appilis.core.system.*;
import com.appilis.core.util.*;

import java.util.*;

/**
 * PageRssController
 */
@ControllerMeta
    (
        path = "^/public/export/rss/(.*)",
        viewBase = "page/rss"
    )
public class PageRssController extends PublicController
{
  // security check : we only have rss from public Wikis

  private static final WikiService _wikiService = Factory.get(WikiService.class);
  private static final PageService _pageService = Factory.get(PageService.class);
  private static final PageArchiveService _pageArchiveService = Factory.get(PageArchiveService.class);

  @Override
  public String getView() throws Exception
  {
    String model;
    long id;

    try
    {
      String url = getRequestUrl();

      // the url is like /public/export/rss/wiki/updates/123
      String[] parts = url.split("/");

      model = parts[4];
      String type = parts[5];
      String idString = parts[6];
      id = NumberUtil.parseLong(idString, 0);
    }
    catch (Exception e)
    {
      return page404();
    }

    Wiki wiki;
    Page page;
    List results;

    if ("wiki".equals(model))
    {
      wiki = _wikiService.get(id);

      results = _pageArchiveService.lastByWikiId(id, 20);
    }
    else
    {
      page = _pageService.get(id);

      if (page == null)
      {
        return page404();
      }

      setAttribute("page", page);

      wiki = page.getWiki();

      results = _pageArchiveService.lastByPageId(id, 20);
    }

    if (wiki == null)
    {
      return page404();
    }

    // security check : no rss for private Wikis
    if (!wiki.getIsPublic())
    {
      return page404();
    }

    setContentType("text/xml");

    // xml template
    setTemplate("xml");

    // no template override
    setAttribute(Controller.ATTRIBUTE_TEMPLATE_NO_OVERRIDE, "true");

    setAttribute("wiki", wiki);
    setAttribute("results", results);

    return model;
  }
}