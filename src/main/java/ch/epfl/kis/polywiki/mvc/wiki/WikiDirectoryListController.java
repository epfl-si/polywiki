/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.mvc.wiki;

import ch.epfl.kis.polywiki.datastore.Sort;
import ch.epfl.kis.polywiki.service.*;
import ch.epfl.kis.polywiki.system.mvc.controller.*;
import ch.epfl.kis.polywiki.system.Factory;
import ch.epfl.kis.polywiki.system.*;

import java.util.*;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import ch.epfl.kis.polywiki.service.WikiService;

/**
 * WikiDirectoryListController
 */

@Controller
@RequestMapping("/public/wiki/directory/list.go")
public class WikiDirectoryListController extends ListController
{
  // no securityCheck(), it's a public Controller

  private static final WikiService _wikiService = Factory.get(WikiService.class);

  @Override
  protected List find(Sort sort, int offset, int limit) throws Exception
  {
    return _wikiService.publicWikis(sort, offset, limit);
  }

  @Override
  protected long count() throws Exception
  {
    return _wikiService.countPublicWikis();
  }

  @Override
  protected Sort getSortDefault()
  {
    return Sort.asc("label");
  }

  @Override
  public Class<?> getDefaultService()
  {
    return WikiService.class;
  }

  @Override
  public String getDefaultViewBase()
  {
    return "wiki/directory/list";
  }

  @Override
  public String getDefaultTitle()
  {
    return "wiki.directory";
  }

  @Override
  public String[] getDefaultNavigation()
  {
    return new String[] { "wiki.directory" };
  }
}
