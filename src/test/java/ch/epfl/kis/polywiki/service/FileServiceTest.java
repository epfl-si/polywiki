/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.service;

import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.model.file.*;
import ch.epfl.kis.polywiki.util.*;
import ch.epfl.kis.polywiki.test.mvc.*;
import ch.epfl.kis.polywiki.system.*;
import ch.epfl.kis.polywiki.test.*;
import ch.epfl.kis.polywiki.util.*;
import org.apache.commons.io.*;
import org.junit.*;

import java.io.*;
import java.util.*;

/**
 * FileServiceTest
 */
public class FileServiceTest extends BaseTest
{
  private IFileService _fileService;
  private WikiService _wikiService;

  /**
   * The RFC 3986 section 2.2 Reserved Characters
   */
  public static String[] RESERVED_CHARS =
      {
          "!",
          "*",
          "'",
          "(",
          ")",
          ";",
          ":",
          "@",
          "&",
          "=",
          "+",
          "$",
          ",",
          "/",
          "?",
          "#",
          "[",
          "]"
      };

  /**
   * The paths that should be treated as root.
   */
  public static String[] ROOT_PATHS = {
      "",
      " ",
      "/",
      "/   ",
      "//   ",
      "/.",
      ".",
      "./",
      " /",
      " / ",
      "/../.",
      "   ",
      "+",
      "?",
      "/?",
      "#",
      "/#",
      "%",
      "%20",
      "%23",
      "/%23",
      "/?%23",
      "%26",
      "/%20/"};

  /**
   * A directory name with special characters for testing
   */
  private static final String DIR_NAME = "çäëïöü +" + IFileService.ALLOWED_CHARS + " (áéíóú) - [àèìòù] [âêîôû]";

  /**
   * A file name with special characters for testing
   */
  private static final String FILE_NAME = "äëïöü +" + IFileService.ALLOWED_CHARS + " (áéíóú) - [àèìòù] [âêîôû].txt";

  @Before
  public void setUp() throws Exception
  {
    super.setUp();

    _fileService = Factory.get("fileService.class");
    _wikiService = Factory.get(WikiService.class);

    assertEquals("https://documents.epfl.ch/apps/wiki", _fileService.getServerRootUrl());

    // makes sure those are working before running
    // other test cases
    assertNotRootUrl();
    assertNotWikiRootUrl();
  }

  @Test
  public void getPath() throws Exception
  {
    assertEquals("/%C3%A9t%C3%A9", _fileService.getPath(null, "été"));
    assertEquals("/%C3%A9t%C3%A9", _fileService.getPath("", "été"));
    assertEquals("/%C3%A9t%C3%A9", _fileService.getPath("/", "été"));
    assertEquals("/test/%C3%A9t%C3%A9", _fileService.getPath("/test", "été"));
  }

  @Test
  public void getSelectedPaths() throws Exception
  {
    MockRequest request = new MockRequest();

    assertNull(_fileService.getSelectedPaths(request));

    String a1 = "/" + HttpUtil.encode("été");

    String queryString = "fp=" + a1;

    request.setQueryString(queryString);
    request.setParameter("fp", a1);

    String[] values = _fileService.getSelectedPaths(request);

    assertEquals(a1, values[0]);
  }

  @Test
  public void specialChars() throws Exception
  {
    Wiki wiki = getWiki();

    char[] chars = {'\u20ac', '?', 'ã', '?', '?', 'õ', '?'};

    byte[] data = getBytes();

    for (char c : chars)
    {
      String path = _fileService.getPath("/", c + ".txt");

      try
      {
        _fileService.put(wiki, path, data);

        System.out.println(c + " : SUCCESS");
      }
      catch (IOException e)
      {
        System.out.println(c + " : FAIL");
      }
    }

    _wikiService.delete(wiki);
  }

  @Test
  public void getRequestPaths()
  {
    MockRequest request = new MockRequest();

    _fileService.getSelectedPaths(request);
  }

