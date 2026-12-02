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
 * WikiDirectorySearchController
 */

@Controller
@RequestMapping("/public/wiki/directory/search.go")
public class WikiDirectorySearchController extends ListController
{
  // no securityCheck(), it's a public Controller

  private static final WikiService _wikiService = Factory.get(WikiService.class);

  @Override
  protected List find(Sort sort, int offset, int limit) throws Exception
  {
    String keyword = getAlphanumericParameter("q", " '.-");
    String startsWith = getAlphaParameter("s");

    // save it for the request
    setAttribute("q", keyword);
    setAttribute("s", startsWith);

    return _wikiService.byKeyword(keyword, sort, offset, limit);
  }

  @Override
  protected long count() throws Exception
  {
    String keyword = getStringAttribute("q");
    String startsWith = getStringAttribute("s");

    return _wikiService.countByKeyword(keyword);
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
    return "wiki/directory/search";
  }

  @Override
  public String getDefaultTitle()
  {
    return "wiki.directory";
  }

  @Override
  public String[] getDefaultNavigation()
  {
    return new String[] { "wiki.directory:/public/wiki/directory/list.go", "common.search" };
  }
}
