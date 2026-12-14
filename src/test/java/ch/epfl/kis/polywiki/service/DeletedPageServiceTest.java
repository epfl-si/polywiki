/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.service;

import ch.epfl.kis.polywiki.datastore.Sort;
import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.util.*;
import ch.epfl.kis.polywiki.system.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.*;

/**
 * DeletedPageServiceTestCase
 */
public class DeletedPageServiceTest extends BaseWikiTest
{
  PageService _pageService;
  WikiService _wikiService;
  PageArchiveService _pageArchiveService;
  DeletedPageService _deletedPageService;

  @BeforeEach
  public void setUp() throws Exception
  {
    super.setUp();

    _pageService = Factory.get(PageService.class);
    _wikiService = Factory.get(WikiService.class);
    _pageArchiveService = Factory.get(PageArchiveService.class);
    _deletedPageService = Factory.get(DeletedPageService.class);
  }

  @Test
  public void byWiki() throws Exception
  {
    setValidUserContext();

    Wiki wiki = DataGenerator.insertWiki();

    int count = _random.nextInt(20) + 5;

    for (int i = 0; i < count; i++)
    {
      Page page = DataGenerator.page(wiki);

      _pageService.insert(page);

      _pageService.delete(page);
    }

    List<DeletedPage> _deletedPages = _deletedPageService.byWiki(wiki.getId(), Sort.desc("id"), 0, 1000);

    assertEquals(count, _deletedPages.size());

    for (DeletedPage deletedPage : _deletedPages)
    {
      assertEquals(wiki.getId(), deletedPage.getWikiId());
    }

    _wikiService.delete(wiki);
  }

  /**
   * testGet
   *
   * @throws Exception on error.
   */
  @Test
  public void get() throws Exception
  {
    setValidUserContext();

    Wiki wiki = DataGenerator.insertWiki();

    Page page = DataGenerator.page(wiki);

    _pageService.insert(page);

    _pageService.delete(page);

    DeletedPage deletedPage = _deletedPageService.byPageId(page.getId());

    assertTrue(deletedPage.equals(_deletedPageService.get(deletedPage.getId())));

    _wikiService.delete(wiki);
  }

  @Test
  public void countByWiki() throws Exception
  {
    setValidUserContext();

    Wiki wiki = DataGenerator.insertWiki();

    int count = _random.nextInt(20) + 5;

    for (int i = 0; i < count; i++)
    {
      Page page = DataGenerator.page(wiki);

      _pageService.insert(page);

      _pageService.delete(page);
    }

    long found = _deletedPageService.countByWiki(wiki.getId());

    assertEquals(count, found);
  }
}