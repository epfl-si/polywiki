/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.system;

import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.Locale;
import java.util.MissingResourceException;

/**
 * The localized message reader over the bundles registered by
 * {@link ApplicationResources#addLocale}: a missing key renders as the key
 * itself. Phase 6 of the Appilis ejection: faithful port of
 * com.appilis.core.system.Message.
 */
public abstract class Message {

  public static String get(String key, String locale) {
    return get(key, new Locale(locale));
  }

  public static String get(String key, Locale locale) {
    try {
      return ApplicationResources.findBestResourceBundle(locale).getString(key);
    }
    catch (MissingResourceException e) {
      return key;
    }
  }

  public static String[] getStringArray(String key, Locale locale) {
    String value;
    ArrayList<String> values = new ArrayList<String>();
    int i = 1;
    while (!(value = get(key + "." + i, locale)).equals(key + "." + i)) {
      values.add(value);
      i++;
    }
    return values.toArray(new String[values.size()]);
  }

  public static char getChar(String key, Locale locale) {
    return get(key, locale).charAt(0);
  }

  public static char[] getCharArray(String key, Locale locale) {
    String[] stringArray = getStringArray(key, locale);
    char[] charArray = new char[stringArray.length];
    for (int i = 0; i < stringArray.length; i++) {
      charArray[i] = stringArray[i].charAt(0);
    }
    return charArray;
  }

  public static String format(String key, Locale locale, Object argument) {
    try {
      String message = ApplicationResources.findBestResourceBundle(locale).getString(key);
      Object[] args = new Object[] { argument };
      return MessageFormat.format(message, args);
    }
    catch (MissingResourceException e) {
      return key;
    }
  }

  public static String format(String key, String locale, Object argument) {
    try {
      String message = ApplicationResources.findBestResourceBundle(new Locale(locale)).getString(key);
      Object[] args = new Object[] { argument };
      return MessageFormat.format(message, args);
    }
    catch (MissingResourceException e) {
      return key;
    }
  }

  public static String format(String key, Locale locale, Object firstArgument, Object secondArgument) {
    try {
      String message = ApplicationResources.findBestResourceBundle(locale).getString(key);
      Object[] args = new Object[] { firstArgument, secondArgument };
      return MessageFormat.format(message, args);
    }
    catch (MissingResourceException e) {
      return key;
    }
  }

  public static String format(String key, Locale locale, Object firstArgument, Object secondArgument, Object thirdArgument) {
    try {
      String message = ApplicationResources.findBestResourceBundle(locale).getString(key);
      Object[] args = new Object[] { firstArgument, secondArgument, thirdArgument };
      return MessageFormat.format(message, args);
    }
    catch (MissingResourceException e) {
      return key;
    }
  }

  public static String format(String key, Locale locale, Object firstArgument, Object secondArgument, Object thirdArgument, Object fourthArgument) {
    try {
      String message = ApplicationResources.findBestResourceBundle(locale).getString(key);
      Object[] args = new Object[] { firstArgument, secondArgument, thirdArgument, fourthArgument };
      return MessageFormat.format(message, args);
    }
    catch (MissingResourceException e) {
      return key;
    }
  }

  public static String format(String key, Locale locale, Object[] arguments) {
    try {
      String message = ApplicationResources.findBestResourceBundle(locale).getString(key);
      return MessageFormat.format(message, arguments);
    }
    catch (MissingResourceException e) {
      return key;
    }
  }

  public static String getAttributeValueLabel(String model, String attribute, int valueIndex, Locale locale) {
    return get(model + "." + attribute + ".label." + valueIndex, locale);
  }

  public static String[] getAttributeValueLabels(String model, String attribute, Locale locale) {
    String valueLabel;
    ArrayList<String> result = new ArrayList<String>();
    int i = 1;
    while (!(valueLabel = getAttributeValueLabel(model, attribute, i, locale)).equals(model + "." + attribute + ".label." + i)) {
      result.add(valueLabel);
      if (++i <= 100) {
        continue;
      }
      break;
    }
    return result.toArray(new String[result.size()]);
  }
}
