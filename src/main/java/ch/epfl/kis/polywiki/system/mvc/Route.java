/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.system.mvc;

import ch.epfl.kis.polywiki.system.mvc.controller.Controller;

import java.util.Map;
import java.util.regex.Pattern;

/**
 * One row of <code>routes.tsv</code>: a controller class with the metadata that
 * used to sit in its <code>@ControllerMeta</code> annotation (removed from the
 * sources; see the MetaWeaver build task for the temporary binary shim).
 *
 * Defaults mirror com.appilis.core.mvc.controller.ControllerMeta exactly.
 */
public final class Route
{
  private final String _path;
  private final Class<? extends Controller> _controller;
  private final Pattern _pattern;
  private final String _viewBase;
  private final String _menu;
  private final String _template;
  private final String _objectType;
  private final String _success;
  private final String _title;
  private final String _perm;
  private final String _quota;
  private final String[] _navigation;
  private final Class<?> _service;
  private final Class<?> _validator;
  private final Class<?> _objectClass;
  private final boolean _tokenCheck;
  private final boolean _useMultipleTokens;
  private final boolean _hasPreview;
  private final int _mobileSupport;

  private Route(String path, Class<? extends Controller> controller, Pattern pattern,
                String viewBase, String menu, String template, String objectType, String success,
                String title, String perm, String quota, String[] navigation,
                Class<?> service, Class<?> validator, Class<?> objectClass,
                boolean tokenCheck, boolean useMultipleTokens, boolean hasPreview, int mobileSupport)
  {
    _path = path;
    _controller = controller;
    _pattern = pattern;
    _viewBase = viewBase;
    _menu = menu;
    _template = template;
    _objectType = objectType;
    _success = success;
    _title = title;
    _perm = perm;
    _quota = quota;
    _navigation = navigation;
    _service = service;
    _validator = validator;
    _objectClass = objectClass;
    _tokenCheck = tokenCheck;
    _useMultipleTokens = useMultipleTokens;
    _hasPreview = hasPreview;
    _mobileSupport = mobileSupport;
  }

  /** A route with pure ControllerMeta defaults (e.g. the 404/500 fallback controllers). */
  public static Route bare(Class<? extends Controller> controller)
  {
    return new Route("", controller, null, "", "main", "main", "", "", "", "", "",
        new String[] { "" }, null, null, null, true, false, false, 0);
  }

  /** Copy of this route with a replaced path (used for context-path handling). */
  public Route withPath(String path)
  {
    return new Route(path, _controller, path.startsWith("^") ? Pattern.compile(path) : null,
        _viewBase, _menu, _template, _objectType, _success, _title, _perm, _quota,
        _navigation, _service, _validator, _objectClass,
        _tokenCheck, _useMultipleTokens, _hasPreview, _mobileSupport);
  }

  /** Build a route from one routes.tsv row (column name -> cell value, TAB split). */
  public static Route fromRow(Map<String, String> row) throws ClassNotFoundException
  {
    String path = value(row, "path", "");
    Class<? extends Controller> controller = loadController(row.get("class"));
    Pattern pattern = path.startsWith("^") ? Pattern.compile(path) : null;
    String[] navigation = value(row, "navigation", "").isEmpty()
        ? new String[] { "" }
        : row.get("navigation").split("\\|", -1);

    return new Route(
        path,
        controller,
        pattern,
        value(row, "viewBase", ""),
        value(row, "menu", "main"),
        value(row, "template", "main"),
        value(row, "objectType", ""),
        value(row, "success", ""),
        value(row, "title", ""),
        value(row, "perm", ""),
        value(row, "quota", ""),
        navigation,
        loadClass(row.get("service")),
        loadClass(row.get("validator")),
        loadClass(row.get("objectClass")),
        parseBoolean(row.get("tokenCheck"), true),
        parseBoolean(row.get("useMultipleTokens"), false),
        parseBoolean(row.get("hasPreview"), false),
        parseInteger(row.get("mobileSupport"), 0));
  }

  /** An empty cell means "not set": fall back to the ControllerMeta default. */
  private static String value(Map<String, String> row, String key, String defaultValue)
  {
    String value = row.get(key);

    return value == null || value.isEmpty() ? defaultValue : value;
  }

  private static Class<? extends Controller> loadController(String fqcn)
  {
    try
    {
      return Class.forName(fqcn).asSubclass(Controller.class);
    }
    catch (ClassNotFoundException e)
    {
      throw new IllegalStateException("routes.tsv refers to an unknown controller " + fqcn, e);
    }
  }

  private static Class<?> loadClass(String fqcn) throws ClassNotFoundException
  {
    if (fqcn == null || fqcn.isEmpty())
    {
      return null;
    }

    return Class.forName(fqcn);
  }

  private static boolean parseBoolean(String value, boolean defaultValue)
  {
    return value == null || value.isEmpty() ? defaultValue : Boolean.parseBoolean(value);
  }

  private static int parseInteger(String value, int defaultValue)
  {
    if (value == null || value.isEmpty())
    {
      return defaultValue;
    }

    try
    {
      return Integer.parseInt(value);
    }
    catch (NumberFormatException e)
    {
      return defaultValue;
    }
  }

  public String path()
  {
    return _path;
  }

  public Class<? extends Controller> controller()
  {
    return _controller;
  }

  public Pattern pattern()
  {
    return _pattern;
  }

  public String viewBase()
  {
    return _viewBase;
  }

  public String menu()
  {
    return _menu;
  }

  public String template()
  {
    return _template;
  }

  public String objectType()
  {
    return _objectType;
  }

  public String success()
  {
    return _success;
  }

  public String title()
  {
    return _title;
  }

  public String perm()
  {
    return _perm;
  }

  public String quota()
  {
    return _quota;
  }

  public String[] navigation()
  {
    return _navigation;
  }

  public Class<?> service()
  {
    return _service;
  }

  public Class<?> validator()
  {
    return _validator;
  }

  public Class<?> objectClass()
  {
    return _objectClass;
  }

  public boolean tokenCheck()
  {
    return _tokenCheck;
  }

  public boolean useMultipleTokens()
  {
    return _useMultipleTokens;
  }

  public boolean hasPreview()
  {
    return _hasPreview;
  }

  public int mobileSupport()
  {
    return _mobileSupport;
  }
}
