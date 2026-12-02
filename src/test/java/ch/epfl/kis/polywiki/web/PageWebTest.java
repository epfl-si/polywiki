/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.web;

import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.service.*;
import ch.epfl.kis.polywiki.util.*;
import ch.epfl.kis.polywiki.util.*;
import org.junit.*;

/**
 * PageWebTest
 */
public class PageWebTest extends BaseWebTest
{
  @Test
  public void clean()
  {
    homepage();

    click("New page");

    Page page = DataGenerator.page();

    String dirty = "<invalidtag><b>This is the content</b></invalidtag>";
    String clean = Util.cleanHtml(dirty);

    page.setContent(dirty);

    insertPage(page);

    // cancel
    click("Clean");
    click("actionCancel");

    // clean
    click("Clean");
    click("actionConfirm");
    assertTextPresent(clean);

    // delete
    deletePage();
  }

  @Test
  public void delete()
  {
    homepage();

    Page page = DataGenerator.page();

    click("New page");

    insertPage(page);

    // cancel
    click("Delete");
    click("actionCancel");

    assertTextPresent(page.getContent());

    // confirm
    click("Delete");
    click("actionConfirm");

    assertTextPresent("page.delete.confirmation.singular");
  }

  @Test
  public void deleteHomepage()
  {
    homepage();

    click("Delete");

    assertTextPresent("page.delete.homepage.forbidden");
  }

  @Test
  public void htmlExport()
  {
    SecurityService.setValidUserContext();

    Wiki wiki = DataGenerator.insertPublicWiki();

    Page page = DataGenerator.insertPage(wiki);

    get("/public/export/html/page/" + page.getId());

    assertTextPresent(page.getContent());

    // cleanup
    DataGenerator.deleteWiki(wiki);
  }

  @Test
  public void htmlExportPrivate()
  {
    SecurityService.setValidUserContext();

    Wiki wiki = DataGenerator.insertPrivateWiki();

    Page page = DataGenerator.insertPage(wiki);

    get("/public/export/html/page/" + page.getId());

    assertTextPresent("global.404");

    // cleanup
    DataGenerator.deleteWiki(wiki);
  }

  @Test
  public void htmlExport404()
  {
    get("/public/export/html/page/" + NumberUtil.randomInt(10));

    assertTextPresent("global.404");
  }

  @Test
  public void insert() throws Exception
  {
    insertPageOnTestWiki();

    deletePage();
  }

  @Test
  public void rssWiki()
  {
    SecurityService.setValidUserContext();

    Wiki wiki = DataGenerator.insertPublicWiki();

    get("/public/export/rss/wiki/updates/" + wiki.getId());

    assertTextPresent("modifications of wiki");

    // cleanup
    DataGenerator.deleteWiki(wiki);
  }

  @Test
  public void rssWikiPrivate()
  {
    SecurityService.setValidUserContext();

    Wiki wiki = DataGenerator.insertPrivateWiki();

    get("/public/export/rss/wiki/updates/" + wiki.getId());

    assertTextPresent("global.404");

    // cleanup
    DataGenerator.deleteWiki(wiki);
  }

  @Test
  public void rssPage()
  {
    SecurityService.setValidUserContext();

    Wiki wiki = DataGenerator.insertPublicWiki();

    Page page = DataGenerator.insertPage(wiki);

    get("/public/export/rss/page/updates/" + page.getId());

    assertTextPresent("Page \"" + page.getTitle() + "\" modifications");

    // cleanup
    DataGenerator.deleteWiki(wiki);
  }

  @Test
  public void rssPagePrivate()
  {
    SecurityService.setValidUserContext();

    Wiki wiki = DataGenerator.insertPrivateWiki();

    Page page = DataGenerator.insertPage(wiki);

    get("/public/export/rss/page/updates/" + page.getId());

    assertTextPresent("global.404");

    // cleanup
    DataGenerator.deleteWiki(wiki);
  }

  @Test
  public void searchByUser()
  {
    Page page = insertPageOnTestWiki();

    get("/private/wiki/my.go");

    set("searchByUserQ", page.getTitle());

    click("searchByUserSubmitButton");

    click(page.getTitle());

    get("/private/wiki/my.go");

    // empty page
    set("searchByUserQ", StringUtil.randomString(16));
    click("searchByUserSubmitButton");

    assertTextPresent("No result");

    // search with '
    String q = "l'epfl";
    set("searchByUserQ", q);
    click("searchByUserSubmitButton");

    assertEquals(q, getValue("searchByUserQ"));
  }

  @Test
  public void search()
  {
    Page page = insertPageOnTestWiki();

    set("wikiSearchQ", page.getTitle());
    click("wikiSearchSubmitButton");

    assertTextPresent(page.getTitle());
  }

  @Test
  public void sitemap()
  {
    SecurityService.setValidUserContext();

    get("/" + WIKI_NAME + "/sitemap");

    login();

    click("Home");
  }

  @Test
  public void update()
  {
    Page page = insertPageOnTestWiki();

    click("linkPageUpdate");

    Page update = DataGenerator.page();

    assertFalse(page.getTitle().equals(update.getTitle()));
    assertFalse(page.getContent().equals(update.getContent()));

    updatePage(update);

    assertTextPresent(update.getTitle());
    assertTextPresent(update.getContent());

    // cleanup
    deletePage();
  }

  @Test
  public void view()
  {
    Page page = insertPageOnTestWiki();

    get("/" + WIKI_NAME + "/" + page.getName());

    assertTextPresent(page.getTitle());
    assertTextPresent(page.getContent());

    // cleanup
    deletePage();
  }
}