/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.mvc.subscription;

import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.service.*;
import ch.epfl.kis.polywiki.system.mvc.controller.*;
import ch.epfl.kis.polywiki.system.Factory;
import ch.epfl.kis.polywiki.system.*;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import ch.epfl.kis.polywiki.service.SubscriptionService;

/**
 * SubscriptionSubmitController
 */

@Controller
@RequestMapping("/public/subscription/submit.go")
public class SubscriptionSubmitController extends InsertController
{
  private static final WikiService _wikiService = Factory.get(WikiService.class);
  private static final PageService _pageService = Factory.get(PageService.class);
  private static final SubscriptionService _subscriptionService = Factory.get(SubscriptionService.class);

  private Wiki _wiki = null;
  private Page _page = null;

  @Override
  public String securityCheck(Object object) throws Exception
  {
    return SecurityService.controllerCanReadWiki(this, _wiki, getRequestUrl());
  }

  @Override
  public String beforeExecute() throws Exception
  {
    Wiki wiki = _wikiService.get(addIntValue("wikiId"));

    Page page = _pageService.get(addIntValue("pageId"));

    // invalid Wiki or Page
    if (wiki == null || page == null)
    {
      return page404();
    }

    // invalid Wiki / Page combination
    if (page.getWikiId() != wiki.getId())
    {
      return page403();
    }

    _wiki = wiki;
    _page = page;

    setAttribute("wiki", wiki);
    setAttribute("page", page);

    return null;
  }

  @Override
  public void beforeIndex() throws Exception
  {
    // default values
    if (!hasErrors())
    {
      addValue("typeId", String.valueOf(Subscription.TYPE_ID_WIKI));
    }
  }

  @Override
  protected void insert(Object object) throws Exception
  {
    Subscription subscription = (Subscription) object;

    if (subscription.getTypeId() == Subscription.TYPE_ID_WIKI)
    {
      _subscriptionService.subscribeForWiki(_wiki, subscription, getLocale());
    }
    else
    {
      _subscriptionService.subscribeForPage(_page, subscription, getLocale());
    }
  }

  @Override
  public String getSuccessView() throws Exception
  {
    String message = Message.format("subscription.insert.success", getLocale(), getValidator().getValueAsString("email"));

    successMessageSession(message);

    return VIEW_SUCCESS;
  }

  @Override
  public Class<?> getDefaultService()
  {
    return SubscriptionService.class;
  }

  @Override
  public String getDefaultViewBase()
  {
    return "subscription/submit";
  }

  @Override
  public String getDefaultTitle()
  {
    return "subscription.insert";
  }

  @Override
  public String[] getDefaultNavigation()
  {
    return new String[] { "${wiki.label}:${wiki.absoluteUrl}", "${page.title}:${page.absoluteUrl}", "subscription.insert" };
  }
}
