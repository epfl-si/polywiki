/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.web;

import org.junit.*;

/**
 * AccountWebTest
 */
public class AccountWebTest extends BaseWebTest
{
  @Test
  public void logout()
  {
    myWikis();

    get("/noindex/logout.go");

    assertTextPresent("public.account.logout.confirmation");
  }

  @Test
  public void groups()
  {
    get("/private/account/groups.go");

    login();

    assertTextPresent("You belong to");

    assertTextPresent("Your id is 133134.");
  }
}
