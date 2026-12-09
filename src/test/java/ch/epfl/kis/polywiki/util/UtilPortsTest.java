/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.util;

import java.util.Properties;

import ch.epfl.kis.polywiki.system.ApplicationResources;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Spot-checks of the util ports, pinning the semantics the webapp relies on. setUp() loads the
application properties like the ApplicationListener boot does.
 */
public class UtilPortsTest {

  @BeforeEach
  protected void setUp() throws Exception {
    Properties properties = new Properties();
    properties.load(getClass().getResourceAsStream("/polywiki.application.properties"));
    ApplicationResources.setProperties(properties);
  }

  // ---- StringUtil ----

  @Test
  public void testAlphanumericFiltering() {
    assertEquals("ab12", StringUtil.alphanumeric("ab12_-!", null));
    assertEquals("ab12_-", StringUtil.alphanumeric("ab12_-!", ".-_"));
    assertEquals("ab", StringUtil.alphanumeric("  ab  ", null));
    assertNull(StringUtil.alphanumeric(null, ".-"));
  }

  @Test
  public void testAlphaAndNumeric() {
    assertEquals("Heigvd", StringUtil.alpha("Heig-vd", null));
    assertEquals("Heig-vd", StringUtil.alpha("Heig-vd", "-"));
    assertEquals("123", StringUtil.numeric("a1b2c3", null));
    // numeric() keeps digits + the additional chars themselves (not number syntax)
    assertEquals("12.5", StringUtil.numeric("12.5", "."));
    assertEquals("125", StringUtil.numeric("12,5", "."));
  }

  @Test
  public void testEmailAndUrl() {
    assertEquals("a@b.c", StringUtil.email("a!@b.c?"));
    assertEquals("http://x.y/z", StringUtil.url("http://x.y/z'"));
  }

  @Test
  public void testRemoveWhitespaceAndDuplicates() {
    // upstream removeWhitespace() strips spaces only, not other whitespace
    assertEquals("abcd", StringUtil.removeWhitespace("a b cd"));
    assertEquals("abc", StringUtil.removeWhitespace("a b c"));
    assertEquals("a b c", StringUtil.removeDuplicateWhitespace("a  b   c"));
  }

  @Test
  public void testRemoveLastChar() {
    assertEquals("abc", StringUtil.removeLastChar("abcd"));
    assertEquals("ab", StringUtil.removeLastChar("ab.", '.'));
    assertEquals("ab", StringUtil.removeLastChar("ab", '.'));
  }

  @Test
  public void testTruncate() {
    assertEquals("abc...", StringUtil.truncate("abcdef", 3));
    assertEquals("ab", StringUtil.truncate("ab", 3));
    assertEquals("ab...", StringUtil.truncate("ab cd", 4));
  }

  // ---- Check ----

  @Test
  public void testIsEmpty() {
    assertTrue(Check.isEmpty(null));
    assertTrue(Check.isEmpty("   "));
    assertFalse(Check.isEmpty("x"));
  }

  @Test
  public void testPredicates() {
    assertTrue(Check.isEmail("first.last@epfl.ch"));
    assertFalse(Check.isEmail("not-an-email"));
    assertTrue(Check.isUrl("https://www.epfl.ch/page"));
    assertFalse(Check.isUrl("ftp://www.epfl.ch"));
    assertTrue(Check.isAlphanumericAndHyphen("test-selenium"));
    assertFalse(Check.isAlphanumericAndHyphen("test_selenium"));
    assertTrue(Check.isIp("128.178.1.1"));
    assertFalse(Check.isIp("999.1.1.1"));
  }

  @Test
  public void testStartsWith() {
    assertTrue(Check.startsWith("/public/x", new String[] { "/public", "/private" }));
    assertFalse(Check.startsWith("/static/x", new String[] { "/public", "/private" }));
    assertFalse(Check.startsWith(null, new String[] { "/public" }));
  }

  // ---- NumberUtil ----

  @Test
  public void testParseWithDefaults() {
    assertEquals(5, NumberUtil.parseInt("5", 0));
    assertEquals(0, NumberUtil.parseInt("x", 0));
    assertEquals(0, NumberUtil.parseInt("", 0));
    assertEquals(7L, NumberUtil.parseLong("7", 1L));
    assertEquals(1L, NumberUtil.parseLong("x", 1L));
    assertEquals(3, NumberUtil.parseInt((Object) "3", 0));
    assertEquals(0, NumberUtil.parseInt((Object) null, 0));
  }

  @Test
  public void testParseIntLenient() {
    assertEquals(123, NumberUtil.parseIntLenient("a1b2c3"));
    assertEquals(9, NumberUtil.parseIntLenient("abc", 9));
    assertEquals(12, NumberUtil.parseIntLenient("12ab", 9));
    assertEquals(9, NumberUtil.parseIntLenient("", 9));
  }

  @Test
  public void testFormatInt() {
    assertEquals("1,234,567", NumberUtil.formatInt(1234567, ','));
    assertEquals("-987", NumberUtil.formatInt(-987, ','));
  }

  // ---- ArrayUtil ----

  @Test
  public void testContains() {
    assertTrue(ArrayUtil.contains("a", new String[] { "x", "a" }));
    assertFalse(ArrayUtil.contains(null, new String[] { "a" }));
    assertTrue(ArrayUtil.contains('c', new char[] { 'a', 'c' }));
  }

  @Test
  public void testShuffleIsPermutation() {
    int[] array = new int[] { 1, 2, 3, 4, 5 };
    ArrayUtil.shuffle(array);
    assertEquals(15, ArrayUtil.sum(array));
  }

  // ---- FileUtil ----

  @Test
  public void testGetFileType() {
    assertEquals("pdf", FileUtil.getFileType("application/pdf"));
    assertEquals("pdf", FileUtil.getFileType("application/x-unknown-application-pdf"));
    assertEquals("image", FileUtil.getFileType("image/png"));
    assertEquals("text", FileUtil.getFileType("text/plain"));
    assertEquals("file", FileUtil.getFileType("weird/mime"));
    assertEquals("file", FileUtil.getFileType(""));
    assertEquals("file", FileUtil.getFileType(null));
  }

  // ---- CharacterUtil ----

  @Test
  public void testIsInArray() {
    assertTrue(CharacterUtil.isInArray('.', new char[] { '.', '-' }));
    assertFalse(CharacterUtil.isInArray('x', new char[] { '.', '-' }));
  }

  // ---- SimpleTimer ----

  @Test
  public void testSimpleTimer() throws Exception {
    SimpleTimer timer = new SimpleTimer();
    timer.stop();
    assertTrue(timer.elapsedMillis() >= 0);
    assertTrue(timer.elapsedSeconds() >= 0);
  }

  // ---- HttpUtil (pure-string methods) ----

  @Test
  public void testCleanUrl() {
    assertEquals("http://x.y/z?a=1", HttpUtil.cleanUrl("http://x.y/z?a=1"));
    assertEquals("http://x.y/z", HttpUtil.cleanUrl("http://x.y/<z\">"));
  }

  @Test
  public void testAddParameterToUrl() {
    assertEquals("http://x.y/z?b=2", HttpUtil.addParameterToUrl("http://x.y/z", "b", "2", null, false));
    assertEquals("http://x.y/z?a=1&b=2", HttpUtil.addParameterToUrl("http://x.y/z?a=1", "b", "2", null, false));
    assertEquals("http://x.y/z?a=1", HttpUtil.removeParameterFromUrl("http://x.y/z?a=1&b=2", "b", null, false));
  }
}
