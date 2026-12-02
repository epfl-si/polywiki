/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.web;

import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.util.*;
import ch.epfl.kis.polywiki.util.*;
import org.junit.*;

/**
 * WikiWebTest
 */
public class WikiWebTest extends BaseWebTest
{
  @Test
  public void access()
  {
    get("/private/wiki/access.go");

    login();

    // find
    set("wikiName", WIKI_NAME);
    click("wikiAccessSubmitButton");

    assertTextPresent("This wiki is private");

    // illegal
    set("wikiName", "<bold@>");
    click("wikiAccessSubmitButton");

    assertTextPresent("The URL can only have lowercase");

    // 404
    set("wikiName", StringUtil.randomString(12).toLowerCase());
    click("wikiAccessSubmitButton");

    assertTextPresent("This wiki does not exist");
  }

  @Test
  public void accessGuest()
  {
    get("/private/wiki/access.go");

    loginAsGuest();

    assertTextPresent("As a guest you don't have access to this functionality");
  }

  @Test
  public void advanced()
  {
    Wiki wiki = DataGenerator.wiki();

    insertWiki(wiki);

    click("Advanced options");

    // no fields are mandatory
    click("wikiAdvancedFormSubmitButton");

    click("Advanced options");

    String email = StringUtil.randomEmail();
    String head = "<!-- This is the header " + StringUtil.randomString(8) + " -->";

    // insert
    set("wikiAdvancedFormContactEmail", email);
    set("wikiAdvancedFormHead", head);
    click("wikiAdvancedFormSubmitButton");

    assertTextPresent(email);
    assertTextPresent(head);

    // update
    click("Advanced options");

    String footer = "This is the footer " + StringUtil.randomString(8);
    head = "<!-- This is the updated header " + StringUtil.randomString(8) + " -->";
    email = StringUtil.randomEmail();

    set("wikiAdvancedFormContactEmail", email);
    set("wikiAdvancedFormHead", head);
    set("wikiAdvancedFormFooter", footer);
    click("wikiAdvancedFormSubmitButton");

    assertTextPresent(head);
    assertTextPresent(footer);

    click("Delete the wiki");

    click("actionConfirm");

    assertTextPresent("wiki.delete.singular.success");
  }

  @Test
  public void delete()
  {
    Wiki wiki = DataGenerator.wiki();

    insertWiki(wiki);

    click("Delete the wiki");

    // cancel
    click("actionCancel");

    click("Delete the wiki");

    // confirm
    click("actionConfirm");

    assertTextPresent("wiki.delete.singular.success");
  }

  @Test
  public void directoryList()
  {
    get("/public/wiki/directory/list.go");
  }

  @Test
  public void directorySearch()
  {
    get("/public/wiki/directory/list.go");

    // empty search
    click("directorySearchSubmit");

    assertTextPresent("No result");

    // no results
    set("directorySearch", StringUtil.randomString(16));
    click("directorySearchSubmit");
  }

  @Test
  public void insert()
  {
    Wiki wiki = DataGenerator.wiki();

    insertWiki(wiki);

    assertTextPresent("wiki.insert.success");

    click("View / edit the wiki");

    checkFiles();

    click("Administration");

    click("Delete the wiki");

    click("actionConfirm");

    assertTextPresent("wiki.delete.singular.success");
  }

  @Test
  public void insertAsGuest()
  {
    get("/private/wiki/insert.go");

    loginAsGuest();

    assertTextPresent("error.wiki.insert.403");
  }

  @Test
  public void manage()
  {
    get("/private/wiki/manage.go?id=" + WIKI_ID);

    login();

    assertTextPresent("View / edit the wiki");
    assertTextPresent("Advanced options");
  }

  @Test
  public void my()
  {
    myWikis();

    assertTextPresent("You have access to");
  }

  @Test
  public void update()
  {
    Wiki wiki = DataGenerator.wiki();

    insertWiki(wiki);

    click("Manage main properties");

    Wiki newValues = DataGenerator.wiki();

    updateWiki(newValues);

    click("Manage main properties");

    checkWiki(newValues);

    checkFiles();

    click("Administration");

    click("Delete the wiki");

    click("actionConfirm");

    assertTextPresent("wiki.delete.singular.success");
  }

  /**
   * Check that the files are working.
   */
  private void checkFiles()
  {
    click("Files");

    assertTextPresent("This folder is empty");

    String folder = StringUtil.randomString(16);

    set("textFolderName", folder);

    click("buttonNewFolder");

    assertTextPresent(folder);
  }
}