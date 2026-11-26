/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.mvc.deletedPage;

import ch.epfl.kis.polywiki.service.*;
import ch.epfl.kis.polywiki.system.mvc.controller.*;
import ch.epfl.kis.polywiki.system.Factory;
import com.appilis.core.system.*;

import java.util.*;

/**
 * DeletedPageListController
 */

public class DeletedPageListController extends ListController
{
  private static final DeletedPageService _deletedPageService = Factory.get(DeletedPageService.class);

  @Override
  public String securityCheck(Object object) throws Exception
  {
    return SecurityService.controllerCanEditWiki(this, getLongParameter("wikiId"));
  }

  @Override
  protected List find(String sort, int offset, int limit) throws Exception
  {
    return _deletedPageService.byWiki(getIntParameter("wikiId"), sort, offset, limit);
  }

  @Override
  protected long count() throws Exception
  {
    return _deletedPageService.countByWiki(getIntParameter("wikiId"));
  }
}