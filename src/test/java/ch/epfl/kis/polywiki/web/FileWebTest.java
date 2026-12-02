/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.web;

import ch.epfl.kis.polywiki.util.*;
import org.junit.*;

import java.net.*;

/**
 * FileWebTest
 */
public class FileWebTest extends BaseWebTest
{
  @Test
  public void list() throws Exception
  {
    wikiManage();

    click("Files");

    String name = "(été) test-" + StringUtil.randomString(8);

    String hash = "/" + URLEncoder.encode(name, "UTF-8");

    System.out.println(hash);

    hash = String.valueOf(hash.hashCode());

    set("textFolderName", name);

    click("buttonNewFolder");

    assertTextPresent(name);

    //click("fp" + hash);

    //click("buttonDelete");

    //acceptAlert();
  }
}