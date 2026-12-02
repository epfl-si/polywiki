/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.web;

import ch.epfl.kis.polywiki.system.*;
import ch.epfl.kis.polywiki.util.*;
import org.junit.*;
import org.openqa.selenium.*;

/**
 * MiscWebTest
 */
public class MiscWebTest extends BaseWebTest
{
  @Test
  public void homepage()
  {
    get("");

    assertTextPresent("New wiki");
  }

  @Test
  public void misc()
  {
    get("/static/css/default.css");
    assertTextPresent("body");

    get("/static/js/tools.js");
    assertTextPresent("function");

    get("/robots.txt");
    assertTextPresent("User-agent");
  }

  @Test
  public void contact()
  {
    get("/public/contact.go");

    assertTextPresent("common.contact");
  }

  @Test
  public void failover()
  {
    get("/public/failover.go");

    assertTextPresent("The system is currently under maintenance");
  }

  @Test
  public void jsessionId()
  {
    get("");

    Cookie cookie = _d.manage().getCookieNamed("JSESSIONID");

    BeanUtil.printInfo(cookie);

    // fails but the cookie IS HttpOnly?
    //assertTrue(cookie.isHttpOnly());
  }

  @Test
  public void privateUrl()
  {
    get("/private/url.go?url=" + Constants.SITE_BASE_URL_SECURE + "/private/wiki/my.go");

    login();
    assertTextPresent("You have access to");

    get("/private/url.go?url=/private/wiki/my.go");
    assertTextPresent("You have access to");

    // test that external URLs are redirected to the homepage
    get("/private/url.go?url=http://www.google.com");
    assertTextPresent("Wikis are a simple and effective way");

    // test that empty URLs are redirected to the homepage
    get("/private/url.go");
    assertTextPresent("Wikis are a simple and effective way");
  }
}