/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.system;

import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.Properties;

/**
 * The static configuration reader over the properties loaded by
 * {@link ApplicationInitializer}: the snapshot is taken once at
 * class-initialization, so the initializer must have run first. Phase 6 of
 * the Appilis ejection: faithful port of com.appilis.core.system.Config.
 */
public abstract class Config {

  private static final Properties _properties = ApplicationResources.getProperties();

  public static String get(String key) {
    return _properties.getProperty(key);
  }

  public static String format(String key, Object argument) {
    Object[] args = new Object[] { argument };
    return MessageFormat.format(_properties.getProperty(key), args);
  }

  public static String format(String key, Object firstArgument, Object secondArgument) {
    Object[] args = new Object[] { firstArgument, secondArgument };
    return MessageFormat.format(_properties.getProperty(key), args);
  }

  public static String format(String key, Object firstArgument, Object secondArgument, Object thirdArgument) {
    Object[] args = new Object[] { firstArgument, secondArgument, thirdArgument };
    return MessageFormat.format(_properties.getProperty(key), args);
  }

  public static String format(String key, Object firstArgument, Object secondArgument, Object thirdArgument, Object fourthArgument) {
    Object[] args = new Object[] { firstArgument, secondArgument, thirdArgument, fourthArgument };
    return MessageFormat.format(_properties.getProperty(key), args);
  }

  public static String[] getStringArray(String key) {
    int i = 1;
    String value = null;
    ArrayList<String> values = new ArrayList<String>();
    while ((value = get(key + "." + i)) != null) {
      values.add(value);
      i++;
    }
    return values.toArray(new String[values.size()]);
  }

  public static char[] getCharArray(String key) {
    String[] stringArray = getStringArray(key);
    char[] charArray = new char[stringArray.length];
    for (int i = 0; i < stringArray.length; i++) {
      charArray[i] = stringArray[i].charAt(0);
    }
    return charArray;
  }

  public static boolean getBoolean(String key) {
    return Boolean.valueOf(_properties.getProperty(key));
  }

  public static int getInt(String key) {
    return Integer.parseInt(_properties.getProperty(key));
  }

  public static Integer getInteger(String key) {
    return Integer.valueOf(_properties.getProperty(key));
  }

  public static char getChar(String key) {
    return get(key).charAt(0);
  }

  public static Properties getProperties() {
    return _properties;
  }
}