  @Test
  public void getNavbar()
  {
    String root1 = BaseFileService.getNavbar("/", "", "toto", Locale.ENGLISH);
    String root2 = BaseFileService.getNavbar("/", "/", "toto", Locale.ENGLISH);
    String folders = BaseFileService.getNavbar("/", "/folder1/folder2/file.txt", "toto", Locale.ENGLISH);

    debug(root1);
    debug(root2);
    debug(folders);
  }

  @Test
  public void getWorkingPathGet() throws Exception
  {
    MockRequest request = new MockRequest();

    String path = "/%C3%A9t%C3%A9";

    request.setQueryString("path=" + path);

    String workingPath = _fileService.getWorkingPath(request);

    assertEquals(path, workingPath);
  }

  @Test
  public void getWorkingPathPost() throws Exception
  {
    MockRequest request = new MockRequest();
    request.setMethod("POST");

    String path = "/%C3%A9t%C3%A9";

    request.setParameter("path", path);

    String workingPath = _fileService.getWorkingPath(request);

    assertEquals(path, workingPath);
  }

  @Test
  public void cleanFileName()
  {
    assertEquals(IFileService.ALLOWED_CHARS + "abc123", IFileService.ALLOWED_CHARS + "abc123");

    assertEquals("abc.def", _fileService.cleanFileName("a${b}c..def"));
    assertEquals("abcdef", _fileService.cleanFileName("  a${b}c/def  "));
  }

  @Test
  public void getServerRootUrl()
  {
    String url = _fileService.getServerRootUrl();

    assertEquals("https://documents.epfl.ch/apps/wiki", url);

    debug(url);
  }

  @Test
  public void moveRootFail() throws Exception
  {
    String name = "testkis-" + StringUtil.randomString(16);

    try
    {
      _fileService.moveRoot(null, null);
      fail();
    }
    catch (Exception e)
    {
    }

    try
    {
      _fileService.moveRoot(name, null);
      fail();
    }
    catch (Exception e)
    {
    }

    try
    {
      _fileService.moveRoot(null, name);
      fail();
    }
    catch (Exception e)
    {
    }

    try
    {
      _fileService.moveRoot("   ", null);
      fail();
    }
    catch (Exception e)
    {
    }

    try
    {
      _fileService.moveRoot(null, "   ");
      fail();
    }
    catch (Exception e)
    {
    }
  }

  @Test
  public void moveRoot() throws Exception
  {
    Wiki wiki = getWiki();

    String oldName = wiki.getName();
    String newName = oldName + "-new";

    AppFile oldRoot = _fileService.get(wiki, "/");

    assertTrue(oldRoot.isDirectory());

    // move
    _fileService.moveRoot(oldName, newName);

    // old is gone
    oldRoot = _fileService.get(wiki, "/");

    assertNull(oldRoot);

    // new is there
    wiki.setName(newName);

    AppFile newRoot = _fileService.get(wiki, "/");

    assertTrue(newRoot.isDirectory());

    _wikiService.delete(wiki);

    newRoot = _fileService.get(wiki, "/");

    assertNull(newRoot);
  }

  @Test
  public void getProxyUrl() throws Exception
  {
    Wiki wiki = getWiki();

    String path = _fileService.getProxyUrl(wiki, "/");

    assertTrue(path.endsWith("/" + wiki.getName() + "/documents/"));

    debug(path);

    _wikiService.delete(wiki);
  }

  @Test
  public void exists() throws IOException
  {
    Wiki wiki = getWiki();

    String path = "toto.txt";

    assertFalse(_fileService.exists(wiki, path));

    _fileService.put(wiki, path, getBytes());

    assertTrue(_fileService.exists(wiki, path));

    _wikiService.delete(wiki);
  }

