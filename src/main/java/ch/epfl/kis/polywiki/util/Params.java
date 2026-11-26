/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.util;

import java.util.Set;

import jakarta.servlet.ServletRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

import org.apache.commons.lang3.StringEscapeUtils;

/**
 * Query-parameter extraction and validation.
 *
 * <h2>Extraction</h2>
 *
 * The {@code get*} family mirrors the Appilis {@code Controller.getParameter*}
 * methods one-to-one (same semantics, same defaults), with the request passed
 * explicitly instead of being controller state. Phase 1 of the Appilis
 * ejection rebases the controllers onto this facade. Filtering is
 * charset-restricted, as everywhere in this webapp: the {@code getAlpha*},
 * {@code getNumeric*} and {@code getAlphanumeric*} variants drop every
 * character outside [letter/digit + additionalChars] and trim the result
 * (e.g. {@code getAlphanumeric(request, "wikiName", ".-")} accepts
 * {@code "Heig-vd!?"} as {@code "Heig-vd"}).
 *
 * <h2>Validation</h2>
 *
 * Bean validation is Jakarta Bean Validation 3.0 with the Hibernate Validator
 * reference implementation (org.hibernate.validator:hibernate-validator, with
 * org.glassfish.expressly:expressly providing the EL implementation required
 * for message interpolation). It validates annotated form objects:
 *
 * <pre>
 * public class WikiForm {
 *   &#64;NotBlank
 *   &#64;Pattern(regexp = "[a-zA-Z0-9][a-zA-Z0-9.-]*")
 *   &#64;Size(max = 80)
 *   private String name;
 *
 *   &#64;NotNull &#64;Min(0)
 *   private Integer access;
 * }
 *
 * WikiForm form = new WikiForm(Params.getAlphanumeric(request, "name", ".-"), Params.getInt(request, "access", 0));
 * Params.validated(form); // throws ConstraintViolationException when invalid
 * </pre>
 *
 * Note: {@link #getEscaped} HTML-escapes with commons-lang3
 * ({@code escapeHtml4}); the Appilis controller uses the EOL commons-lang 2.6
 * equivalent. New code should prefer validating/annotating and rendering
 * escaped values through the JSTL {@code c:out} instead of pre-escaping.
 */
public class Params {

  /** Holder for the lazily-created, thread-safe ValidatorFactory. */
  private static class ValidatorFactoryHolder {
    static final ValidatorFactory INSTANCE = Validation.buildDefaultValidatorFactory();
  }

  private Params() {
  }

  // -------------------------------------------------------------------------
  // Extraction (mirrors the Appilis Controller.getParameter* family)
  // -------------------------------------------------------------------------

  /** Raw, unfiltered parameter value (upstream: getUnsafeParameter). */
  public static String get(ServletRequest request, String name) {
    return request.getParameter(name);
  }

  /** Parameter value, or {@code defaultValue} when null or blank. */
  public static String get(ServletRequest request, String name, String defaultValue) {
    return HttpUtil.getParameter(request, name, defaultValue);
  }

  /** HTML-escaped parameter value (null-safe; upstream: getEscapedParameter). */
  public static String getEscaped(ServletRequest request, String name) {
    return StringEscapeUtils.escapeHtml4(request.getParameter(name));
  }

  /** Boolean.parseBoolean of the raw parameter (anything but "true" is false). */
  public static boolean getBoolean(ServletRequest request, String name) {
    return Boolean.parseBoolean(request.getParameter(name));
  }

  /** True when the parameter is present with value "on" (HTML checkbox). */
  public static boolean getCheckbox(ServletRequest request, String name) {
    String value = request.getParameter(name);
    return value != null && value.toLowerCase().equals("on");
  }

  /** Lenient int: digits extracted from the value ("12ab" -> 12), else 0. */
  public static int getInt(ServletRequest request, String name) {
    return getInt(request, name, 0);
  }

  /** Lenient int: digits extracted from the value ("12ab" -> 12), else default. */
  public static int getInt(ServletRequest request, String name, int defaultValue) {
    return NumberUtil.parseIntLenient(request.getParameter(name), defaultValue);
  }

  /** Strict long: parsed or 0 when null/blank/invalid. */
  public static long getLong(ServletRequest request, String name) {
    return getLong(request, name, 0L);
  }

  /** Strict long: parsed or defaultValue when null/blank/invalid. */
  public static long getLong(ServletRequest request, String name, long defaultValue) {
    return NumberUtil.parseLong(request.getParameter(name), defaultValue);
  }

