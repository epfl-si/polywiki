/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.mvc.deletedPage;

import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.service.*;
import ch.epfl.kis.polywiki.system.mvc.controller.*;
import ch.epfl.kis.polywiki.system.Factory;
import com.appilis.core.system.*;

/**
 * DeletedPageViewAction
 */

public class DeletedPageViewController extends ViewController
{
  private static final DeletedPageService _deletedPageService = Factory.get(DeletedPageService.class);

  @Override
  public String securityCheck(Object object) throws Exception
  {
    DeletedPage page = (DeletedPage) object;

    Wiki wiki = page.getWiki();

    return SecurityService.controllerCanEditWiki(this, wiki);
  }

  @Override
  public String getCancelView()
  {
    return redirect("/private/wiki/my.go");
  }

  @Override
  public String get404View() throws Exception
  {
    return redirect("/private/wiki/my.go");
  }

  @Override
  protected Object get(long id) throws Exception
  {
    return _deletedPageService.get(id);
  }
}