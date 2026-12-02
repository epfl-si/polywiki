/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.mvc.page;

import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.service.*;
import ch.epfl.kis.polywiki.validator.*;
import ch.epfl.kis.polywiki.system.mvc.controller.*;
import ch.epfl.kis.polywiki.system.Factory;
import ch.epfl.kis.polywiki.system.*;
import ch.epfl.kis.polywiki.validator.*;

import java.util.*;
import org.springframework.stereotype.Controller;
import ch.epfl.kis.polywiki.service.PageService;

/**
 * PageInsertController
 */

@Controller
public class PageInsertController extends InsertController
{
  private static final PageService _pageService = Factory.get(PageService.class);

  @Override
  public String securityCheck(Object object) throws Exception
  {
    return SecurityService.controllerCanEditWiki(this, getLongParameter("wikiId"));
  }

  @Override
  protected String getInvalidTokenView() throws Exception
  {
    return "invalidToken";
  }

  @Override
  public void beforeIndex() throws Exception
  {
    addIntValue("wikiId", 0);
  }

  @Override
  protected Validator getValidator(Map<String, Object> values, Locale locale) throws Exception
  {
    Wiki wiki = (Wiki) getAttribute("wiki");

    return new PageValidator(new Page(), wiki, values, PageValidator.MODE_INSERT, locale);
  }

  @Override
  protected void insert(Object object) throws Exception
  {
    _pageService.insert((Page) object);
  }

  @Override
  public String getSuccessView() throws Exception
  {
    Page page = (Page) getAttribute(ATTRIBUTE_OBJECT);

    if (!isParamaterNull("saveAndClose"))
    {
      return redirect(page.getAbsoluteUrl());
    }

    successMessageSession("page.save.confirmation.singular");

    return redirect(UrlService.getPageUpdateUrl(page, UrlService.ABSOLUTE_CONTEXT_PATH));
  }

  @Override
  public Class<?> getDefaultService()
  {
    return PageService.class;
  }

  @Override
  public String getDefaultMenu()
  {
    return "wikiSidebar";
  }

  @Override
  public String[] getDefaultNavigation()
  {
    return new String[] { "${wiki.label}:${wiki.absoluteUrl}", "page.insert" };
  }

  @Override
  public boolean getDefaultUseMultipleTokens()
  {
    return true;
  }
}
