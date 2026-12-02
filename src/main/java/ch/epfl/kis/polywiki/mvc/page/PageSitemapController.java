/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.mvc.page;

import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.service.*;
import ch.epfl.kis.polywiki.system.mvc.controller.*;
import ch.epfl.kis.polywiki.system.Factory;
import ch.epfl.kis.polywiki.system.*;

import java.util.*;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * PageSitemapController
 */

@Controller
@RequestMapping("/private/page/sitemap.go")
public class PageSitemapController extends PrivateNoTokenController
{
  private static final PageService _pageService = Factory.get(PageService.class);

  @Override
  public String securityCheck(Object object) throws Exception
  {
    return SecurityService.controllerCanReadWiki(this, getLongParameter("wikiId"));
  }

  @Override
  public String afterSecurityCheck() throws Exception
  {
    Wiki wiki = (Wiki) getAttribute("wiki");

    Collection<Page> pages = _pageService.byWiki(wiki.getId());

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

    if ("editor".equals(getAlphanumericParameter("mode")))
    {
      setTemplate("basic");

      // no template override
      setAttribute(ATTRIBUTE_TEMPLATE_NO_OVERRIDE, "true");

      return "editor";
    }

    return VIEW_INDEX;
  }

  @Override
  public String getDefaultViewBase()
  {
    return "page/sitemap";
  }
}
