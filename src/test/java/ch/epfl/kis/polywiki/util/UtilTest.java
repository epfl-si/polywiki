/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.util;

import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.service.*;
import ch.epfl.kis.polywiki.system.*;
import ch.epfl.kis.polywiki.test.*;
import org.junit.jupiter.api.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * UtilTestCase.
 */
public class UtilTest extends BaseTest
{
  /**
   * testCleanHtml
   *
   * @throws Exception on error.
   */
  @Test
  public void cleanHtml() throws Exception
  {
    Page page = DataGenerator.page();

    page.setContent("<dirty>hello</dirty>");

    Assertions.assertEquals("hello", Util.cleanHtml(page.getContent()));
  }

  /**
   * testRemoveScriptTag
   *
   * @throws Exception on error.
   */
  @Test
  public void stripHarmfulTags() throws Exception
  {
    String subject = "Some content with some <script> and < script> and <    script language='JavaScript'   >tags";

    String result = Util.removeScriptTag(subject);

    assertEquals("Some content with some tags", result);
  }

  /**
   * testRemoveXss
   *
   * @throws Exception on error.
   */
  @Test
  public void removeXSS() throws Exception
  {
    String subject = "Some content with some <script> and < script> and <    script language='JavaScript'   >tags";

    String result = Util.removeXss(subject);

    assertEquals("Some content with some", result);
  }
}