/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.mvc.page;

import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.service.*;
import ch.epfl.kis.polywiki.util.*;
import com.appilis.core.mvc.controller.*;
import com.appilis.core.system.*;

/**
 * PageCleanController
 */
@ControllerMeta
    (
        path = "/private/page/clean.go",
        viewBase = "page/clean"
    )
public class PageCleanController extends PrivateNoTokenController
{
  private static final PageService _pageService = Factory.get(PageService.class);
  private static final LockService _lockService = LockService.instance();

  @Override
  public String securityCheck(Object object) throws Exception
  {
    return SecurityService.controllerCanEditPage(this, getIdParameter());
  }

  @Override
  public String afterSecurityCheck() throws Exception
  {
    Page page = (Page) getAttribute("page");

    User user = SecurityService.getUser();

    // cancel
    if (!isParamaterNull(PARAMETER_ACTION_CANCEL))
    {
      return redirect(page.getAbsoluteUrl());
    }

    String clean = Util.cleanHtml(page.getContent());

    // user has confirmed the cleaning
    if (!isParamaterNull(PARAMETER_ACTION_CONFIRM))
    {
      // check if the page is locked
      Lock lock = _lockService.byPage(page);

      // no lock, we update the page
      if (lock == null || lock.getUser().equals(user))
      {
        page.setContent(clean);

        _pageService.update(page);

        return redirect(page.getAbsoluteUrl());
      }

      // we have a lock
      _lockService.addWatcher(lock, user.getEmail(), getLocale());

      setAttribute("time", Formatter.formatTime(lock.getDate(), getLocale()));
      setAttribute("user", user);
      setAttribute("locker", lock.getUser());

      return "locked";
    }

    setAttributeUnescaped("clean", clean);

    return VIEW_INDEX;
  }
}