/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.validator;

import ch.epfl.kis.polywiki.model.Attribute;
import ch.epfl.kis.polywiki.service.AnnotationService;
import ch.epfl.kis.polywiki.service.BaseFormatter;
import ch.epfl.kis.polywiki.service.CaptchaService;
import ch.epfl.kis.polywiki.system.Message;
import ch.epfl.kis.polywiki.util.ArrayUtil;
import ch.epfl.kis.polywiki.util.Check;
import ch.epfl.kis.polywiki.util.NumberUtil;
import ch.epfl.kis.polywiki.util.StringUtil;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

import org.apache.commons.beanutils.BeanUtils;

/**
 * Base class of the form validators: attribute-driven checks driven by the
 * {@link Attribute} metadata, collected errors and populated values. The
 * one-argument minLength() delegates to maxLength() exactly like the jar -
 * a quirk kept for behavioral identity (the two-argument overload is the
 * correct one and is what @Attribute minLength uses). Phase 8 of the
 * Appilis ejection: faithful port of com.appilis.core.validator.Validator.
 */
public abstract class Validator {

  public static final int MODE_INSERT = 0;
  public static final int MODE_UPDATE = 1;
  public static final int MODE_ADMIN_INSERT = 2;
  public static final int MODE_ADMIN_UPDATE = 3;

  protected int _mode;
  protected Object _object;
  protected Map<String, String> _errors = new HashMap<String, String>();
  protected Map<String, Object> _values = new HashMap<String, Object>();
  protected Map<String, Object> _attributes = new HashMap<String, Object>();
  protected Set<String> _validatedAttributes = new TreeSet<String>();
  protected Locale _locale;
  private String _validatingAttribute;
  private boolean _validatingAttributeRequired;

  public Validator(Object object, Map<String, Object> values, int mode, Locale locale) {
    _object = object;
    _values = values;
    _mode = mode;
    _locale = locale;
  }

  public Validator(Object object, Map<String, Object> values, Locale locale) {
    _object = object;
    _values = values;
    _locale = locale;
  }

  public final void validate() {
    if (getErrors().size() == 0 && _object != null) {
      populateObject();
    }
  }

  protected final void captcha() {
    CaptchaService.validate(this);
  }

  private void populateObject() {
    try {
      HashMap<String, Object> validatedValues = new HashMap<String, Object>();
      for (String attribute : _validatedAttributes) {
        Object value = getValue(attribute);
        if (value != null && value instanceof String) {
          value = ((String)value).trim();
        }
        validatedValues.put(attribute, value);
      }
      BeanUtils.populate(_object, validatedValues);
    }
    catch (Exception e) {
      throw new RuntimeException(e);
    }
  }

  public final Map getErrors() {
    return _errors;
  }

  public final String getError(String key) {
    return _errors.get(key);
  }

  public final Object getValue(String key) {
    return _values.get(key);
  }

  public final Object getAttribute(String key) {
    return _attributes.get(key);
  }

  public final int getValueAsInt(String key) {
    Object value = _values.get(key);
    if (value == null) {
      return 0;
    }
    return NumberUtil.parseInt(value.toString(), 0);
  }

  public final long getValueAsLong(String key) {
    Object value = _values.get(key);
    if (value == null) {
      return 0L;
    }
    return NumberUtil.parseLong(value.toString(), 0L);
  }

  public final double getValueAsDouble(String key) {
    Object value = _values.get(key);
    if (value == null) {
      return 0.0;
    }
    char[] decimalSeparators = Message.getCharArray("appilis.price.decimalSeparator.allowed", _locale);
    return NumberUtil.parseDoubleLenient(value.toString(), decimalSeparators, 0.0);
  }

  public final String getValueAsString(String key) {
    Object value = _values.get(key);
    if (value == null) {
      return null;
    }
    return value.toString();
  }

  public final boolean getValueAsBoolean(String key) {
    Object value = _values.get(key);
    return value != null && Boolean.parseBoolean(value.toString());
  }

  public final void setValue(Object value) {
    _values.put(_validatingAttribute, value);
  }

  public final void setAttribute(String name, Object value) {
    _attributes.put(name, value);
  }

  public final void setValue(String attribute, Object value) {
    _values.put(attribute, value);
  }

  public final void setError(String attribute, String error) {
    String message = Message.get(error, _locale);
    _errors.put(attribute, message);
  }