  /** int[] of the parameter values, or null when absent/unparseable. */
  public static int[] getInts(ServletRequest request, String name) {
    String[] strings = request.getParameterValues(name);
    if (strings == null || strings.length < 1) {
      return null;
    }
    try {
      int[] ints = new int[strings.length];
      for (int i = 0; i < strings.length; ++i) {
        ints[i] = Integer.parseInt(strings[i]);
      }
      return ints;
    }
    catch (Exception e) {
      return null;
    }
  }

  /** long[] of the parameter values, or null when absent/unparseable. */
  public static long[] getLongs(ServletRequest request, String name) {
    String[] strings = request.getParameterValues(name);
    if (strings == null || strings.length < 1) {
      return null;
    }
    try {
      long[] longs = new long[strings.length];
      for (int i = 0; i < strings.length; ++i) {
        longs[i] = Long.parseLong(strings[i]);
      }
      return longs;
    }
    catch (Exception e) {
      return null;
    }
  }

  /** Letters only (upstream: getAlphaParameter). */
  public static String getAlpha(ServletRequest request, String name) {
    return StringUtil.alpha(request.getParameter(name), null);
  }

  /** Letters + additionalChars. */
  public static String getAlpha(ServletRequest request, String name, String additionalChars) {
    return StringUtil.alpha(request.getParameter(name), additionalChars);
  }

  /** Letters + additionalChars, value truncated to maxLength first. */
  public static String getAlpha(ServletRequest request, String name, String additionalChars, int maxLength) {
    return StringUtil.alpha(request.getParameter(name), additionalChars, maxLength);
  }

  /** Digits only (upstream: getNumericParameter). */
  public static String getNumeric(ServletRequest request, String name) {
    return StringUtil.numeric(request.getParameter(name), null);
  }

  /** Digits + additionalChars. */
  public static String getNumeric(ServletRequest request, String name, String additionalChars) {
    return StringUtil.numeric(request.getParameter(name), additionalChars);
  }

  /** Letters and digits only. */
  public static String getAlphanumeric(ServletRequest request, String name) {
    return StringUtil.alphanumeric(request.getParameter(name), null);
  }

  /** Letters and digits only, value truncated to maxLength first. */
  public static String getAlphanumeric(ServletRequest request, String name, int maxLength) {
    return StringUtil.alphanumeric(request.getParameter(name), null, maxLength);
  }

  /** Letters, digits + additionalChars (the charset-restricted workhorse). */
  public static String getAlphanumeric(ServletRequest request, String name, String additionalChars) {
    return StringUtil.alphanumeric(request.getParameter(name), additionalChars);
  }

  /** Letters, digits + additionalChars, value truncated to maxLength first. */
  public static String getAlphanumeric(ServletRequest request, String name, String additionalChars, int maxLength) {
    return StringUtil.alphanumeric(request.getParameter(name), additionalChars, maxLength);
  }

  /** Letters, digits and "@.-_" (upstream: getEmailParameter). */
  public static String getEmail(ServletRequest request, String name) {
    return StringUtil.email(request.getParameter(name));
  }

  /** Letters, digits and ":/?%&=_-." (upstream: getUrlParameter). */
  public static String getUrl(ServletRequest request, String name) {
    return StringUtil.url(request.getParameter(name));
  }

  /** True when the parameter is absent (upstream: isParamaterNull, typo fixed). */
  public static boolean isNull(ServletRequest request, String name) {
    return request.getParameter(name) == null;
  }

  // -------------------------------------------------------------------------
  // Validation (Jakarta Bean Validation / Hibernate Validator)
  // -------------------------------------------------------------------------

  /** The shared, thread-safe Jakarta Bean Validation validator. */
  public static Validator validator() {
    return ValidatorFactoryHolder.INSTANCE.getValidator();
  }

  /** All constraint violations of the given bean (empty when valid). */
  public static <T> Set<ConstraintViolation<T>> validate(T bean) {
    return validator().validate(bean);
  }

  /** True when the bean satisfies every constraint. */
  public static <T> boolean isValid(T bean) {
    return validator().validate(bean).isEmpty();
  }

  /**
   * Validates the bean and throws a {@link ConstraintViolationException}
   * carrying the violations when it is invalid; returns the bean otherwise.
   */
  public static <T> T validated(T bean) {
    Set<ConstraintViolation<T>> violations = validator().validate(bean);
    if (!violations.isEmpty()) {
      throw new ConstraintViolationException(violations);
    }
    return bean;
  }

  /** First violation message of the bean, or null when valid. */
  public static <T> String firstMessage(T bean) {
    Set<ConstraintViolation<T>> violations = validator().validate(bean);
    if (violations.isEmpty()) {
      return null;
    }
    return violations.iterator().next().getMessage();
  }
}
