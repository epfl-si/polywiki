/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.mvc.deletedPage;

import ch.epfl.kis.polywiki.datastore.Sort;
import ch.epfl.kis.polywiki.service.*;
import ch.epfl.kis.polywiki.system.mvc.controller.*;
import ch.epfl.kis.polywiki.system.Factory;
import ch.epfl.kis.polywiki.system.*;

import java.util.*;
import org.springframework.stereotype.Controller;

/**
 * DeletedPageListController
 */

@Controller
public class DeletedPageListController extends ListController
{
  private static final DeletedPageService _deletedPageService = Factory.get(DeletedPageService.class);

  @Override
  public String securityCheck(Object object) throws Exception
  {
    return SecurityService.controllerCanEditWiki(this, getLongParameter("wikiId"));
  }

  @Override
  protected List find(Sort sort, int offset, int limit) throws Exception
  {
    return _deletedPageService.byWiki(getIntParameter("wikiId"), sort, offset, limit);
  }

  @Override
  protected long count() throws Exception
  {
    return _deletedPageService.countByWiki(getIntParameter("wikiId"));
  }

  @Override
  public String getDefaultObjectType()
  {
    return "deletedPage";
  }

  @Override
  public String[] getDefaultNavigation()
  {
    return new String[] { "wiki.my:/private/wiki/my.go", "${wiki.label}:/private/wiki/manage.go?id=${wiki.id}", "deletedPage.list" };
  }
}
