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
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * PageHtmlExportController
 */

@Controller
@RequestMapping("^/public/export/html/page/(.*)")
public class PageHtmlExportController extends PublicController
{
  // security check : we only export Pages from public Wikis

  private static final PageService _pageService = Factory.get(PageService.class);

  @Override
  public String getView() throws Exception
  {
    String id;

    try
    {
      String url = getRequestUrl();

      // the url is like /public/export/html/page/123
      String[] parts = url.split("/");

      id = parts[5];
    }
    catch (Exception e)
    {
      return page404();
    }

    Page page = _pageService.get(NumberUtil.parseLong(id, 0));

    if (page == null)
    {
      return page404();
    }

    Wiki wiki = page.getWiki();

    if (wiki == null)
    {
      return page404();
    }

    // security check : no export for private Wikis
    if (!wiki.getIsPublic())
    {
      return page404();
    }

    // basic template
    setTemplate("basic");

    // no template override
    setAttribute(ATTRIBUTE_TEMPLATE_NO_OVERRIDE, "true");

    setAttribute("wiki", wiki);

    setAttribute("page", page);

    setAttributeUnescaped("content", page.getContent());

    return VIEW_INDEX;
  }

  @Override
  public String getDefaultViewBase()
  {
    return "page/export";
  }
}