  public final String setError(String attribute, String error, Object arg0) {
    String message = Message.format(error, _locale, arg0);
    _errors.put(attribute, message);
    return message;
  }

  public final String setError(String attribute, String error, Object[] args) {
    String message = Message.format(error, _locale, args);
    _errors.put(attribute, message);
    return message;
  }

  protected final String trim() {
    String value = getValidatingValue();
    if (value != null) {
      _values.put(_validatingAttribute, value.trim());
    }
    return value;
  }

  protected final String removeHtmlTags() {
    String value = StringUtil.removeHtmlTags(getValidatingValue());
    _values.put(_validatingAttribute, value);
    return value;
  }

  protected final String clean() {
    String value = StringUtil.clean(getValidatingValue());
    _values.put(_validatingAttribute, value);
    return value;
  }

  protected final void removeWhitespace() {
    _values.put(_validatingAttribute, StringUtil.removeWhitespace(getValidatingValue()));
  }

  protected final String lowerCase() {
    String value = getValidatingValue();
    if (value == null) {
      return null;
    }
    value = value.toLowerCase();
    _values.put(_validatingAttribute, value);
    return value;
  }

  public final Map getValues() {
    return _values;
  }

  public final Object getObject() {
    return _object;
  }

  public final boolean hasErrors() {
    return _errors.size() > 0;
  }

  public boolean isInsertMode() {
    return _mode == 0 || _mode == 2;
  }

  public boolean isAdminInsertMode() {
    return _mode == 2;
  }

  public boolean isUpdateMode() {
    return _mode == 1 || _mode == 3;
  }

  public boolean isAdminUpdateMode() {
    return _mode == 3;
  }

  public boolean isAdminMode() {
    return _mode == 2 || _mode == 3;
  }

  public final String error(String errorKey) {
    String message = Message.get(errorKey, _locale);
    _errors.put(_validatingAttribute, message);
    return message;
  }

  public final String error(String errorKey, Object arg0) {
    String message = Message.format(errorKey, _locale, arg0);
    _errors.put(_validatingAttribute, message);
    return message;
  }

  public final String error(String errorKey, Object arg0, Object arg1) {
    Object[] args = new Object[] {arg0, arg1};
    String message = Message.format(errorKey, _locale, args);
    _errors.put(_validatingAttribute, Message.format(errorKey, _locale, args));
    return message;
  }

  protected final void attribute(String attribute) {
    attribute(_object.getClass(), attribute);
  }

  protected final void attribute(Class klass, String attribute) {
    Attribute meta = AnnotationService.getAttribute(klass, attribute);
    boolean required = meta.required();
    int minLength = meta.minLength();
    int maxLength = meta.maxLength();
    int maxCaps = meta.maxCaps();
    int minWords = meta.minWords();
    _validatedAttributes.add(attribute);
    _validatingAttribute = attribute;
    _validatingAttributeRequired = required;
    trim();
    if (meta.uppercaseFirstChar()) {
      uppercaseFirstChar();
    }
    if (meta.lowerCase()) {
      lowerCase();
    }
    if (meta.removeHtmlTags()) {
      removeHtmlTags();
    }
    String error = null;
    if (required) {
      error = required(meta.requiredError());
    }
    if (error != null) {
      return;
    }
    switch (meta.type()) {
      case 3: {
        alpha();
        break;
      }
      case 4: {
        alphanumeric(meta.additionalChars());
        break;
      }
      case 12: {
        email();
        break;
      }
      case 13: {
        phone();
        break;
      }
      case 5: {
        isInt(meta.intExample());
        intRange(meta.intMinimum(), meta.intMaximum());
        break;
      }
      case 6: {
        intEnum(meta.intEnumKey());
        break;
      }
      case 7: {
        isLong(meta.intExample());
        break;
      }
      case 8: {
        priceDouble(meta.doubleMinimum(), meta.doubleMaximum(), meta.doubleExample());
        break;
      }
      case 2: {
        isBoolean();
        break;
      }
      case 9: {
        allowedValues(meta.allowedValues());
        break;
      }
      case 10: {
        url();
        break;
      }
      case 11: {
        hostname();
      }
    }
    if (meta.clean()) {
      clean();
    }
    if (!Check.isEmpty(meta.startsWith()) && !Check.isEmpty(startsWith(meta.startsWith()))) {
      return;
    }
    if (meta.startsWithLetter() && !Check.isEmpty(startsWithLetter())) {
      return;
    }
    if (meta.startsWithLetterOrDigit() && !Check.isEmpty(startsWithLetterOrDigit(meta.startsWithLetterOrDigitError()))) {
      return;
    }
    if (meta.endsWithLetterOrDigit() && !Check.isEmpty(endsWithLetterOrDigit(meta.endsWithLetterOrDigitError()))) {
      return;
    }
    if (!Check.isEmpty(meta.regexp()) && !Check.isEmpty(regexp(meta.regexp(), meta.regexpError()))) {
      return;
    }
    if (minLength != 0 && maxLength != 0 && !Check.isEmpty(length(minLength, maxLength))) {
      return;
    }
    if (maxLength != 0 && !Check.isEmpty(maxLength(maxLength))) {
      return;
    }
    if (maxCaps != 0 && !Check.isEmpty(maxCaps(maxCaps))) {
      return;
    }
    if (minWords != 0 && !Check.isEmpty(minWords(minWords))) {
      return;
    }
  }

