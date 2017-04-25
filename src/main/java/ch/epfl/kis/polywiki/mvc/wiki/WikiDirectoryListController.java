/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.mvc.wiki;

import ch.epfl.kis.polywiki.service.*;
import com.appilis.core.mvc.controller.*;
import com.appilis.core.system.*;

import java.util.*;

/**
 * WikiDirectoryListController
 */
@ControllerMeta
    (
        service = WikiService.class,
        sort = "label",
        path = "/public/wiki/directory/list.go",
        viewBase = "wiki/directory/list",
        title = "wiki.directory",
        navigation = "wiki.directory"
    )
public class WikiDirectoryListController extends ListController
{
  // no securityCheck(), it's a public Controller

  private static final WikiService _wikiService = Factory.get(WikiService.class);

  @Override
  protected List find(String sort, int offset, int limit) throws Exception
  {
    return _wikiService.publicWikis(sort, offset, limit);
  }

  @Override
  protected long count() throws Exception
  {
    return _wikiService.countPublicWikis();
  }
}