  /**
   * Test that a move does not override an existing
   * destination.
   *
   * @throws IOException on IO error.
   */
  @Test
  public void moveOverride() throws IOException
  {
    Wiki wiki = getWiki();

    byte[] a = "aaa".getBytes();
    byte[] b = "bbb".getBytes();

    _fileService.put(wiki, "/a.txt", a);
    _fileService.put(wiki, "/b.txt", b);

    String aContent = StringAdvancedUtil.inputStreamToString(_fileService.getInputStream(wiki, "/a.txt"));
    String bContent = StringAdvancedUtil.inputStreamToString(_fileService.getInputStream(wiki, "/b.txt"));

    assertEquals("aaa", aContent);
    assertEquals("bbb", bContent);

    // move
    _fileService.move(wiki, "/a.txt", "/b.txt");

    // reload
    aContent = StringAdvancedUtil.inputStreamToString(_fileService.getInputStream(wiki, "/a.txt"));
    bContent = StringAdvancedUtil.inputStreamToString(_fileService.getInputStream(wiki, "/b.txt"));

    assertEquals("aaa", aContent);
    assertEquals("bbb", bContent);

    _wikiService.delete(wiki);
  }

  @Test
  public void move() throws IOException
  {
    Wiki wiki = getWiki();

    String oldDirectory = "/test";
    String newDirectory = "/test2";
    String oldPath = _fileService.getPath(oldDirectory, FILE_NAME);
    String newPath = _fileService.getPath(newDirectory, FILE_NAME);

    byte[] data = getBytes();

    // create the directory
    _fileService.createDirectory(wiki, oldDirectory);

    AppFile dir = _fileService.get(wiki, oldDirectory);
    assertTrue(dir.isDirectory());

    // put the file
    _fileService.put(wiki, oldPath, data);
    AppFile file = _fileService.get(wiki, oldPath);
    assertNotNull(file);

    // move the same path
    _fileService.move(wiki, oldDirectory, oldDirectory);
    dir = _fileService.get(wiki, oldDirectory);
    file = _fileService.get(wiki, oldPath);
    assertNotNull(dir);
    assertNotNull(file);

    // move the directory
    _fileService.move(wiki, oldDirectory, newDirectory);

    // old dir is gone
    dir = _fileService.get(wiki, oldDirectory);
    assertNull(dir);

    // old file is gone
    file = _fileService.get(wiki, oldPath);
    assertNull(file);

    // new dir is here
    dir = _fileService.get(wiki, newDirectory);
    assertTrue(dir.isDirectory());

    // new file is here
    file = _fileService.get(wiki, newPath);
    assertNotNull(file);

    _wikiService.delete(wiki);
  }

  @Test
  public void cleanPath()
  {
    // root path
    assertEquals("/", _fileService.cleanPath(null));
    assertEquals("/", _fileService.cleanPath("           "));
    assertEquals("/", _fileService.cleanPath("/"));

    // starts with /
    assertEquals("/toto", _fileService.cleanPath("toto"));
    assertEquals("/titi", _fileService.cleanPath(" titi"));
    assertEquals("/titi", _fileService.cleanPath(" titi   "));

    // ends with /
    assertEquals("/toto", _fileService.cleanPath("toto/"));
    assertEquals("/titi", _fileService.cleanPath(" titi/"));
    assertEquals("/titi", _fileService.cleanPath(" titi/   "));

    // special chars
    assertEquals("/toto2", _fileService.cleanPath("/toto?#;<>2"));

    // directory traversal
    assertEquals("/./toto", _fileService.cleanPath("../toto"));
    assertEquals("/./toto", _fileService.cleanPath("......./toto"));
  }

  @Test
  public void getFile() throws Exception
  {
    Wiki wiki = getWiki();

    byte[] data = getBytes();

    String path = _fileService.getPath("/", FILE_NAME);

    _fileService.put(wiki, path, data);

    AppFile file = _fileService.get(wiki, path);

    assertFalse(file.isDirectory());

    _wikiService.delete(wiki);
  }

  @Test
  public void getFile404() throws Exception
  {
    Wiki wiki = getWiki();

    String path = "/" + StringUtil.randomString(32);

    AppFile file = _fileService.get(wiki, path);

    assertNull(file);

    _wikiService.delete(wiki);
  }