  public final void attribute(String attribute, boolean required) {
    attribute(attribute, required, 0);
  }

  protected final void attribute(String attribute, boolean required, int maxLength) {
    _validatedAttributes.add(attribute);
    _validatingAttribute = attribute;
    _validatingAttributeRequired = required;
    trim();
    removeHtmlTags();
    if (required) {
      required();
    }
    if (maxLength != 0) {
      maxLength(maxLength);
    }
  }

  protected final void attribute(String attribute, boolean required, int minLength, int maxLength) {
    _validatedAttributes.add(attribute);
    _validatingAttribute = attribute;
    trim();
    removeHtmlTags();
    if (required) {
      required();
    }
    length(minLength, maxLength);
  }

  public final boolean isValidatedAttribute(String attribute) {
    return _validatedAttributes.contains(attribute);
  }

  public final String getValidatingValue() {
    return (String)_values.get(_validatingAttribute);
  }

  public final String maxLength(int max) {
    return maxLength(max, null);
  }

  public final String maxLength(int max, String error) {
    if (_errors.get(_validatingAttribute) != null) {
      return _errors.get(_validatingAttribute);
    }
    String value = getValidatingValue();
    if (Check.isEmpty(value)) {
      return null;
    }
    int length = value.length();
    if (length > max) {
      if (Check.isEmpty(error)) {
        error = "error.common.string.tooLong";
      }
      return error(error, length, max);
    }
    return null;
  }

  protected final String minLength(int min) {
    // jar quirk: delegates to maxLength() instead of checking the minimum;
    // kept so the one-argument overload behaves identically.
    return maxLength(min, null);
  }

  public final String minLength(int min, String error) {
    if (_errors.get(_validatingAttribute) != null) {
      return _errors.get(_validatingAttribute);
    }
    String value = getValidatingValue();
    if (Check.isEmpty(value)) {
      return null;
    }
    int length = value.length();
    if (length < min) {
      if (Check.isEmpty(error)) {
        error = "error.common.string.tooShort";
      }
      return error(error, length, min);
    }
    return null;
  }

  public final String mustBeTrue(boolean mustBeTrue, String error) {
    if (_errors.get(_validatingAttribute) != null) {
      return _errors.get(_validatingAttribute);
    }
    String value = getValidatingValue();
    if (Check.isEmpty(value)) {
      return null;
    }
    if (!mustBeTrue) {
      return error(error);
    }
    return null;
  }

  protected final String length(int min, int max) {
    if (_errors.get(_validatingAttribute) != null) {
      return _errors.get(_validatingAttribute);
    }
    String value = getValidatingValue();
    if (Check.isEmpty(value)) {
      return null;
    }
    int length = value.length();
    if (length < min) {
      return error("error.common.string.tooShort", min);
    }
    if (length > max) {
      return error("error.common.string.tooLong", length, max);
    }
    return null;
  }

  protected final String regexp(String regexp, String error) {
    if (_errors.get(_validatingAttribute) != null) {
      return _errors.get(_validatingAttribute);
    }
    String value = getValidatingValue();
    if (Check.isEmpty(value)) {
      return null;
    }
    if (!value.matches(regexp)) {
      if (Check.isEmpty(error)) {
        error = "error.common.string.regexp";
      }
      return error(error);
    }
    return null;
  }

