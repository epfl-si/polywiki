/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.web;

import org.junit.*;

/**
 * MaskedWikiWebTest.
 */
public class MaskedWikiWebTest extends BaseWebTest
{
  @Test
  public void list()
  {
    get("/private/maskedWiki/list.go");

    login();
  }

  @Test
  public void insertAndDelete()
  {
    myWikis();

    click("selectAllCheckbox");

    click("submitMaskWiki");

    assertTextPresent("successfully");

    get("/private/maskedWiki/list.go");

    // empty click
    click("submitUnmaskWiki");

    click("selectAllCheckbox");

    click("submitUnmaskWiki");

    assertTextPresent("successfully");
  }
}