/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.mvc.page;

import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.service.*;
import ch.epfl.kis.polywiki.system.mvc.controller.*;
import ch.epfl.kis.polywiki.system.Factory;
import ch.epfl.kis.polywiki.system.*;
import ch.epfl.kis.polywiki.util.*;

import java.util.*;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * PageViewController
 */

@Controller
@RequestMapping("/public/page/view.go")
public class PageViewController extends PublicController
{
  // security check is in getView()

  private static final PageService _pageService = Factory.get(PageService.class);
  private static final WikiService _wikiService = Factory.get(WikiService.class);

  @Override
  public String getView() throws Exception
  {
    Wiki wiki = _wikiService.byName(getAlphanumericParameter("wikiName", ".-"));

    if (wiki == null)
    {
      setResponseStatus(404);

      return "404-wiki";
    }

    setAttribute("wiki", wiki);

    // pageName
    String pageName = getAlphanumericParameter("pageName", ".-/");

    setAttribute("pageName", pageName);

    if (Check.isEmpty(pageName))
    {
      pageName = Page.HOMEPAGE_NAME;
    }

    // it's the sitemap
    if (Page.SITEMAP_NAME.equals(pageName))
    {
      return handleSiteMap(wiki);
    }

    // it's the documents root folder, users should not
    // access it that way
    if (Page.DOCUMENTS_NAME.equals(pageName))
    {
      return page404();
    }

    Page page = _pageService.byNameAndWiki(pageName, wiki);

    // 404
    if (page == null)
    {
      setResponseStatus(404);

      return "404-page";
    }

    // security check
    String security = SecurityService.controllerCanReadWiki(this, wiki, page.getAbsoluteUrl());

    if (security != null)
    {
      return security;
    }

    setAttribute("page", page);
    setAttribute("viewedObject", page);

    return VIEW_INDEX;
  }

  /**
   * Handles the sitemap view.
   *
   * @param wiki the Wiki.
   * @return the sitemap view.
   * @throws Exception on error.
   */
  private String handleSiteMap(Wiki wiki) throws Exception
  {
    // security check
    String security = SecurityService.controllerCanReadWiki(this, wiki, wiki.getSitemapUrl());

    if (security != null)
    {
      return security;
    }

    setAttribute("wiki", wiki);

    List<Page> pages = _pageService.byWiki(wiki.getId());

    // we separate the homepage from the rest
    Page homepage = null;

    for (Page page : pages)
    {
      if (page.isHomepage())
      {
        homepage = page;
        pages.remove(page);
        break;
      }
    }

    setAttribute("homepage", homepage);
    setAttribute("pages", pages);

    return "sitemap";
  }

  @Override
  public String getDefaultViewBase()
  {
    return "page/view";
  }

  @Override
  public String getDefaultMenu()
  {
    return "wikiSidebar";
  }
}
