/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.util;

import java.util.HashMap;
import java.util.Map;

import jakarta.validation.ConstraintViolationException;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for the query-parameter extraction/validation facade. Instantiating
 * the validator also proves the Hibernate Validator + expressly (EL) wiring
 * bootstraps inside this webapp's dependency set.
 */
public class ParamsTest {

  /** Form bean as used by the phase 1 controller rebase. */
  public static class WikiForm {
    @NotBlank
    @Pattern(regexp = "[a-zA-Z0-9][a-zA-Z0-9.-]*")
    @Size(max = 80)
    private final String name;

    @Min(0)
    @Max(2)
    private final int access;

    public WikiForm(String name, int access) {
      this.name = name;
      this.access = access;
    }
  }

  private static Map<String, String[]> params(String name, String value) {
    Map<String, String[]> parameters = new HashMap<String, String[]>();
    parameters.put(name, new String[] { value });
    return parameters;
  }

  @Test
  public void testAlphanumericDropsOutsideCharset() {
    StubRequest request = new StubRequest(params("wikiName", "Heig-vd!?"));
    assertEquals("Heig-vd", Params.getAlphanumeric(request, "wikiName", ".-"));
  }

  @Test
  public void testAlphanumericDefaultCharset() {
    StubRequest request = new StubRequest(params("name", "  ab-cd ef12!! "));
    assertEquals("abcdef12", Params.getAlphanumeric(request, "name"));
  }

  @Test
  public void testAlphanumericMaxLength() {
    StubRequest request = new StubRequest(params("name", "abcdefghij"));
    assertEquals("abcde", Params.getAlphanumeric(request, "name", 5));
  }

  @Test
  public void testAlphaNumericNullParameter() {
    StubRequest request = new StubRequest(new HashMap<String, String[]>());
    assertNull(Params.getAlphanumeric(request, "missing", ".-"));
    assertNull(Params.getAlpha(request, "missing"));
    assertNull(Params.getEmail(request, "missing"));
    assertTrue(Params.isNull(request, "missing"));
  }

  @Test
  public void testGetIntIsLenient() {
    assertEquals(12, Params.getInt(StubRequest.of("id", "12ab"), "id", 7));
    assertEquals(7, Params.getInt(StubRequest.of("id", "abc"), "id", 7));
    assertEquals(7, Params.getInt(StubRequest.of("id", ""), "id", 7));
    // getInt(name) == getInt(name, 0), which lenient-parses: "12" -> 12
    assertEquals(12, Params.getInt(StubRequest.of("id", "12"), "id"));
  }

  @Test
  public void testGetLongIsStrict() {
    assertEquals(42L, Params.getLong(StubRequest.of("id", "42"), "id", 1L));
    assertEquals(1L, Params.getLong(StubRequest.of("id", "4x2"), "id", 1L));
    assertEquals(1L, Params.getLong(StubRequest.of("id", ""), "id", 1L));
  }

  @Test
  public void testGetBooleanAndCheckbox() {
    assertTrue(Params.getBoolean(StubRequest.of("b", "true"), "b"));
    // upstream uses Boolean.parseBoolean, which is case-insensitive
    assertTrue(Params.getBoolean(StubRequest.of("b", "TRUE"), "b"));
    assertFalse(Params.getBoolean(StubRequest.of("b", "1"), "b"));
    assertTrue(Params.getCheckbox(StubRequest.of("c", "on"), "c"));
    assertFalse(Params.getCheckbox(StubRequest.of("c", "checked"), "c"));
    assertFalse(Params.getCheckbox(StubRequest.of("c", ""), "c"));
  }

  @Test
  public void testGetAndGetEscaped() {
    StubRequest request = StubRequest.of("html", "<b>a & b</b>");
    assertEquals("<b>a & b</b>", Params.get(request, "html"));
    assertEquals("&lt;b&gt;a &amp; b&lt;/b&gt;", Params.getEscaped(request, "html"));
    assertEquals("default", Params.get(new StubRequest(params("x", "   ")), "x", "default"));
  }

  @Test
  public void testGetIntsAndGetLongs() {
    Map<String, String[]> multiple = new HashMap<String, String[]>();
    multiple.put("ids", new String[] { "3", "1", "2" });
    assertArrayEquals(new int[] { 3, 1, 2 }, Params.getInts(new StubRequest(multiple), "ids"));
    assertArrayEquals(new long[] { 3, 1, 2 }, Params.getLongs(new StubRequest(multiple), "ids"));
    assertNull(Params.getInts(StubRequest.of("ids", "3x"), "ids"));
  }

  @Test
  public void testGetEmailAndGetUrl() {
    assertEquals("a.b@epfl.ch", Params.getEmail(StubRequest.of("e", "a.b'@epfl.ch!"), "e"));
    assertEquals("https://epfl.ch/a?b=1&xy", Params.getUrl(StubRequest.of("u", "https://epfl.ch/a?b=1&x'y"), "u"));
  }

  @Test
  public void testValidFormPasses() {
    WikiForm form = new WikiForm("test-wiki.public", 1);
    assertTrue(Params.isValid(form));
    assertEquals(form, Params.validated(form));
    assertNull(Params.firstMessage(form));
  }

  @Test
  public void testInvalidFormIsRejected() {
    WikiForm form = new WikiForm("!bad", 9);
    assertFalse(Params.isValid(form));
    assertEquals(2, Params.validate(form).size());
    try {
      Params.validated(form);
      fail("expected ConstraintViolationException");
    }
    catch (ConstraintViolationException e) {
      assertEquals(2, e.getConstraintViolations().size());
    }
    assertNotNull(Params.firstMessage(form));
  }
}