  @Test
  public void createRoot() throws Exception
  {
    // we don't insert a Wiki to test createRoot
    // in isolation
    Wiki wiki = DataGenerator.wiki();

    AppFile root = _fileService.get(wiki, "/");

    assertNull(root);

    _fileService.createRoot(wiki);

    root = _fileService.get(wiki, "/");

    assertTrue(root.isDirectory());

    _fileService.deleteRoot(wiki);

    root = _fileService.get(wiki, "/");

    assertNull(root);
  }

  @Test
  public void wikiCreate() throws Exception
  {
    Wiki wiki = getWiki();

    AppFile root = _fileService.get(wiki, "/");

    assertTrue(root.isDirectory());

    _wikiService.delete(wiki);
  }

  @Test
  public void testGetUrl()
  {
    String path = "/";

    Wiki illegal = new Wiki();

    try
    {
      _fileService.getUrl(illegal, path);
      fail();
    }
    catch (Exception e)
    {
    }

    illegal.setName("");

    try
    {
      _fileService.getUrl(illegal, path);
      fail();
    }
    catch (Exception e)
    {
    }

    illegal.setName("/");

    try
    {
      _fileService.getUrl(illegal, "");
      fail();
    }
    catch (Exception e)
    {
    }

    Wiki wiki = getWiki();

    String url = _fileService.getUrl(wiki, path);

    assertTrue(url.endsWith(path));
  }

  @Test
  public void delete() throws Exception
  {
    Wiki wiki = getWiki();

    try
    {
      _fileService.delete(wiki, "/");
      fail();
    }
    catch (Exception e)
    {
      System.out.println(e.getMessage());
    }

    String path1 = "/test";
    String path2 = "/test2";

    _fileService.createDirectory(wiki, path1);
    _fileService.createDirectory(wiki, path2);

    AppFile dir1 = _fileService.get(wiki, path1);
    AppFile dir2 = _fileService.get(wiki, path2);

    assertTrue(dir1.isDirectory());
    assertTrue(dir2.isDirectory());

    // delete path1
    _fileService.delete(wiki, path1);

    dir1 = _fileService.get(wiki, path1);
    dir2 = _fileService.get(wiki, path2);

    assertNull(dir1);
    assertTrue(dir2.isDirectory());

    // delete path2
    _fileService.delete(wiki, path2);

    dir1 = _fileService.get(wiki, path1);
    dir2 = _fileService.get(wiki, path2);

    assertNull(dir1);
    assertNull(dir2);
  }

  @Test
  public void assertNotRootUrl() throws Exception
  {
    Wiki wiki = DataGenerator.wiki();

    String ok1 = _fileService.getUrl(wiki, "/");
    String ok2 = _fileService.getUrl(wiki, "/test");
    String ok3 = _fileService.getUrl(wiki, "/apps/wiki");

    // ok
    _fileService.assertNotRootUrl(ok1);
    _fileService.assertNotRootUrl(ok2);
    _fileService.assertNotRootUrl(ok3);

    for (String c : ROOT_PATHS)
    {
      checkRootUrl(" " + c);
      checkRootUrl(c);
      checkRootUrl(c + " ");
      checkRootUrl("%" + c);
      checkRootUrl("/" + c);
      checkRootUrl(_fileService.encode(c));
      checkRootUrl("/" + _fileService.encode(c));
    }

    for (String c : RESERVED_CHARS)
    {
      checkRootUrl(" " + c);
      checkRootUrl(c);
      checkRootUrl(c + " ");
      checkRootUrl("%" + c);
      checkRootUrl("/" + c);
      checkRootUrl(_fileService.encode(c));
      checkRootUrl("/" + _fileService.encode(c));
    }
  }

