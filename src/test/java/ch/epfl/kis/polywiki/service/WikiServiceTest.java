/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.service;

import ch.epfl.kis.polywiki.datastore.Sort;
import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.model.file.*;
import ch.epfl.kis.polywiki.util.*;
import ch.epfl.kis.polywiki.system.*;
import ch.epfl.kis.polywiki.test.*;
import ch.epfl.kis.polywiki.util.*;
import org.junit.*;

import java.util.*;

/**
 * WikiServiceTestCase.
 */
public class WikiServiceTest extends BaseTest
{
  private IFileService _fileService;
  private WikiService _wikiService;
  private UserService _userService;

  @Before
  public void setUp() throws Exception
  {
    super.setUp();

    _wikiService = Factory.get(WikiService.class);
    _fileService = Factory.get("fileService.class");
    _userService = Factory.get(UserService.class);
  }

  @Test
  public void publicWikis() throws Exception
  {
    SecurityService.setValidUserContext();

    Wiki wiki = DataGenerator.insertWiki();

    wiki.setIsPublic(false);

    _wikiService.update(wiki);

    List<Wiki> publicWikis = _wikiService.publicWikis(Sort.desc("id"), 0, 100);

    for (Wiki publicWiki : publicWikis)
    {
      assertTrue(publicWiki.getIsPublic());

      assertFalse(wiki.equals(publicWiki));
    }

    // cleanup
    _wikiService.delete(wiki);
  }

  @Test
  public void countPublicWikis() throws Exception
  {
    SecurityService.setValidUserContext();

    long before = _wikiService.countPublicWikis();

    Wiki privateWiki = DataGenerator.insertWiki();

    privateWiki.setIsPublic(false);

    _wikiService.update(privateWiki);

    long after = _wikiService.countPublicWikis();

    assertEquals(before, after);

    Wiki publicWiki = DataGenerator.insertWiki();

    publicWiki.setIsPublic(true);

    _wikiService.update(publicWiki);

    long after2 = _wikiService.countPublicWikis();

    assertEquals(before + 1, after2);

    // cleanup
    _wikiService.delete(publicWiki);
    _wikiService.delete(privateWiki);
  }

  @Test
  public void byKeyword() throws Exception
  {
    SecurityService.setValidUserContext();

    Wiki wiki = DataGenerator.insertWiki();

    String keyword = StringUtil.randomAlphaString(16);

    wiki.setIsPublic(true);
    wiki.setDescription(keyword);

    _wikiService.update(wiki);

    List<Wiki> byKeyword = _wikiService.byKeyword(keyword, null, 0, 100);

    assertTrue(byKeyword.contains(wiki));

    wiki.setIsPublic(false);
    _wikiService.update(wiki);

    byKeyword = _wikiService.byKeyword(keyword, null, 0, 100);

    // now it's not public
    assertFalse(byKeyword.contains(wiki));

    // cleanup
    _wikiService.delete(wiki);
  }

  @Test
  public void countByKeyword() throws Exception
  {
    SecurityService.setValidUserContext();

    Wiki wiki = DataGenerator.insertWiki();

    String keyword = StringUtil.randomAlphaString(16);

    long before = _wikiService.countByKeyword(keyword);

    wiki.setIsPublic(true);
    wiki.setDescription(keyword);

    _wikiService.update(wiki);

    long after = _wikiService.countByKeyword(keyword);

    assertEquals(before + 1, after);

    // cleanup
    _wikiService.delete(wiki);
  }

  @Test
  public void byUser() throws Exception
  {
    User user = _userService.get(Config.get("test.user.valid.1.id"));

    SimpleTimer timer = new SimpleTimer();

    _wikiService.byUser(user, false);

    timer.stop();

    System.out.println("timer.elapsed() = " + timer.elapsedMillis());
  }

  @Test
  public void get() throws Exception
  {
    SecurityService.setValidUserContext();

    Wiki wiki = DataGenerator.insertWiki();

    Wiki found = _wikiService.get(String.valueOf(wiki.getId()));

    assertEquals(wiki, found);

    assertNull(_wikiService.get("invalid"));

    // cleanup
    _wikiService.delete(wiki);
  }

  @Test
  public void byName() throws Exception
  {
    SecurityService.setValidUserContext();

    Wiki wiki = DataGenerator.insertWiki();

    Wiki found = _wikiService.byName(wiki.getName());

    assertEquals(wiki, found);

    // cleanup
    _wikiService.delete(wiki);

    assertNull(_wikiService.byName(wiki.getName()));
  }

  @Test
  public void last() throws Exception
  {
    SecurityService.setValidUserContext();

    Wiki wiki = DataGenerator.insertWiki();

    Wiki found = _wikiService.last();

    assertEquals(wiki, found);

    // cleanup
    _wikiService.delete(wiki);
  }

  @Test
  public void format() throws Exception
  {
    // random wiki
    Wiki wiki = DataGenerator.wiki();

    _wikiService.format(wiki);

    // specific
    wiki.setName("  SHOULDBELOWERCASE  ");
    wiki.setLabel("  first <b>letter</b> should be uppercased éèà  ");
    wiki.setDescription("  <b>Hello éèà</b><script>hihi</script>more  ");
    wiki.setCssUrl("   http://some.url.com/with?some=parameter&and=more   ");
    wiki.setHead("   <b>head scripts are allowed</b><script>alert('')</script>  ");
    wiki.setFooter("   <b>footer scripts are allowed</b><script>alert('')</script>  ");

    _wikiService.format(wiki);

    assertEquals("shouldbelowercase", wiki.getName());
    assertEquals("First <b>letter</b> should be uppercased éèà", wiki.getLabel());
    assertEquals("<b>Hello éèà</b><script>hihi</script>more", wiki.getDescription());
    assertEquals("http://some.url.com/with?some=parameter&and=more", wiki.getCssUrl());
    assertEquals("<b>head scripts are allowed</b><script>alert('')</script>", wiki.getHead());
    assertEquals("<b>footer scripts are allowed</b><script>alert('')</script>", wiki.getFooter());
  }

  @Test
  public void update() throws Exception
  {
    SecurityService.setValidUserContext();

    Wiki wiki = DataGenerator.insertWiki();

    String oldName = wiki.getName();
    String newName = oldName + "-new";
    String newDescription = wiki.getDescription() + "-new";

    Wiki oldWiki = new Wiki();
    oldWiki.setName(oldName);

    AppFile oldRoot = _fileService.get(wiki, "/");
    assertNotNull(oldRoot);

    // updates attributes
    wiki.setName(newName);
    wiki.setDescription(newDescription);

    _wikiService.update(wiki);

    // reload
    wiki = _wikiService.get(wiki.getId());

    // check
    assertEquals(newName, wiki.getName());
    assertEquals(newDescription, wiki.getDescription());

    // old root should now be deleted
    oldRoot = _fileService.get(oldWiki, "/");
    assertNull(oldRoot);

    AppFile newRoot = _fileService.get(wiki, "/");

    assertNotNull(newRoot);

    _wikiService.delete(wiki);
  }
}