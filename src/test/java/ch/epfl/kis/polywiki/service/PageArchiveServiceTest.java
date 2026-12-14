/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.service;

import ch.epfl.kis.polywiki.datastore.Sort;
import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.util.*;
import ch.epfl.kis.polywiki.system.*;
import ch.epfl.kis.polywiki.util.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.*;

/**
 * PageArchiveServiceTestCase
 */
public class PageArchiveServiceTest extends BaseWikiTest
{
  private PageArchiveService _pageArchiveService;
  private PageService _pageService;
  private WikiService _wikiService;

  @BeforeEach
  public void setUp() throws Exception
  {
    super.setUp();

    _pageArchiveService = Factory.get(PageArchiveService.class);
    _pageService = Factory.get(PageService.class);
    _wikiService = Factory.get(WikiService.class);
  }

  /**
   * testGetLastRevision
   *
   * @throws Exception on error.
   */
  @Test
  public void getLastRevision() throws Exception
  {
    setValidUserContext();

    Wiki wiki = DataGenerator.insertWiki();
    Page page = DataGenerator.insertPage(wiki);

    // the content should be the same
    assertEquals(page.getContent(), _pageArchiveService.getLastRevision(page).getContent());

    String content = StringUtil.randomString(32);

    // we make sure the content will be different
    assertFalse(page.getContent().equals(content));

    page.setContent(content);

    // we sleep one second for the modification date
    Thread.sleep(1000);

    _pageService.update(page);

    PageArchive archive = _pageArchiveService.getLastRevision(page);

    assertEquals(content, archive.getContent());

    _wikiService.delete(wiki);
  }

  @Test
  public void lastByWikiId() throws Exception
  {
    setValidUserContext();

    Wiki wiki = DataGenerator.insertWiki();

    Thread.sleep(1000);

    Page page = DataGenerator.insertPage(wiki);

    page.setContent("new content");

    _pageService.update(page);

    _pageService.delete(page);

    Collection<PageArchive> revisions = _pageArchiveService.lastByWikiId(wiki.getId(), 10);

    assertEquals(4, revisions.size());

    int index = 0;

    for (PageArchive archive : revisions)
    {
      // the delete
      if (index == 0)
      {
        assertEquals(PageArchive.ACTION.delete.toString(), archive.getAction());
        assertEquals(page.getId(), archive.getPageId());
        assertEquals(3, archive.getVersion());
      }

      // the udpate
      if (index == 1)
      {
        assertEquals(PageArchive.ACTION.update.toString(), archive.getAction());
        assertEquals(page.getId(), archive.getPageId());
        assertEquals("new content", archive.getContent());
        assertEquals(2, archive.getVersion());
      }

      // the insert
      if (index == 2)
      {
        assertEquals(PageArchive.ACTION.insert.toString(), archive.getAction());
        assertEquals(page.getId(), archive.getPageId());
        assertEquals(0, archive.getPreviousId());
        assertEquals(1, archive.getVersion());
      }

      index++;
    }

    _wikiService.delete(wiki);
  }

  @Test
  public void lastByPageId() throws Exception
  {
    setValidUserContext();

    Wiki wiki = DataGenerator.insertWiki();

    Thread.sleep(1000);

    Page page = DataGenerator.insertPage(wiki);

    page.setContent("new content 1");

    _pageService.update(page);

    page.setContent("new content 2");

    _pageService.update(page);

    _pageService.delete(page);

    Collection<PageArchive> revisions = _pageArchiveService.lastByPageId(page.getId(), 10);

    assertEquals(4, revisions.size());

    int index = 0;

    for (PageArchive archive : revisions)
    {
      // the delete
      if (index == 0)
      {
        assertEquals(PageArchive.ACTION.delete.toString(), archive.getAction());
        assertEquals(page.getId(), archive.getPageId());
      }

      // the second udpate
      if (index == 1)
      {
        assertEquals(PageArchive.ACTION.update.toString(), archive.getAction());
        assertEquals(page.getId(), archive.getPageId());
        assertEquals("new content 2", archive.getContent());
      }

      // the first udpate
      if (index == 2)
      {
        assertEquals(PageArchive.ACTION.update.toString(), archive.getAction());
        assertEquals(page.getId(), archive.getPageId());
        assertEquals("new content 1", archive.getContent());
      }

      // the insert
      if (index == 3)
      {
        assertEquals(PageArchive.ACTION.insert.toString(), archive.getAction());
        assertEquals(page.getId(), archive.getPageId());
        assertEquals(0, archive.getPreviousId());
      }

      index++;
    }

    _wikiService.delete(wiki);
  }

  @Test
  public void byWikis() throws Exception
  {
    User user = setValidUserContext();

    Collection<Wiki> wikis = _wikiService.byUser(user, false);

    Collection<PageArchive> pages = _pageArchiveService.byWikis(wikis, Sort.desc("created"), 0, 100);

    for (Page page : pages)
    {
      Wiki wiki = page.getWiki();
      assertTrue(wikis.contains(wiki));
    }
  }

  @Test
  public void countByWikis() throws Exception
  {
    User user = setValidUserContext();

    Collection<Wiki> wikis = _wikiService.byUser(user, false);

    List<PageArchive> pages = _pageArchiveService.byWikis(wikis, Sort.desc("created"), 0, 100);

    long count = _pageArchiveService.countByWikis(wikis);

    assertTrue(count >= pages.size());
  }
}