  protected final String minWords(int minWords) {
    if (_errors.get(_validatingAttribute) != null) {
      return _errors.get(_validatingAttribute);
    }
    String value = getValidatingValue();
    if (Check.isEmpty(value)) {
      return null;
    }
    if (!Check.hasEnoughWords(value, minWords)) {
      return error("error.common.string.notEnoughWords", minWords);
    }
    return null;
  }

  protected final String maxCaps(int allowedPercent) {
    if (_errors.get(_validatingAttribute) != null) {
      return _errors.get(_validatingAttribute);
    }
    String value = getValidatingValue();
    if (Check.isEmpty(value)) {
      return null;
    }
    if (Check.hasTooMuchCaps(value, allowedPercent)) {
      return error("error.common.string.tooMuchCaps");
    }
    return null;
  }

  protected final String assertTrue(boolean condition, String errorKey) {
    if (_errors.get(_validatingAttribute) != null) {
      return _errors.get(_validatingAttribute);
    }
    if (!condition) {
      return error(errorKey);
    }
    return null;
  }

  protected final String assertFalse(boolean condition, String errorKey) {
    if (_errors.get(_validatingAttribute) != null) {
      return _errors.get(_validatingAttribute);
    }
    if (condition) {
      return error(errorKey);
    }
    return null;
  }

  protected final String intEnum(String key) {
    if (Check.isEmpty(key)) {
      throw new RuntimeException("You must define intEnumKey for @Attribute " + _validatingAttribute);
    }
    if (_errors.get(_validatingAttribute) != null) {
      return _errors.get(_validatingAttribute);
    }
    String value = getValidatingValue();
    if (Check.isEmpty(value)) {
      return null;
    }
    int intValue = NumberUtil.parseInt(value, -1);
    if (intValue == 0 && _validatingAttributeRequired) {
      return error("error.common.mandatory");
    }
    if (intValue < 0) {
      return error("error.common.invalid");
    }
    String[] array = Message.getStringArray(key, _locale);
    if (array.length == 0) {
      throw new RuntimeException("intEnumKey " + key + " is invalid for @Attribute " + _validatingAttribute);
    }
    if (intValue > array.length) {
      return error("error.common.invalid");
    }
    return null;
  }

  protected final String intRange(int min, int max) {
    if (min == 0 && max == 0) {
      return null;
    }
    if (_errors.get(_validatingAttribute) != null) {
      return _errors.get(_validatingAttribute);
    }
    String value = getValidatingValue();
    if (Check.isEmpty(value)) {
      return null;
    }
    int intValue = NumberUtil.parseInt(value, min - 1);
    if (intValue < min) {
      return error("error.common.int.tooSmall", min);
    }
    if (intValue > max) {
      return error("error.common.int.tooBig", max);
    }
    return null;
  }

  protected final String email() {
    if (_errors.get(_validatingAttribute) != null) {
      return _errors.get(_validatingAttribute);
    }
    String value = getValidatingValue();
    if (Check.isEmpty(value)) {
      return null;
    }
    value = lowerCase();
    if (!Check.isEmail(value)) {
      return error("error.common.string.email");
    }
    return null;
  }

  protected final String phone() {
    if (_errors.get(_validatingAttribute) != null) {
      return _errors.get(_validatingAttribute);
    }
    String value = getValidatingValue();
    if (Check.isEmpty(value)) {
      return null;
    }
    if (!Check.isPhone(value)) {
      return error("error.common.string.phone");
    }
    setValue(StringUtil.phone(value));
    return null;
  }

  protected final String isBoolean() {
    if (_errors.get(_validatingAttribute) != null) {
      return _errors.get(_validatingAttribute);
    }
    String value = getValidatingValue();
    if (Check.isEmpty(value)) {
      return null;
    }
    if ("true".equals(value = StringUtil.alpha(value.toLowerCase(), null))) {
      setValue("true");
    }
    else {
      setValue("false");
    }
    return null;
  }

  protected final String url() {
    if (_errors.get(_validatingAttribute) != null) {
      return _errors.get(_validatingAttribute);
    }
    String value = getValidatingValue();
    if (Check.isEmpty(value)) {
      return null;
    }
    if (!Check.isUrl(value)) {
      return error("error.common.string.url");
    }
    return null;
  }

