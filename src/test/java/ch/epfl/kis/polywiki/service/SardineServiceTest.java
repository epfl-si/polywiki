/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.service;

import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.model.file.*;
import ch.epfl.kis.polywiki.util.*;
import ch.epfl.kis.polywiki.system.*;
import ch.epfl.kis.polywiki.test.*;
import ch.epfl.kis.polywiki.util.*;
import com.github.sardine.*;
import org.apache.commons.io.*;
import org.junit.*;

import java.io.*;

/**
 * SardineServiceTest.
 */
public class SardineServiceTest extends BaseTest
{
  private SardineService _sardineService;

  @Before
  public void setUp() throws Exception
  {
    super.setUp();

    _sardineService = Factory.get(SardineService.class);
  }

  @Test
  public void getAcl() throws Exception
  {
    SecurityService.setValidUserContext();

    Wiki wiki = DataGenerator.insertPrivateWiki();

    String path = "/test.txt";

    _sardineService.put(wiki, path, getBytes());

    AppFile file = _sardineService.get(wiki, path);

    BeanUtil.printInfo(file);

    //DavAcl acl = _sardineService.getAcl(wiki, path);

    //BeanUtil.printInfo(acl);

    // cleanup
    DataGenerator.deleteWiki(wiki);
  }

  /**
   * Returns an array of bytes for file content testing.
   *
   * @return an array of bytes for file content testing.
   *
   * @throws java.io.IOException on IO error.
   */
  private byte[] getBytes() throws IOException
  {
    return FileUtils.readFileToByteArray(new File("/etc/hosts"));
  }
}