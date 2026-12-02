/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.service;

import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.util.*;
import ch.epfl.kis.polywiki.system.*;
import org.junit.*;

import java.util.*;

/**
 * SearchServiceTest.
 */
public class SearchServiceTest extends BaseWikiTest
{
  PageService _pageService;
  WikiService _wikiService;

  @Before
  public void setUp() throws Exception
  {
    super.setUp();

    _pageService = Factory.get(PageService.class);
    _wikiService = Factory.get(WikiService.class);
  }

  @Test
  public void fullTextQuery() throws Exception
  {
    SecurityService.setValidUserContext();

    Wiki wiki = DataGenerator.insertWiki();

    Page page = DataGenerator.insertPage(wiki);

    String q = page.getTitle();

    Map<String, String> params = new HashMap<>();

    params.put(SearchService.PARAMETER_WORDS, q);
    params.put(SearchService.PARAMETER_WIKI_ID, String.valueOf(wiki.getId()));

    // count query
    String countQuery = SearchService.fullTextQuery(params, true);

    long count = _pageService.countByQuery(countQuery, null);
    assertEquals(1, count);

    // select query
    String selectQuery = SearchService.fullTextQuery(params, false);

    List<Page> pages = _pageService.byQuery(selectQuery, null, null, 0, 100);

    assertTrue(pages.contains(page));

    // cleanup
    _wikiService.delete(wiki);
  }

  @Test
  public void fullTextQueryByWikis() throws Exception
  {
    User user = SecurityService.setValidUserContext();

    Wiki wiki = DataGenerator.insertWiki();

    Page page = DataGenerator.insertPage(wiki);

    List<Wiki> wikis = _wikiService.byUser(user, false);

    String q = page.getTitle();

    Map<String, String> params = new HashMap<>();

    params.put(SearchService.PARAMETER_WORDS, q);
    params.put(SearchService.PARAMETER_WIKI_ID, String.valueOf(wiki.getId()));

    // count query
    String countQuery = SearchService.fullTextQuery(params, wikis, true);

    long count = _pageService.countByQuery(countQuery, null);
    assertEquals(1, count);

    // select query
    String selectQuery = SearchService.fullTextQuery(params, wikis, false);

    List<Page> pages = _pageService.byQuery(selectQuery, null, null, 0, 100);

    assertTrue(pages.contains(page));

    // cleanup
    _wikiService.delete(wiki);
  }
}