/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.mvc.wiki;

import ch.epfl.kis.polywiki.service.*;
import ch.epfl.kis.polywiki.system.mvc.controller.*;
import ch.epfl.kis.polywiki.system.Factory;
import com.appilis.core.system.*;

import java.util.*;

/**
 * WikiDirectorySearchController
 */

public class WikiDirectorySearchController extends ListController
{
  // no securityCheck(), it's a public Controller

  private static final WikiService _wikiService = Factory.get(WikiService.class);

  @Override
  protected List find(String sort, int offset, int limit) throws Exception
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
  protected String getSortDefault()
  {
    return "label";
  }
}