/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.mvc.pageArchive;

import ch.epfl.kis.polywiki.service.*;
import com.appilis.core.mvc.controller.*;
import com.appilis.core.system.*;

import java.util.*;

/**
 * PageArchiveByPageController
 */
@ControllerMeta
    (
        service = PageArchiveService.class,
        menu = "wikiSidebar"
    )
public class PageArchiveByPageController extends ListController
{
  private static final PageArchiveService _pageArchiveService = Factory.get(PageArchiveService.class);

  @Override
  public String securityCheck(Object object) throws Exception
  {
    return SecurityService.controllerCanReadPage(this, getIdParameter());
  }

  @Override
  protected List find(String sort, int offset, int limit) throws Exception
  {
    return _pageArchiveService.byPage(getIdParameter(), sort, offset, limit);
  }

  @Override
  protected long count() throws Exception
  {
    return _pageArchiveService.countByPage(getIdParameter());
  }
}