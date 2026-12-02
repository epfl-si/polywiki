/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.mvc.page;

import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.service.*;
import ch.epfl.kis.polywiki.util.Formatter;
import ch.epfl.kis.polywiki.validator.*;
import ch.epfl.kis.polywiki.system.mvc.controller.*;
import ch.epfl.kis.polywiki.system.Factory;
import ch.epfl.kis.polywiki.system.*;
import ch.epfl.kis.polywiki.validator.*;

import java.util.*;
import org.springframework.stereotype.Controller;
import ch.epfl.kis.polywiki.service.PageService;

/**
 * PageUpdateController
 */

@Controller
public class PageUpdateController extends UpdateController
{
  private static final PageService _pageService = Factory.get(PageService.class);
  private static final LockService _lockService = LockService.instance();

  @Override
  public String securityCheck(Object object) throws Exception
  {
    Wiki wiki = (Wiki) getAttribute("wiki");

    return SecurityService.controllerCanEditWiki(this, wiki);
  }

  @Override
  public String beforeExecute() throws Exception
  {
    User user = SecurityService.getUser();

    Page page = _pageService.get(getIdParameter());

    if (page == null)
    {
      return page404();
    }

    // cancel
    if (!isParamaterNull("cancel"))
    {
      _lockService.releaseLock(page);

      return redirect(page.getAbsoluteUrl());
    }

    setAttribute(ATTRIBUTE_OBJECT, page);
    setAttribute("page", page);

    Wiki wiki = page.getWiki();

    setAttribute("wiki", wiki);

    // security check
    if (!SecurityService.canEditWiki(wiki))
    {
      return page403();
    }

    // checks the token
    TOKEN_STATUS tokenStatus = tokenStatus();

    // user is just starting to edit, we check the lock
    if (tokenStatus.equals(TOKEN_STATUS.NULL))
    {
      Lock lock = _lockService.byPage(page);

      if (lock == null)
      {
        _lockService.addLock(page);
      }
      else
      {
        User locker = lock.getUser();

        if (!locker.equals(user))
        {
          setAttribute("time", Formatter.formatTime(lock.getDate(), getLocale(_request)));
          setAttribute("user", user);
          setAttribute("locker", locker);

          _lockService.addWatcher(lock, user.getEmail(), getLocale(_request));

          return "locked";
        }
      }
    }

    return null;
  }

  @Override
  protected String getInvalidTokenView() throws Exception
  {
    // we have a special view for this
    return "invalidToken";
  }

  @Override
  protected Object get(long id) throws Exception
  {
    return _pageService.get(id);
  }

  @Override
  protected Validator getValidator(Object object, Map<String, Object> values, Locale locale) throws Exception
  {
    Wiki wiki = (Wiki) getAttribute("wiki");

    return new PageValidator(object, wiki, values, PageValidator.MODE_UPDATE, locale);
  }

  @Override
  protected void update(Object object) throws Exception
  {
    Page page = (Page) object;

    _pageService.update(page);

    _lockService.releaseLock(page);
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
    return new String[] { "${wiki.label}:${wiki.absoluteUrl}", "common.update" };
  }

  @Override
  public boolean getDefaultUseMultipleTokens()
  {
    return true;
  }
}
