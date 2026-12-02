/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.web;

import ch.epfl.kis.polywiki.util.*;
import org.junit.*;

/**
 * CommentController.
 */
public class CommentWebTest extends BaseWebTest
{
  @Test
  public void comments()
  {
    insertPageOnTestWiki();

    click("linkPageComments");

    assertTextPresent("The page has no comment");

    click("Add a comment");

    click("commentFormSubmitButton");

    // comment1
    String comment1 = StringUtil.randomString(16);

    set("commentFormContent", comment1);

    click("commentFormSubmitButton");

    assertTextPresent("The comment has been added successfully");

    assertTextPresent(comment1);

    // comment2
    click("Add a comment");

    String comment2 = StringUtil.randomString(16);

    set("commentFormContent", comment2);

    click("commentFormSubmitButton");

    assertTextPresent("The comment has been added successfully");

    assertTextPresent(comment2);

    // delete 1
    click("linkDeleteComment0");

    acceptAlert();

    assertTextPresent("The comment has been deleted successfully");

    // delete 2
    click("linkDeleteComment0");

    acceptAlert();

    assertTextPresent("The comment has been deleted successfully");

    assertTextPresent("The page has no comment");

    click("Go back to the page");
  }
}