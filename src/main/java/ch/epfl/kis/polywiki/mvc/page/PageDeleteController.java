/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.mvc.page;

import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.service.*;
import ch.epfl.kis.polywiki.system.mvc.controller.*;
import ch.epfl.kis.polywiki.system.Factory;
import ch.epfl.kis.polywiki.system.*;
import org.springframework.stereotype.Controller;
import ch.epfl.kis.polywiki.service.PageService;

/**
 * PageDeleteController
 */

@Controller
public class PageDeleteController extends DeleteSingleController
{
  private static final PageService _pageService = Factory.get(PageService.class);

  @Override
  public String securityCheck(Object object) throws Exception
  {
    Page page = (Page) object;

    Wiki wiki = page.getWiki();

    setAttribute("page", page);
    setAttribute("wiki", wiki);

    if (!SecurityService.canEditWiki(wiki))
    {
      return page403();
    }

    // users cannot delete the homepage
    if (page.isHomepage())
    {
      return "homepage";
    }

    return null;
  }

  @Override
  public String getCancelView() throws Exception
  {
    Page page = _pageService.get(getIdParameter());

    if (page == null)
    {
      return page404();
    }

    return redirect(page.getAbsoluteUrl());
  }

  @Override
  public String getSuccessView()
  {
    return VIEW_SUCCESS;
  }

  @Override
  protected Object get(long id) throws Exception
  {
    return _pageService.get(id);
  }

  @Override
  protected void delete(Object object) throws Exception
  {
    _pageService.delete((Page) object);
  }

  @Override
  public Class<?> getDefaultService()
  {
    return PageService.class;
  }

  @Override
  public String[] getDefaultNavigation()
  {
    return new String[] { "${wiki.label}:${wiki.absoluteUrl}", "${page.title}:${page.absoluteUrl}", "common.delete" };
  }
}
