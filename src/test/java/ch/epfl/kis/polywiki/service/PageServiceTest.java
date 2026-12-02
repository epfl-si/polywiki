/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.service;

import ch.epfl.kis.polywiki.datastore.Sort;
import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.util.*;
import ch.epfl.kis.polywiki.system.*;
import ch.epfl.kis.polywiki.util.*;
import org.junit.*;

import java.util.*;

/**
 * PageServiceTestCase
 */
public class PageServiceTest extends BaseWikiTest
{
  PageService _pageService;
  WikiService _wikiService;
  PageArchiveService _pageArchiveService;
  DeletedPageService _deletedPageService;

  @Before
  public void setUp() throws Exception
  {
    super.setUp();

    _pageService = Factory.get(PageService.class);
    _wikiService = Factory.get(WikiService.class);
    _pageArchiveService = Factory.get(PageArchiveService.class);
    _deletedPageService = Factory.get(DeletedPageService.class);
  }

  @Test
  public void get() throws Exception
  {
    Page last = _pageService.last();

    Page found = _pageService.get(last.getId());

    assertEquals(last, found);
  }

  @Test
  public void insert() throws Exception
  {
    SecurityService.setValidUserContext();

    Wiki wiki = DataGenerator.insertWiki();

    Page page = DataGenerator.page(wiki);

    String title = page.getTitle();

    _pageService.insert(page);

    Page reload = _pageService.get(page.getId());

    assertEquals(page, reload);
    assertEquals(title, reload.getTitle());

    // cleanup
    _wikiService.delete(wiki);
  }

  @Test
  public void delete() throws Exception
  {
    SecurityService.setValidUserContext();

    Wiki wiki = DataGenerator.insertWiki();

    Page page = DataGenerator.insertPage(wiki);

    assertNotNull(_pageService.get(page.getId()));

    _pageService.delete(page);

    assertNull(_pageService.get(page.getId()));

    // archived page, test that we have the last version with a "delete" action
    List<PageArchive> archivedPages = _pageArchiveService.byPage(page.getId(), Sort.desc("id"), 0, 100);
    assertEquals(2, archivedPages.size());
    PageArchive archive = archivedPages.iterator().next();
    assertEquals("delete", archive.getAction());
    assertTrue(_pageService.areSimilar(archive, page));

    // the original page should be available and functional
    Page original = archive.getOriginalPage();
    assertEquals(original, page);
    assertEquals(original.getWiki(), wiki);
    assertTrue(_pageService.areSimilar(original, page));

    // deleted page, test that we have a DeletedPage with the good informations
    List<DeletedPage> deletedPages = _deletedPageService.byWiki(wiki.getId(), null, 0, 100);

    assertEquals(1, deletedPages.size());

    DeletedPage deletedPage = deletedPages.get(0);

    assertTrue(_pageService.areSimilar(deletedPage, page));
    assertEquals(deletedPage.getPageId(), page.getId());
    assertEquals(deletedPage.getUserId(), page.getUserId());
    assertEquals(deletedPage.getWikiId(), page.getWikiId());
    assertEquals(deletedPage.getUserLabel(), page.getUserLabel());

    // cleanup
    _wikiService.delete(wiki);
  }

  @Test
  public void countByQuery() throws Exception
  {
    SecurityService.setValidUserContext();

    Wiki wiki = DataGenerator.insertWiki();

    DataGenerator.insertPage(wiki);
    DataGenerator.insertPage(wiki);
    DataGenerator.insertPage(wiki);

    String query = "SELECT COUNT(*) FROM page WHERE wikiId = ?";

    long count = _pageService.countByQuery(query, new String[]{String.valueOf(wiki.getId())});

    // 3 Pages + the homepage
    assertEquals(4, count);
  }

