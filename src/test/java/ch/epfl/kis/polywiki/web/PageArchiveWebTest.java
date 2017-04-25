/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.web;

import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.util.*;
import org.junit.*;

/**
 * PageArchiveTest
 */
public class PageArchiveWebTest extends BaseWebTest
{
  @Test
  public void byPage()
  {
    homepage();

    click("New page");

    Page page = DataGenerator.page();

    insertPage(page);

    click("Edit");

    page.setTitle(page.getTitle() + " updated");
    page.setContent(page.getContent() + " updated");

    updatePage(page);

    click("History");

    click("Date");
    click("Date");
    click("Author");
    click("Author");

    assertTextPresent("2 revisions");

    click("View the current page revision");

    // cleanup
    deletePage();
  }

  @Test
  public void byWiki()
  {
    wikiManage();

    click("View the last modifications");

    click("Date");
    click("Date");
  }

  @Test
  public void diff()
  {
    Page page = insertPageOnTestWiki();

    click("Edit");

    page.setName(page.getName() + "-updated");
    page.setTitle(page.getTitle() + " updated");
    page.setContent("This is the updated content");

    updatePage(page);

    click("History");

    click("checkboxPageArchive0");
    click("checkboxPageArchive1");

    click("compareSubmitButton");

    assertTextPresent("The page has been renamed");
    assertTextPresent("The title has been changed");

    click("View the current page revision");

    // cleanup
    deletePage();
  }

  @Test
  public void revert()
  {
    Page page = insertPageOnTestWiki();

    click("Edit");

    page.setName(page.getName() + "-updated");
    page.setTitle(page.getTitle() + " updated");
    page.setContent("This is the updated content");

    updatePage(page);

    click("History");

    click("Revert");

    // cancel
    click("actionCancel");

    click("Revert");

    // confirm
    click("actionConfirm");

    assertTextPresent("pageArchive.revert.success");

    // cleanup
    deletePage();
  }

  @Test
  public void view()
  {
    Page page = insertPageOnTestWiki();

    String originalContent = page.getContent();

    click("Edit");

    page.setTitle(page.getTitle() + " updated");
    page.setContent("This is the updated content");

    updatePage(page);

    click("History");

    click("viewPageArchive1");

    assertTextPresent(originalContent);

    // cleanup
    deletePage();
  }
}