  @Test
  public void assertNotWikiRootUrl() throws Exception
  {
    Wiki wiki = DataGenerator.wiki();

    // ok
    _fileService.assertNotRootUrl(wiki, _fileService.getUrl(wiki, "/a"));
    _fileService.assertNotRootUrl(wiki, _fileService.getUrl(wiki, "/test.txt"));
    _fileService.assertNotRootUrl(wiki, _fileService.getUrl(wiki, "/test/test.txt"));
    _fileService.assertNotRootUrl(wiki, _fileService.getUrl(wiki, "/%20"));
    // ok because it becomes /a
    _fileService.assertNotRootUrl(wiki, _fileService.getUrl(wiki, "?a"));

    checkRootUrl(wiki, null);

    String[] illegal = {"", "  ", "/", "?", "&", "!", "#", "+", ";"};

    for (String s : illegal)
    {
      checkRootUrl(wiki, s);
      checkRootUrl(wiki, "/" + s);
      checkRootUrl(wiki, s + " ");
    }
  }

  @Test
  public void deleteSub() throws Exception
  {
    Wiki wiki = getWiki();

    _fileService.createDirectory(wiki, "/a");
    _fileService.createDirectory(wiki, "/aa");

    _fileService.delete(wiki, "/a");

    assertFalse(_fileService.exists(wiki, "/a"));
    assertTrue(_fileService.exists(wiki, "/aa"));

    // cleanup
    _wikiService.delete(wiki);
  }

  @Test
  public void moveSub() throws Exception
  {
    Wiki wiki = getWiki();

    _fileService.createDirectory(wiki, "/a");
    _fileService.createDirectory(wiki, "/aa");
    _fileService.createDirectory(wiki, "/b");

    _fileService.move(wiki, "/a", "/b/a");

    assertFalse(_fileService.exists(wiki, "/a"));
    assertTrue(_fileService.exists(wiki, "/aa"));
    assertTrue(_fileService.exists(wiki, "/b"));
    assertTrue(_fileService.exists(wiki, "/b/a"));

    // cleanup
    _wikiService.delete(wiki);
  }

  @Test
  public void deleteRoot() throws Exception
  {
    Wiki wiki1 = getWiki();
    Wiki wiki2 = getWiki();

    AppFile root1 = _fileService.get(wiki1, "/");
    AppFile root2 = _fileService.get(wiki2, "/");

    assertTrue(root1.isDirectory());
    assertTrue(root2.isDirectory());

    assertNotSame(root1.getUrl(), root2.getUrl());

    // delete root1
    _fileService.deleteRoot(wiki1);

    // reload
    root1 = _fileService.get(wiki1, "/");
    root2 = _fileService.get(wiki2, "/");

    assertNull(root1);
    assertTrue(root2.isDirectory());

    // delete root2
    _fileService.deleteRoot(wiki2);

    // reload
    root1 = _fileService.get(wiki1, "/");
    root2 = _fileService.get(wiki2, "/");

    assertNull(root1);
    assertNull(root2);
  }

  @Test
  public void copy() throws Exception
  {
    Wiki wiki = getWiki();

    String path1 = _fileService.getPath("/", FILE_NAME);
    String path2 = _fileService.getPath("/", FILE_NAME + ".copy");

    _fileService.put(wiki, path1, getBytes());

    AppFile file1 = _fileService.get(wiki, path1);
    AppFile file2 = _fileService.get(wiki, path2);

    assertNotNull(file1);
    assertNull(file2);

    // copy same path
    _fileService.copy(wiki, path1, path1);

    file1 = _fileService.get(wiki, path1);
    file2 = _fileService.get(wiki, path2);

    assertNotNull(file1);
    assertNull(file2);

    // real copy
    _fileService.copy(wiki, path1, path2);

    file1 = _fileService.get(wiki, path1);
    file2 = _fileService.get(wiki, path2);

    assertNotNull(file1);
    assertNotNull(file2);

    assertEquals(file1.getSize(), file2.getSize());

    _wikiService.delete(wiki);
  }

  @Test
  public void createDirectory() throws Exception
  {
    Wiki wiki = getWiki();

    String path = _fileService.getPath("/", DIR_NAME);

    AppFile appFile = _fileService.get(wiki, path);

    assertNull(appFile);

    _fileService.createDirectory(wiki, path);

    appFile = _fileService.get(wiki, path);

    assertTrue(appFile.isDirectory());
    assertEquals(DIR_NAME, appFile.getName());

    _wikiService.delete(wiki);
  }