  protected final String hostname() {
    if (_errors.get(_validatingAttribute) != null) {
      return _errors.get(_validatingAttribute);
    }
    String value = getValidatingValue();
    if (Check.isEmpty(value)) {
      return null;
    }
    value = lowerCase();
    if (value.startsWith("http://")) {
      value = value.substring(7);
    }
    if (value.startsWith("https://")) {
      value = value.substring(8);
    }
    if (value.endsWith("/")) {
      value = StringUtil.removeLastChar(value);
    }
    setValue(value);
    if (!Check.isHostname(value)) {
      return error("error.common.string.hostname");
    }
    return null;
  }

  protected final String startsWithLetter() {
    if (_errors.get(_validatingAttribute) != null) {
      return _errors.get(_validatingAttribute);
    }
    String value = getValidatingValue();
    if (Check.isEmpty(value)) {
      return null;
    }
    if (!Check.startsWithLetter(value)) {
      return error("error.common.string.startsWith.letter");
    }
    return null;
  }

  protected final String startsWithLetterOrDigit() {
    return startsWithLetterOrDigit(null);
  }

  protected final String startsWithLetterOrDigit(String error) {
    if (_errors.get(_validatingAttribute) != null) {
      return _errors.get(_validatingAttribute);
    }
    String value = getValidatingValue();
    if (Check.isEmpty(value)) {
      return null;
    }
    if (!Check.startsWithLetterOrDigit(value)) {
      if (Check.isEmpty(error)) {
        error = "error.common.string.startsWith.letterOrDigit";
      }
      return error(error);
    }
    return null;
  }

  public final boolean attributeHasError() {
    return _errors.containsKey(_validatingAttribute);
  }

  protected final String endsWithLetterOrDigit() {
    return endsWithLetterOrDigit(null);
  }

  protected final String endsWithLetterOrDigit(String error) {
    if (_errors.get(_validatingAttribute) != null) {
      return _errors.get(_validatingAttribute);
    }
    String value = getValidatingValue();
    if (Check.isEmpty(value)) {
      return null;
    }
    if (!Check.endsWithLetterOrDigit(value)) {
      if (Check.isEmpty(error)) {
        error = "error.common.string.endsWith.letterOrDigit";
      }
      return error(error);
    }
    return null;
  }

  protected final String startsWith(String start) {
    if (_errors.get(_validatingAttribute) != null) {
      return _errors.get(_validatingAttribute);
    }
    String value = getValidatingValue();
    if (Check.isEmpty(value)) {
      return null;
    }
    if (!value.startsWith(start)) {
      return error("error.common.string.startsWith", start);
    }
    return null;
  }

  protected final String startsWith(String[] prefixes) {
    if (_errors.get(_validatingAttribute) != null) {
      return _errors.get(_validatingAttribute);
    }
    String value = getValidatingValue();
    if (Check.isEmpty(value)) {
      return null;
    }
    if (!Check.startsWith(value, prefixes)) {
      return error("error.common.string.startsWith." + prefixes.length, prefixes);
    }
    return null;
  }

  protected final String isInt(int example) {
    if (_errors.get(_validatingAttribute) != null) {
      return _errors.get(_validatingAttribute);
    }
    String value = getValidatingValue();
    if (Check.isEmpty(value)) {
      return null;
    }
    if (!Check.isInt(value)) {
      return error("error.common.int", example);
    }
    return null;
  }

  protected final String isLong(int example) {
    if (_errors.get(_validatingAttribute) != null) {
      return _errors.get(_validatingAttribute);
    }
    String value = getValidatingValue();
    if (Check.isEmpty(value)) {
      return null;
    }
    if (!Check.isLong(value)) {
      return error("error.common.int", example);
    }
    return null;
  }

  protected final String allowedValues(String value1, String value2) {
    if (_errors.get(_validatingAttribute) != null) {
      return _errors.get(_validatingAttribute);
    }
    String value = getValidatingValue();
    if (Check.isEmpty(value)) {
      return null;
    }
    if (!value.equals(value1) && !value.equals(value2)) {
      return error("error.common.invalid");
    }
    return null;
  }

  protected final String allowedValues(String[] values) {
    if (_errors.get(_validatingAttribute) != null) {
      return _errors.get(_validatingAttribute);
    }
    String value = getValidatingValue();
    if (Check.isEmpty(value)) {
      return null;
    }
    if (!ArrayUtil.contains(value, values)) {
      return error("error.common.invalid");
    }
    return null;
  }

