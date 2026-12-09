/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.util;

import org.junit.jupiter.api.*;

import java.util.*;

/**
 * FormaterTestCase
 */
public class FormatterTest extends BaseWikiTest
{
  @BeforeEach
  public void setUp() throws Exception
  {
    super.setUp();
  }

  /**
   * testFormatFileSize
   *
   * @throws Exception on error.
   */
  @Test
  public void formatFileSize() throws Exception
  {
    int size = 1024;
    Locale locale = Locale.FRENCH;

    assertEquals("1 Ko", Formatter.formatFileSize(size, locale));

    size = 1400;

    assertEquals("1.4 Ko", Formatter.formatFileSize(size, locale));

    size = 2048;

    assertEquals("2 Ko", Formatter.formatFileSize(size, locale));

    size = 1024 * 1024;

    assertEquals("1 Mo", Formatter.formatFileSize(size, locale));

    size = 1228 * 1024;

    assertEquals("1.2 Mo", Formatter.formatFileSize(size, locale));
  }
}