  @Test
  public void createDirectoryTwice() throws Exception
  {
    Wiki wiki = getWiki();

    String dirPath = "/test";
    String filePath = dirPath + "/test.txt";

    _fileService.createDirectory(wiki, dirPath);

    byte[] data = getBytes();

    _fileService.put(wiki, filePath, data);

    AppFile file = _fileService.get(wiki, filePath);
    assertNotNull(file);

    _fileService.createDirectory(wiki, dirPath);

    file = _fileService.get(wiki, filePath);
    assertNotNull(file);

    _wikiService.delete(wiki);
  }

  @Test
  public void put() throws Exception
  {
    Wiki wiki = getWiki();

    String path = _fileService.getPath("/", FILE_NAME);

    byte[] data = getBytes();

    _fileService.put(wiki, path, data);

    AppFile file = _fileService.get(wiki, path);

    assertNotNull(file);

    assertEquals("text/plain", file.getContentType());
    assertEquals(FILE_NAME, file.getName());

    _wikiService.delete(wiki);
  }

  @Test
  public void putTwice() throws Exception
  {
    Wiki wiki = getWiki();

    String path = _fileService.getPath("/", FILE_NAME);

    byte[] data = getBytes();

    _fileService.put(wiki, path, data);

    AppFile file = _fileService.get(wiki, path);

    assertNotNull(file);
    assertEquals("text/plain", file.getContentType());
    assertEquals(FILE_NAME, file.getName());

    // 2nd time
    _fileService.put(wiki, path, data);

    file = _fileService.get(wiki, path);

    assertNotNull(file);
    assertEquals("text/plain", file.getContentType());
    assertEquals(FILE_NAME, file.getName());

    _wikiService.delete(wiki);
  }

  @Test
  public void list() throws Exception
  {
    Wiki wiki = getWiki();

    _fileService.createDirectory(wiki, "test1");
    _fileService.createDirectory(wiki, "test2");

    String path = _fileService.getPath("/", FILE_NAME);

    _fileService.put(wiki, path, getBytes());

    List<AppFile> files = _fileService.list(wiki, "/");

    assertEquals(3, files.size());

    //_wikiService.delete(wiki);
  }

  /**
   * Tests the returned order of the list method. Folders
   * should come first, then files. Also test a subfolder
   * having the same name as it's parent. The order is
   * case insensitive.
   *
   * @throws Exception
   */
  @Test
  public void listOrder() throws Exception
  {
    Wiki wiki = getWiki();

    // tree :
    //
    //    /zz
    //    /zz/aa
    //    /zz/BB
    //    /zz/zz
    //    /zz/aa.txt
    //    /zz/BB.txt
    //    /zz/zz.txt

    _fileService.createDirectory(wiki, "/zz");
    _fileService.createDirectory(wiki, "/zz/zz");
    _fileService.createDirectory(wiki, "/zz/aa");
    _fileService.createDirectory(wiki, "/zz/BB");
    _fileService.put(wiki, "/zz/BB.txt", getBytes());
    _fileService.put(wiki, "/zz/zz.txt", getBytes());
    _fileService.put(wiki, "/zz/aa.txt", getBytes());

    List<AppFile> list = _fileService.list(wiki, "/zz");

    assertEquals(6, list.size());

    // test the order
    checkFile(list.get(0), true, "aa", "/zz/aa");
    checkFile(list.get(1), true, "BB", "/zz/BB");
    checkFile(list.get(2), true, "zz", "/zz/zz");
    checkFile(list.get(3), false, "aa.txt", "/zz/aa.txt");
    checkFile(list.get(4), false, "BB.txt", "/zz/BB.txt");
    checkFile(list.get(5), false, "zz.txt", "/zz/zz.txt");

    _wikiService.delete(wiki);
  }

