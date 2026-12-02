/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.web;

import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.system.*;
import ch.epfl.kis.polywiki.util.*;
import ch.epfl.kis.polywiki.system.*;
import ch.epfl.kis.polywiki.test.*;
import org.apache.commons.lang.*;
import org.junit.*;
import org.openqa.selenium.*;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.chrome.*;
import org.openqa.selenium.firefox.*;

import java.util.*;

/**
 * BaseWebTest
 */
public class BaseWebTest extends BaseTest
{
  public static String URL;

  public final static String WIKI_NAME = "test-selenium";

  public final static int WIKI_ID = 2;

  protected WebDriver _d;

  /**
   * If true closes the browser after the test
   */
  protected boolean _closeAfter = true;

  @Before
  public void before()
  {
    URL = Constants.SITE_BASE_URL_SECURE;

    _closeAfter = true;

    System.setProperty("webdriver.chrome.driver", "/usr/lib/chromium-browser/chromedriver");

    _d = new ChromeDriver();
    //_d = new FirefoxDriver();

    _d.get(URL + "/");
    _d.get(URL + "/noindex/locale.go?locale=en");

    // add a cookie to dismiss the privacy notification
    Cookie cookie = new Cookie("petitpois", "dismiss");

    _d.manage().addCookie(cookie);
  }

  @After
  public void after()
  {
    if (_closeAfter)
    {
      _d.close();
    }
  }

  /**
   * Sets the value of the given ckeditor instance.
   *
   * @param instance the ckeditor instanceName.
   * @param value the value.
   */
  public void ckeditor(String instance, String value)
  {
    value = StringEscapeUtils.escapeJavaScript(value);

    ((JavascriptExecutor) _d).executeScript("CKEDITOR.instances." + instance + ".setData('" + value + "')");
  }

  /**
   * Go to the objectRole page.
   */
  public void objectRolePage()
  {
    _d.get(URL + "/private/objectRole/list.go?objectId=" + WIKI_ID);

    login();
  }

  /**
   * Go to the Wiki manage page.
   */
  public void wikiManage()
  {
    get("/private/wiki/manage.go?id=" + WIKI_ID);

    login();
  }

  /**
   * Asserts that the given text is present in the page.
   *
   * @param text the text.
   */
  public void assertTextPresent(String text)
  {
    assertTrue("Text : " + text + " not found", textPresent(text));
  }

  /**
   * Returns true if the given text is present in the page.
   *
   * @param text the text.
   * @return true if the body contains the given text.
   */
  public boolean textPresent(String text)
  {
    text = Message.get(text, getLocale());

    String source = _d.getPageSource();

    return source.contains(text);
  }

  /**
   * Asserts that the given text is absent in the page.
   *
   * @param text the text.
   */
  public void assertTextAbsent(String text)
  {
    text = Message.get(text, getLocale());

    String source = _d.getPageSource();

    assertFalse("Text : " + text + " not found", source.contains(text));
  }

  /**
   * Accept the alert popup.
   */
  public void acceptAlert()
  {
    Alert alert = _d.switchTo().alert();

    alert.accept();
  }

  /**
   * Retuns the Locale used for the test case.
   *
   * @return the Locale used for the test case.
   */
  public Locale getLocale()
  {
    return Locale.ENGLISH;
  }

  /**
   * Login (now uses EntraID OIDC instead of Tequila).
   */
  public void login()
  {
    set("username", Config.get("test.user.valid.1.username"));

    set("password", Config.get("test.user.valid.1.password"));

    click("login");
  }

  /**
   * Sets the value of the element having the given id.
   *
   * @param element the element id, name or text.
   * @param value the value.
   */
  public void set(String element, String value)
  {
    WebElement webElement = getElement(element);

    webElement.clear();

    webElement.sendKeys(value);
  }

  /**
   * Returns the element having the given id, name or text.
   *
   * @param element the element id, name or text.
   */
  public WebElement getElement(String element)
  {
    WebElement result;

    try
    {
      result = _d.findElement(By.id(element));
    }
    catch (NoSuchElementException e)
    {
      try
      {
        result = _d.findElement(By.name(element));
      }
      catch (Exception e1)
      {
        result = _d.findElement(By.linkText(element));
      }
    }

    return result;
  }

  /**
   * Clicks the given element.
   *
   * @param element the element id, name or text.
   */
  public void click(String element)
  {
    getElement(element).click();
  }