  @Test
  public void pageRename() throws Exception
  {
    SecurityService.setValidUserContext();

    Wiki wiki = DataGenerator.insertWiki();
    Page page = DataGenerator.insertPage(wiki);

    String oldName = page.getName();
    String newName = page.getName() + StringUtil.randomString(5).toLowerCase();

    page.setName(newName);

    _pageService.update(page);

    assertNull(_pageService.byNameAndWiki(oldName, wiki));

    // reload
    page = _pageService.get(page.getId());

    assertEquals(newName, page.getName());
    assertEquals(page, _pageService.byNameAndWiki(newName, wiki));

    // cleanup
    _wikiService.delete(wiki);
  }

  @Test
  public void numComments() throws Exception
  {
    SecurityService.setValidUserContext();

    Wiki wiki = DataGenerator.insertWiki();

    Page page = DataGenerator.insertPage(wiki);

    assertEquals(0, page.getNumComment());

    checkIncrementNumComments(page, 1);
    checkIncrementNumComments(page, 2);
    checkIncrementNumComments(page, 3);

    checkDecrementNumComments(page, 2);
    checkDecrementNumComments(page, 1);
    checkDecrementNumComments(page, 0);

    // cleanup
    _wikiService.delete(wiki);
  }

  /**
   * Check the increase of num Comments.
   */
  private void checkIncrementNumComments(Page page, int expected)
  {
    _pageService.incrementNumComment(page);

    page = _pageService.get(page.getId());

    assertEquals(page.getNumComment(), expected);
  }

  /**
   * Check the increase of num Comments.
   */
  private void checkDecrementNumComments(Page page, int expected)
  {
    _pageService.decrementNumComment(page);

    page = _pageService.get(page.getId());

    assertEquals(page.getNumComment(), expected);
  }

  @Test
  public void canBeRestored() throws Exception
  {
    SecurityService.setValidUserContext();

    Wiki wiki = DataGenerator.insertWiki();
    Page page = DataGenerator.insertPage(wiki);

    long id = page.getId();

    assertFalse(_pageService.canBeRestored(id));

    // delete the page
    _pageService.delete(page);

    assertTrue(_pageService.canBeRestored(id));

    // we reinsert the page with the same name, it should not be restorable
    _pageService.insert(page);

    assertNotSame(id, page.getId());

    assertFalse(_pageService.canBeRestored(id));

    // cleanup
    _wikiService.delete(wiki);
  }

  @Test
  public void restore() throws Exception
  {
    SecurityService.setValidUserContext();

    Wiki wiki = DataGenerator.insertWiki();
    Page page = DataGenerator.insertPage(wiki);

    long id = page.getId();

    assertNotNull(_pageService.get(id));
    assertNull(_deletedPageService.byPageId(id));

    // the archives, should have one instance of type insert
    Collection<PageArchive> archives = _pageArchiveService.byPage(id, Sort.desc("id"), 0, 100);
    assertEquals(1, archives.size());
    PageArchive archive = archives.iterator().next();
    assertEquals("insert", archive.getAction());
    assertTrue(_pageService.areSimilar(archive, page));

    // the original page should be available and functionnal
    Page original = archive.getOriginalPage();
    assertEquals(original, page);
    assertEquals(original.getWiki(), wiki);
    assertTrue(_pageService.areSimilar(original, page));

    debug("Inserted page #" + id);

    // *** delete the page
    _pageService.delete(page);

    assertNull(_pageService.get(id));
    assertNotNull(_deletedPageService.byPageId(id));

    // the archives, should now have 2 instances, last of type "delete"
    archives = _pageArchiveService.byPage(id, Sort.desc("id"), 0, 100);
    assertEquals(2, archives.size());
    archive = archives.iterator().next();
    assertEquals("delete", archive.getAction());
    assertTrue(_pageService.areSimilar(archive, page));

    // the original page should be available and functionnal
    archive.getOriginalPage();
    assertEquals(original, page);
    assertEquals(original.getWiki(), wiki);
    assertTrue(_pageService.areSimilar(original, page));

    debug("Deleted page #" + id);

    // *** restore the page
    Page restored = _pageService.restore(id);

    assertNotNull(_pageService.get(id));
    assertNull(_deletedPageService.byPageId(id));

    assertEquals(id, restored.getId());

    // the archives, should now have 3 instances, last of type "restore"
    archives = _pageArchiveService.byPage(id, Sort.desc("id"), 0, 100);
    assertEquals(3, archives.size());
    archive = archives.iterator().next();
    assertEquals("restore", archive.getAction());
    assertTrue(_pageService.areSimilar(archive, page));

    // the original page should be available and functionnal
    original = archive.getOriginalPage();
    assertEquals(original, page);
    assertEquals(original.getWiki(), wiki);
    assertTrue(_pageService.areSimilar(original, page));

    debug("Restored page #" + id);

    // insert a new page to check the next id
    Page nextPage = DataGenerator.page(wiki);

    _pageService.insert(nextPage);
    assertNotNull(_pageService.get(nextPage.getId()));

    // the id should have been incremented by 2
    assertEquals(page.getId() + 2, nextPage.getId());

    debug("Next page id is #" + nextPage.getId());

    // cleanup
    _wikiService.delete(wiki);
  }