  /**
   * Tests the given AppFile.
   *
   * @param file the AppFile.
   * @param isDirectory true if we expect a directory.
   * @param name the expected name.
   * @param path the expected path.
   */
  private void checkFile(AppFile file, boolean isDirectory, String name, String path)
  {
    assertEquals(isDirectory, file.isDirectory());
    assertEquals(name, file.getName());
    assertEquals(path, file.getPath());
  }

  @Test
  public void listDirectories() throws Exception
  {
    Wiki wiki = getWiki();

    // directories
    _fileService.createDirectory(wiki, "/test1");
    _fileService.createDirectory(wiki, "/test2");

    // files
    _fileService.put(wiki, "/test3.txt", getBytes());
    _fileService.put(wiki, _fileService.getPath("/", FILE_NAME), getBytes());

    List<AppFile> files = _fileService.listDirectories(wiki, "/");

    assertEquals(2, files.size());

    for (AppFile file : files)
    {
      assertTrue(file.isDirectory());
    }

    _wikiService.delete(wiki);
  }

  @Test
  public void listDirectoriesOrder() throws Exception
  {
    Wiki wiki = getWiki();

    // directories
    _fileService.createDirectory(wiki, "/BB");
    _fileService.createDirectory(wiki, "/aa");
    _fileService.createDirectory(wiki, "/DD");
    _fileService.createDirectory(wiki, "/cc");
    _fileService.createDirectory(wiki, "/DD/ee");
    _fileService.createDirectory(wiki, "/DD/AA");
    _fileService.createDirectory(wiki, "/DD/DD");
    _fileService.createDirectory(wiki, "/DD/zz");

    List<AppFile> level1 = _fileService.listDirectories(wiki, "/");

    assertEquals(4, level1.size());

    checkFile(level1.get(0), true, "aa", "/aa");
    checkFile(level1.get(1), true, "BB", "/BB");
    checkFile(level1.get(2), true, "cc", "/cc");
    checkFile(level1.get(3), true, "DD", "/DD");

    List<AppFile> level2 = _fileService.listDirectories(wiki, "/DD");

    assertEquals(4, level2.size());

    checkFile(level2.get(0), true, "AA", "/DD/AA");
    checkFile(level2.get(1), true, "DD", "/DD/DD");
    checkFile(level2.get(2), true, "ee", "/DD/ee");
    checkFile(level2.get(3), true, "zz", "/DD/zz");

    _wikiService.delete(wiki);
  }

  @Test
  public void listDirectories404() throws Exception
  {
    Wiki wiki = getWiki();

    List<AppFile> files = _fileService.listDirectories(wiki, "/toto");

    assertNull(files);

    _wikiService.delete(wiki);
  }

  @Test
  public void list404() throws Exception
  {
    Wiki wiki = getWiki();

    String path = "/" + StringUtil.randomString(32);

    List<AppFile> files = _fileService.list(wiki, path);

    assertNull(files);

    _wikiService.delete(wiki);
  }

  @Test
  public void getInputStream() throws Exception
  {
    Wiki wiki = getWiki();

    byte[] data = getBytes();

    String path = _fileService.getPath("/", FILE_NAME);

    _fileService.put(wiki, path, data);

    InputStream in = _fileService.getInputStream(wiki, path);

    assertNotNull(in);

    in.close();

    _wikiService.delete(wiki);
  }

  @Test
  public void getSpace() throws Exception
  {
    Wiki wiki = getWiki();

    AppFile home = _fileService.get(wiki, "/");

    assertNotNull(home);

    String[] illegal = {"?", "%20", "%", "!", "&"};

    for (String s : illegal)
    {
      try
      {
        _fileService.assertNotRootUrl(wiki, _fileService.getUrl(wiki, s));

        assertNull(_fileService.get(wiki, s));

        System.out.println("s = " + s);
      }
      catch (Exception e)
      {
        // was a root url
      }
    }


    _wikiService.delete(wiki);
  }

