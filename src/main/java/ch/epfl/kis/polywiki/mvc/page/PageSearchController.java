/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.mvc.page;

import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.service.*;
import ch.epfl.kis.polywiki.system.*;
import com.appilis.core.mvc.controller.*;
import com.appilis.core.system.*;
import com.appilis.core.util.*;

import java.util.*;

/**
 * PageSearchController
 */
@ControllerMeta
    (
        path = "/public/search.go",
        viewBase = "page/search",
        menu = "wikiSidebar",
        navigation =
            {
                "${wiki.label}:${wiki.absoluteUrl}",
                "common.search"
            }
    )
public class PageSearchController extends ListController
{
  private static final PageService _pageService = Factory.get(PageService.class);

  @Override
  public String securityCheck(Object o) throws Exception
  {
    return SecurityService.controllerCanReadWiki(this, getLongParameter("wikiId"));
  }

  @Override
  protected List find(String sort, int offset, int limit) throws Exception
  {
    String q = getAlphanumericParameter("q", Constants.QUERY);

    if (Check.isEmpty(q))
    {
      return Collections.EMPTY_LIST;
    }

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
    Map<String, String> params = new HashMap<>();

    Wiki wiki = (Wiki) getAttribute("wiki");

    String q = getStringAttribute("q");

    params.put(SearchService.PARAMETER_WORDS, q);
    params.put(SearchService.PARAMETER_WIKI_ID, String.valueOf(wiki.getId()));

    return SearchService.fullTextQuery(params, countQuery);
  }
}