  @Test
  public void insertHomepage() throws Exception
  {
    SecurityService.setValidUserContext();

    Wiki wiki = DataGenerator.insertWiki();

    Page homepage = _pageService.byNameAndWiki(Page.HOMEPAGE_NAME, wiki);

    assertEquals(homepage.getName(), Page.HOMEPAGE_NAME);
    assertEquals(homepage.getWikiId(), wiki.getId());

    // cleanup
    _wikiService.delete(wiki);
  }

  @Test
  public void areSimilar() throws Exception
  {
    Page page1 = new Page();
    Page page2 = new Page();

    String name = StringUtil.randomString(8);
    String title = StringUtil.randomString(16);
    String content = StringUtil.randomString(32);

    page1.setTitle(title);
    page1.setContent(content);
    page1.setName(name);

    page2.setTitle(title);
    page2.setContent(content);
    page2.setName(name);

    // should be same
    assertTrue(_pageService.areSimilar(page1, page2));

    // change a different attribute every time
    page1.setName(name + "1");

    assertFalse(_pageService.areSimilar(page1, page2));
    page1.setName(name);

    page1.setTitle(title + "1");

    assertFalse(_pageService.areSimilar(page1, page2));
    page1.setTitle(title);

    page1.setContent(content + "1");

    assertFalse(_pageService.areSimilar(page1, page2));
    page1.setContent(content);

    // check the case
    page1.setName(name.toUpperCase());

    assertFalse(_pageService.areSimilar(page1, page2));
    page1.setName(name);

    page1.setTitle(title.toUpperCase());

    assertFalse(_pageService.areSimilar(page1, page2));
    page1.setTitle(title);

    page1.setContent(content.toUpperCase());

    assertFalse(_pageService.areSimilar(page1, page2));
    page1.setContent(content);
  }

  @Test
  public void revert() throws Exception
  {
    setValidUserContext();

    Wiki wiki = DataGenerator.insertWiki();
    Page page = DataGenerator.insertPage(wiki);

    String originalContent = page.getContent();
    String newContent = StringUtil.randomString(32);

    assertFalse(originalContent.equals(newContent));

    // the revision we want to revert
    PageArchive revert = _pageArchiveService.getLastRevision(page);

    // the original page should be available and functionnal
    Page original = revert.getOriginalPage();
    assertEquals(original, page);
    assertEquals(original.getWiki(), wiki);
    assertTrue(_pageService.areSimilar(original, page));

    // we modify and update the page with a new content
    page.setContent(newContent);
    _pageService.update(page);

    // now we revert the revision and expect the content to be like the original
    _pageService.revert(revert.getId());

    Page reload = _pageService.get(page.getId());

    assertEquals(reload.getContent(), originalContent);

    // cleanup
    _wikiService.delete(wiki);
  }

