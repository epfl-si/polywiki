/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.web;

import ch.epfl.kis.polywiki.util.*;
import org.junit.*;

/**
 * SecurityWebTest
 */
public class SecurityWebTest extends BaseWebTest
{
  @Test
  public void security() throws Exception
  {
    // we login first
    myWikis();

    String content = FileUtil.readContent("/opt/projects/polywiki/doc/security-check.txt");

    String[] urls = content.split("\n");

    for (String url : urls)
    {
      if (!url.startsWith("http"))
      {
        continue;
      }

      _d.get(url);

      if (!textPresent("common.security.notEnoughRights") &&
          !textPresent("common.page.404"))
      {
        System.out.println("url = " + url);
      }
    }
  }
}