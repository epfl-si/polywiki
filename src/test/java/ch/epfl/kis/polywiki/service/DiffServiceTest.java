/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.service;

import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.util.*;
import ch.epfl.kis.polywiki.system.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.*;

/**
 * DiffServiceTestCase
 */
public class DiffServiceTest extends BaseWikiTest
{
  private DiffService _diffService;

  @BeforeEach
  public void setUp() throws Exception
  {
    super.setUp();

    _diffService = Factory.get(DiffService.class);
  }

  /**
   * testMakeDiffHtml
   *
   * @throws Exception on error.
   */
  @Test
  public void makeDiffHtml() throws Exception
  {
    PageArchive pageArchive1 = DataGenerator.pageArchive();
    PageArchive pageArchive2 = DataGenerator.pageArchive();

    _diffService.makeDiffHtml(pageArchive1, pageArchive2, Locale.ENGLISH);
  }

  /**
   * testGetNameAndTitleDiff
   *
   * @throws Exception on error.
   */
  @Test
  public void getNameAndTitleDiff() throws Exception
  {
    String name1 = "Old name";
    String name2 = "New name";
    String title1 = "Old title <b>bold</b>";
    String title2 = "New title <i>italic</i>";

    String result = _diffService.getNameAndTitleDiff(Locale.FRENCH, name1, name2, title1, title2);

    debug(result);

    // html should be escaped
    assertTrue(result.indexOf("italic") != -1);
    assertTrue(result.indexOf("&lt;") != -1);
    assertTrue(result.indexOf("&gt;") != -1);
    assertEquals(result.indexOf("<i>italic</i>"), -1);
  }
}