  @Test
  public void getDirectory() throws Exception
  {
    Wiki wiki = getWiki();

    String dirPath = _fileService.getPath("/", DIR_NAME);

    String dirPathEncoded = _fileService.encode(DIR_NAME);

    _fileService.createDirectory(wiki, dirPath);

    // put some files
    String file1 = _fileService.getPath(dirPathEncoded, FILE_NAME + ".1");
    String file2 = _fileService.getPath(dirPathEncoded, FILE_NAME + ".2");
    String file3 = _fileService.getPath(dirPathEncoded, FILE_NAME + ".3");

    _fileService.put(wiki, file1, getBytes());
    _fileService.put(wiki, file2, getBytes());
    _fileService.put(wiki, file3, getBytes());

    List<AppFile> files = _fileService.list(wiki, dirPathEncoded);

    assertEquals(3, files.size());

    AppFile dir = _fileService.get(wiki, dirPath);

    assertTrue(dir.isDirectory());

    _wikiService.delete(wiki);
  }

  @Test
  public void getUrl() throws Exception
  {
    Wiki illegal = new Wiki();

    // empty Wiki name
    try
    {
      _fileService.getUrl(illegal, "/hello");
      fail();
    }
    catch (Exception e)
    {
    }

    // empty Wiki name
    try
    {
      illegal.setName("           ");
      _fileService.getUrl(illegal, "/hello");
      fail();
    }
    catch (Exception e)
    {
    }

    Wiki wiki = getWiki();

    // null -> should be root url
    String url = _fileService.getUrl(wiki, null);
    assertTrue(url.endsWith("/" + wiki.getName() + "/"));

    // empty -> should be root url
    url = _fileService.getUrl(wiki, "         ");
    assertTrue(url.endsWith("/" + wiki.getName() + "/"));

    // not starting slash
    url = _fileService.getUrl(wiki, "toto");
    assertTrue(url.endsWith("/" + wiki.getName() + "/toto"));

    // ending slash
    url = _fileService.getUrl(wiki, "toto/");
    assertTrue(url.endsWith("/" + wiki.getName() + "/toto"));

    // ending slash 2
    url = _fileService.getUrl(wiki, "/toto/");
    assertTrue(url.endsWith("/" + wiki.getName() + "/toto"));

    // dots
    url = _fileService.getUrl(wiki, "/../toto");
    assertTrue(url.endsWith("/" + wiki.getName() + "/./toto"));

    // ?
    url = _fileService.getUrl(wiki, "?a");
    assertTrue(url.endsWith("/a"));

    // #
    url = _fileService.getUrl(wiki, "#a");
    assertTrue(url.endsWith("/a"));

    _wikiService.delete(wiki);
  }

  /**
   * Returns an array of bytes for file content testing.
   *
   * @return an array of bytes for file content testing.
   *
   * @throws IOException on IO error.
   */
  private byte[] getBytes() throws IOException
  {
    return FileUtils.readFileToByteArray(new File("/etc/hosts"));
  }

  /**
   * Returns a valid Wiki.
   *
   * @return the Wiki.
   */
  private Wiki getWiki()
  {
    SecurityService.setValidUserContext();

    Wiki wiki = DataGenerator.insertWiki();

    return wiki;
  }

  /**
   * Asserts that the given URL is considered as the root URL.
   *
   * @param path the path.
   */
  private void checkRootUrl(String path)
  {
    String url = _fileService.getServerRootUrl() + path;

    try
    {
      _fileService.assertNotRootUrl(url);

      fail("URL " + url + " should be considered as root");
    }
    catch (Exception e)
    {
      // this is expected
    }
  }

  /**
   * Asserts that the given URL is considered as the given
   * Wiki root URL.
   *
   * @param path the path.
   */
  private void checkRootUrl(Wiki wiki, String path)
  {
    String url = _fileService.getUrl(wiki, path);

    try
    {
      _fileService.assertNotRootUrl(wiki, url);

      fail("URL " + url + " (path : " + path + ") should be considered as root");
    }
    catch (Exception e)
    {
      // this is expected
    }
  }
}