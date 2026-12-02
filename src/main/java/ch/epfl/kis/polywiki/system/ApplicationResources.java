/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.system;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.ResourceBundle;

/**
 * The registry of the application locales, message bundles and configuration
 * properties: the backing store of {@link Config} and {@link Message}.
 * Phase 6 of the Appilis ejection: faithful port of
 * com.appilis.core.system.ApplicationResources, plus the isInitialized()
 * helper used by {@link Init} to self-bootstrap when the tests bring the
 * application up through the jar initializer.
 */
public class ApplicationResources {

  private static ResourceBundle _defaultResourceBundle;
  private static Locale _defaultLocale;
  private static Map<String, ResourceBundle> _resourceBundles;
  private static Map<String, Locale> _localesMap;
  private static List<Locale> _localesList;
  private static String[] _localesNames;
  private static Properties _properties;

  public static ResourceBundle findBestResourceBundle(Locale locale) {
    if (locale == null || _resourceBundles.size() == 1) {
      return _defaultResourceBundle;
    }
    ResourceBundle resource = _resourceBundles.get(locale.toString());
    if (resource != null) {
      return resource;
    }
    resource = _resourceBundles.get(locale.getLanguage());
    if (resource != null) {
      return resource;
    }
    return _defaultResourceBundle;
  }

  public static Locale findBestLocale(Locale locale) {
    if (locale == null || _localesMap.size() == 1) {
      return _defaultLocale;
    }
    Locale found = _localesMap.get(locale.toString());
    if (found != null) {
      return found;
    }
    found = _localesMap.get(locale.getLanguage());
    if (found != null) {
      return found;
    }
    return _defaultLocale;
  }

  public static boolean isLocaleRegistered(String locale) {
    return _localesMap.containsKey(locale);
  }

  public static String[] getLocalesNames() {
    if (_localesNames == null) {
      _localesNames = new String[_localesList.size()];
      int i = 0;
      for (Locale locale : _localesList) {
        _localesNames[i] = locale.toString();
        i++;
      }
    }
    return _localesNames;
  }

  public static void addLocale(Locale locale, boolean isDefault) {
    ResourceBundle bundle = ResourceBundle.getBundle("resources/messages", locale);
    if (isDefault) {
      _defaultResourceBundle = bundle;
      _defaultLocale = locale;
    }
    _resourceBundles.put(locale.toString(), bundle);
    _localesMap.put(locale.toString(), locale);
    _localesList.add(locale);
  }

  public static Locale getDefaultLocale() {
    return _defaultLocale;
  }

  public static boolean isInitialized() {
    return _properties != null;
  }

  public static void setProperties(Properties properties) {
    _properties = properties;
  }

  public static Properties getProperties() {
    if (_properties == null) {
      throw new IllegalStateException("The application properties has not been initialized. See ch.epfl.kis.polywiki.system.ApplicationResources for more informations.");
    }
    return _properties;
  }

  static {
    _resourceBundles = new HashMap<String, ResourceBundle>();
    _localesMap = new HashMap<String, Locale>();
    _localesList = new ArrayList<Locale>();
    _localesNames = null;
  }
}
