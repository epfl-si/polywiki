/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.mvc.page;

import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.service.*;
import ch.epfl.kis.polywiki.system.*;
import com.appilis.core.mvc.controller.*;
import com.appilis.core.system.*;

import java.util.*;

/**
 * PageSearchByUserController
 */
@ControllerMeta
    (
        path = "/private/page/search/byUser.go",
        viewBase = "page/search/byUser",
        navigation =
            {
                "wiki.my:/private/wiki/my.go",
                "wiki.my.search"
            },
        title = "wiki.my.search"
    )
public class PageSearchByUserController extends ListController
{
  private static final PageService _pageService = Factory.get(PageService.class);
  private static final WikiService _wikiService = Factory.get(WikiService.class);

  @Override
  public String securityCheck(Object o) throws Exception
  {
    // we search only in the User's Wikis
    return null;
  }

  @Override
  protected List find(String sort, int offset, int limit) throws Exception
  {
    User user = SecurityService.getUser();

    List<Wiki> wikis = _wikiService.byUser(user, false);

    setAttribute("wikis", wikis);

    String q = getAlphanumericParameter("q", Constants.QUERY);

    setAttribute("q", q);

    return _pageService.byQuery(getQuery(false), null, sort, offset, limit);
  }

  @Override
  protected long count() throws Exception
  {
    return _pageService.countByQuery(getQuery(true), null);
  }

  /**
   * Returns the query according to the request.
   *
   * @param countQuery true for a count query.
   *
   * @return the query.
   */
  private String getQuery(boolean countQuery)
  {
    Map<String, String> params = new HashMap<String, String>();

    List<Wiki> wikis = (List<Wiki>) getAttribute("wikis");

    String q = getStringAttribute("q");

    params.put(SearchService.PARAMETER_WORDS, q);

    return SearchService.fullTextQuery(params, wikis, countQuery);
  }
}