  @Test
  public void byWiki() throws Exception
  {
    setValidUserContext();

    Wiki wiki = DataGenerator.insertPublicWiki();

    Page a = DataGenerator.page(wiki);
    Page b = DataGenerator.page(wiki);
    Page c = DataGenerator.page(wiki);

    a.setTitle("a");
    b.setTitle("b");
    c.setTitle("c");

    _pageService.insert(c);
    _pageService.insert(a);
    _pageService.insert(b);

    List<Page> pages = _pageService.byWiki(wiki.getId());

    assertEquals(a, pages.get(0));
    assertEquals(b, pages.get(1));
    assertEquals(c, pages.get(2));

    // cleanup
    _wikiService.delete(wiki);
  }

  @Test
  public void byContent() throws Exception
  {
    setValidUserContext();

    String searchedContent = "l'eau \"benite\" du paire l'a chaise";

    Wiki wiki = DataGenerator.insertWiki();

    Page match = DataGenerator.page(wiki);
    match.setContent(StringUtil.randomString(32) + " " + searchedContent);

    _pageService.insert(match);

    Page nomatch = DataGenerator.insertPage(wiki);

    Collection<Page> found = _pageService.byContent(wiki.getId(), searchedContent);

    assertTrue(found.contains(match));
    assertFalse(found.contains(nomatch));

    // cleanup
    _wikiService.delete(wiki);
  }

  @Test
  public void replaceLinks() throws Exception
  {
    setValidUserContext();

    String oldLink = "/icon.gif";
    String newLink = "/icon.png";

    String oldFolder = "/folder";
    String newFolder = "/newFolder";

    String oldContent = "href link : <a href=\"/icon.gif\">href</a>" +
                        "src  link : <img src=\"/icon.gif\">src</a>" +
                        "folder    : <a href=\"/folder/image.png\">";

    String newContent = "href link : <a href=\"/icon.png\">href</a>" +
                        "src  link : <img src=\"/icon.png\">src</a>" +
                        "folder    : <a href=\"/newFolder/image.png\">";

    Wiki wiki = DataGenerator.insertWiki();

    Page page = DataGenerator.page(wiki);

    page.setContent(oldContent);

    _pageService.insert(page);

    _pageService.replaceLinks(wiki.getId(), false, oldLink, newLink);

    _pageService.replaceLinks(wiki.getId(), true, oldFolder, newFolder);

    page = _pageService.get(page.getId());

    assertEquals(newContent, page.getContent());

    // cleanup
    _wikiService.delete(wiki);
  }

  @Test
  public void lastPublic() throws Exception
  {
    setValidUserContext();

    Wiki wiki = DataGenerator.insertPublicWiki();

    Page home = _pageService.byNameAndWiki(Page.HOMEPAGE_NAME, wiki);

    List<Page> pages = _pageService.lastPublic();

    assertEquals(home, pages.get(0));

    long lastCreated = 0;

    for (Page page : pages)
    {
      assertTrue(page.getWiki().getIsPublic());

      long created = page.getCreated().getTime();

      if (lastCreated != 0)
      {
        assertTrue(created <= lastCreated);
      }

      lastCreated = created;
    }

    // cleanup
    _wikiService.delete(wiki);
  }

  @Test
  public void format() throws Exception
  {
    Page page = new Page();

    page.setName(" helomoto/whasup ");
    page.setTitle("  hello éàü <b>[]{} TOTO / <script></script>");
    page.setContent(" <b>bold</b> <i>italic</i> <a href=\"#\">ahref</a> UPPERCASE \n\n trimed  ");

    _pageService.format(page);

    assertEquals("helomoto/whasup", page.getName());
    assertEquals("hello éàü <b>[]{} TOTO /", page.getTitle());
    assertEquals("<b>bold</b> <i>italic</i> <a href=\"#\">ahref</a> UPPERCASE \n\n trimed", page.getContent());
  }
}