/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.mvc.page;

import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.service.*;
import ch.epfl.kis.polywiki.system.mvc.controller.*;
import ch.epfl.kis.polywiki.system.Factory;
import com.appilis.core.system.*;

/**
 * PagePrintController
 */

public class PagePrintController extends PublicController
{
  // security check is in getView()

  private static final PageService _pageService = Factory.get(PageService.class);

  @Override
  public String getView() throws Exception
  {
    Page page = _pageService.get(getIdParameter());

    if (page == null)
    {
      return page404();
    }

    Wiki wiki = page.getWiki();

    setAttribute("wiki", wiki);

    // security check
    String security = SecurityService.controllerCanReadWiki(this, wiki, UrlService.getPagePrintUrl(page, UrlService.RELATIVE_CONTEXT_PATH));

    if (security != null)
    {
      return security;
    }

    // basic template
    setTemplate("basic");

    // no template override
    setAttribute(Controller.ATTRIBUTE_TEMPLATE_NO_OVERRIDE, "true");

    setAttribute("page", page);

    return VIEW_INDEX;
  }
}