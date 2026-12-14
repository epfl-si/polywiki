/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.model;

import ch.epfl.kis.polywiki.system.*;
import ch.epfl.kis.polywiki.test.*;
import ch.epfl.kis.polywiki.util.*;
import org.junit.jupiter.api.Test;

/**
 * PageTest
 */
public class PageTest  extends BaseTest
{
  @Test
  public void truncatedName()
  {
    Page page = new Page();

    int max = Constants.PAGE_NAME_TRUNCATE_AFTER + 3;

    // exact
    page.setName(StringUtil.randomString(Constants.PAGE_NAME_TRUNCATE_AFTER));

    String truncated = page.getTruncatedName();

    assertEquals(max, truncated.length());

    // +1
    page.setName(StringUtil.randomString(Constants.PAGE_NAME_TRUNCATE_AFTER + 1));

    truncated = page.getTruncatedName();

    assertEquals(max, truncated.length());

    // -1
    page.setName(StringUtil.randomString(Constants.PAGE_NAME_TRUNCATE_AFTER - 1));

    truncated = page.getTruncatedName();

    assertEquals(Constants.PAGE_NAME_TRUNCATE_AFTER - 1, truncated.length());
  }
}