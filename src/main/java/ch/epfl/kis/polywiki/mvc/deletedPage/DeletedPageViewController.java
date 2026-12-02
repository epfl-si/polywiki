/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.mvc.deletedPage;

import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.service.*;
import ch.epfl.kis.polywiki.system.mvc.controller.*;
import ch.epfl.kis.polywiki.system.Factory;
import ch.epfl.kis.polywiki.system.*;
import org.springframework.stereotype.Controller;

/**
 * DeletedPageViewAction
 */

@Controller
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

  @Override
  public String getDefaultTitle()
  {
    return "${a6Object.title}";
  }

  @Override
  public String getDefaultObjectType()
  {
    return "deletedPage";
  }

  @Override
  public String[] getDefaultNavigation()
  {
    return new String[] { "wiki.my:/private/wiki/my.go", "${wiki.label}:/private/wiki/manage.go?id=${wiki.id}", "deletedPage.plural:/private/deletedPage/list.go?wikiId=${wiki.id}", "${a6Object.title}" };
  }
}