  protected final String priceDouble(double minimum, double maximum, double example) {
    if (_errors.get(_validatingAttribute) != null) {
      return _errors.get(_validatingAttribute);
    }
    String value = getValidatingValue();
    if (Check.isEmpty(value)) {
      return null;
    }
    char[] decimalSeparators = Message.getCharArray("appilis.price.decimalSeparator.allowed", _locale);
    double valueDouble = NumberUtil.parseDoubleLenient(value, decimalSeparators, -1.0);
    if (_validatingAttributeRequired && valueDouble == 0.0) {
      return error("error.common.mandatory");
    }
    if (valueDouble == -1.0) {
      return error("error.common.price.double.invalid", example);
    }
    if (minimum != 0.0 && valueDouble < minimum) {
      return error("error.common.price.double.minimum", BaseFormatter.price(minimum, _locale));
    }
    if (maximum != 0.0 && valueDouble > maximum) {
      return error("error.common.price.double.maximum", BaseFormatter.price(maximum, _locale));
    }
    setValue(String.valueOf(valueDouble));
    return null;
  }

  protected final String alpha() {
    if (_errors.get(_validatingAttribute) != null) {
      return _errors.get(_validatingAttribute);
    }
    String value = getValidatingValue();
    if (Check.isEmpty(value)) {
      return null;
    }
    if (!Check.isAlpha(value)) {
      return error("error.common.string.alpha");
    }
    return null;
  }

  protected final String is(int intValue) {
    if (_errors.get(_validatingAttribute) != null) {
      return _errors.get(_validatingAttribute);
    }
    String value = getValidatingValue();
    if (Check.isEmpty(value)) {
      return null;
    }
    if (!value.equals(String.valueOf(intValue))) {
      return error("error.common.shouldBe", intValue);
    }
    return null;
  }

  protected final String numeric() {
    if (_errors.get(_validatingAttribute) != null) {
      return _errors.get(_validatingAttribute);
    }
    String value = getValidatingValue();
    if (Check.isEmpty(value)) {
      return null;
    }
    if (!Check.isNumeric(value)) {
      return error("error.common.string.numeric");
    }
    return null;
  }

  protected final String alphanumeric() {
    if (_errors.get(_validatingAttribute) != null) {
      return _errors.get(_validatingAttribute);
    }
    String value = getValidatingValue();
    if (Check.isEmpty(value)) {
      return null;
    }
    if (!Check.isAlphanumeric(value)) {
      return error("error.common.string.alphanumeric");
    }
    return null;
  }

  protected final String alphanumeric(String additionalChars) {
    if (Check.isEmpty(additionalChars)) {
      return alphanumeric();
    }
    if (_errors.get(_validatingAttribute) != null) {
      return _errors.get(_validatingAttribute);
    }
    String value = getValidatingValue();
    if (Check.isEmpty(value)) {
      return null;
    }
    char[] chars = value.toCharArray();
    char[] allowed = additionalChars.toCharArray();
    for (char c : chars) {
      if (Character.isDigit(c) || Character.isLetter(c) || ArrayUtil.contains(c, allowed)) continue;
      return error("error.common.string.illegalChar", Character.valueOf(c));
    }
    return null;
  }

  protected final String urlPart() {
    if (_errors.get(_validatingAttribute) != null) {
      return _errors.get(_validatingAttribute);
    }
    String value = getValidatingValue();
    if (Check.isEmpty(value)) {
      return null;
    }
    if (!Check.startsWithLetterOrDigit(value)) {
      return error("error.common.string.startsWith.letterOrDigit");
    }
    if (!Check.endsWithLetterOrDigit(value)) {
      return error("error.common.string.endsWith.letterOrDigit");
    }
    if (!Check.isAlphanumericAndHyphen(value)) {
      return error("error.common.string.alphanumericAndHyphen");
    }
    return null;
  }

  protected final void uppercaseFirstChar() {
    String value = getValidatingValue();
    if (value == null) {
      return;
    }
    value = StringUtil.upperCaseFirstChar(value);
    _values.put(_validatingAttribute, value);
  }

  public void completeObject() {
  }

  protected final String required() {
    return required(null);
  }

  protected final String required(String error) {
    if (_errors.get(_validatingAttribute) != null) {
      return _errors.get(_validatingAttribute);
    }
    String value = getValidatingValue();
    if (Check.isEmpty(value)) {
      if (Check.isEmpty(error)) {
        error = "error.common.mandatory";
      }
      return error(error);
    }
    return null;
  }
}
