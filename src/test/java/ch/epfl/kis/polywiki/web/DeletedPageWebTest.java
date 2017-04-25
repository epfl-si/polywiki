/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.web;

import ch.epfl.kis.polywiki.model.*;
import org.junit.*;

/**
 * DeletedPageWebTest.
 */
public class DeletedPageWebTest extends BaseWebTest
{
  @Test
  public void all()
  {
    // insert and then delete
    Page page = insertPageOnTestWiki();

    deletePage();

    click("Administration");

    // view deleted pages
    click("View deleted pages");

    // empty click
    click("deletedPageRestoreSubmitButton");

    // select all
    click("selectAllCheckbox");

    click("deletedPageRestoreSubmitButton");

    assertTextPresent("successfully");

    assertTextPresent("No deleted pages.");

    click("Go back to wiki management");

    // view the restored page
    get("/" + WIKI_NAME + "/" + page.getName());

    assertTextPresent(page.getContent());
  }
}