  /**
   * Returns the value attribute of the given element.
   *
   * @param element the element id, name or text.
   */
  public String getValue(String element)
  {
    return getElement(element).getAttribute("value");
  }

  /**
   * Logout.
   */
  public void logout()
  {
    get("/noindex/logout.go");
  }

  /**
   * Login as a guest (now uses EntraID OIDC instead of Tequila).
   */
  public void loginAsGuest()
  {
    set("username", Config.get("test.guest.valid.1.username"));

    set("password", Config.get("test.guest.valid.1.password"));

    click("login");
  }

  /**
   * Go to the homepage of the test Wiki.
   */
  public void homepage()
  {
    get("/" + WIKI_NAME);

    login();
  }

  /**
   * Go to the my Wikis page.
   */
  public void myWikis()
  {
    get("/private/wiki/my.go");

    login();
  }

  /**
   * Gets the given url.
   *
   * @param url the url.
   */
  public void get(String url)
  {
    url = URL + url;

    System.out.println("Getting URL : " + url);

    _d.get(url);
  }

  /**
   * Inserts the given Wiki.
   *
   * @param wiki the Wiki.
   */
  public void insertWiki(Wiki wiki)
  {
    _d.findElement(By.linkText("New wiki")).click();

    login();

    // form
    _d.findElement(By.id("wikiFormLabel")).sendKeys(wiki.getLabel());
    _d.findElement(By.id("wikiFormName")).sendKeys("test-kis-" + wiki.getName());

    // Wikis are public by default
    if (!wiki.getIsPublic())
    {
      _d.findElement(By.id("wikiFormIsPublic")).click();
    }

    _d.findElement(By.id("wikiFormDescription")).sendKeys("Test été (été)");
    _d.findElement(By.id("wikiFormSubmitButton")).click();
  }

  /**
   * Updates the given Wiki.
   *
   * @param wiki the Wiki.
   */
  public void updateWiki(Wiki wiki)
  {
    // label
    set("wikiFormLabel", wiki.getLabel());

    // name
    set("wikiFormName", "test-kis-" + wiki.getName());

    // isPublic
    click("wikiFormIsPublic");

    // description
    set("wikiFormDescription", wiki.getDescription());

    // submit
    click("wikiFormSubmitButton");
  }

  /**
   * Checks the given Wiki.
   *
   * @param wiki the Wiki.
   */
  public void checkWiki(Wiki wiki)
  {
    // form
    assertEquals(wiki.getLabel(), _d.findElement(By.id("wikiFormLabel")).getAttribute("value"));

    assertEquals(wiki.getDescription(), _d.findElement(By.id("wikiFormDescription")).getAttribute("value"));

    _d.findElement(By.id("wikiFormSubmitButton")).click();
  }

  /**
   * Inserts a Page on the test Wiki.
   */
  public Page insertPageOnTestWiki()
  {
    homepage();

    Page page = DataGenerator.page();

    click("New page");

    insertPage(page);

    assertTextPresent(page.getTitle());

    return page;
  }

  /**
   * Inserts the given Page.
   *
   * @param page the Page.
   */
  public void insertPage(Page page)
  {
    try
    {
      click("linkNewPage");
    }
    catch (Exception e)
    {
    }

    // form
    _d.findElement(By.id("pageFormTitle")).sendKeys(page.getTitle());
    _d.findElement(By.id("pageFormName")).sendKeys(page.getName());

    ckeditor("pageFormContent", page.getContent());

    _d.findElement(By.id("pageFormSaveAndCloseSubmitButton")).click();
  }

  /**
   * Updates the given Page.
   *
   * @param page the Page.
   */
  public void updatePage(Page page)
  {
    // form
    set("pageFormName", page.getName());
    set("pageFormTitle", page.getTitle());

    ckeditor("pageFormContent", page.getContent());

    click("pageFormSaveAndCloseSubmitButton");
  }

  /**
   * Deletes the wiki.
   */
  public void deleteWiki()
  {
    try
    {
      click("linkAdministration");
    }
    catch (Exception e)
    {
      // we are already on the administration page
    }

    _d.findElement(By.linkText("Delete the wiki")).click();

    _d.findElement(By.name("actionConfirm")).click();

    assertTextPresent("wiki.delete.singular.success");
  }

  /**
   * Deletes the page. The Delete link must be visible.
   */
  public void deletePage()
  {
    click("linkPageDelete");

    click("actionConfirm");

    assertTextPresent("page.delete.confirmation.singular");
  }
}