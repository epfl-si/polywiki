/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.mvc.pageArchive;

import ch.epfl.kis.polywiki.datastore.Sort;
import ch.epfl.kis.polywiki.service.*;
import ch.epfl.kis.polywiki.system.mvc.controller.*;
import ch.epfl.kis.polywiki.system.Factory;
import ch.epfl.kis.polywiki.system.*;

import java.util.*;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import ch.epfl.kis.polywiki.service.PageArchiveService;

/**
 * PageArchiveByWikiController
 */

@Controller
@RequestMapping("/private/pageArchive/byWiki.go")
public class PageArchiveByWikiController extends ListController
{
  private static final PageArchiveService _pageArchiveService = Factory.get(PageArchiveService.class);

  @Override
  public String securityCheck(Object object) throws Exception
  {
    return SecurityService.controllerCanReadWiki(this, getIdParameter());
  }

  @Override
  protected List find(Sort sort, int offset, int limit) throws Exception
  {
    return _pageArchiveService.byWiki(getIdParameter(), sort, offset, limit);
  }

  @Override
  protected long count() throws Exception
  {
    return _pageArchiveService.countByWiki(getIdParameter());
  }

  @Override
  public Class<?> getDefaultService()
  {
    return PageArchiveService.class;
  }

  @Override
  public String getDefaultViewBase()
  {
    return "pageArchive/byWiki";
  }

  @Override
  public String getDefaultMenu()
  {
    return "wikiSidebar";
  }
}
