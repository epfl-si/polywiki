/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.mvc.pageArchive;

import ch.epfl.kis.polywiki.service.*;
import ch.epfl.kis.polywiki.system.mvc.controller.*;
import ch.epfl.kis.polywiki.system.Factory;
import com.appilis.core.system.*;

import java.util.*;

/**
 * PageArchiveByWikiController
 */

public class PageArchiveByWikiController extends ListController
{
  private static final PageArchiveService _pageArchiveService = Factory.get(PageArchiveService.class);

  @Override
  public String securityCheck(Object object) throws Exception
  {
    return SecurityService.controllerCanReadWiki(this, getIdParameter());
  }

  @Override
  protected List find(String sort, int offset, int limit) throws Exception
  {
    return _pageArchiveService.byWiki(getIdParameter(), sort, offset, limit);
  }

  @Override
  protected long count() throws Exception
  {
    return _pageArchiveService.countByWiki(getIdParameter());
  }
}