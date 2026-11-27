/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.system.mvc;

import ch.epfl.kis.polywiki.system.mvc.controller.Controller;

import java.util.regex.Pattern;

/**
 * One route: a controller class with its dispatch metadata, as code. The
 * former routes.tsv rows were transcribed onto the controllers as Spring
 * <code>@Controller</code>/<code>@RequestMapping</code> annotations and
 * getDefault*() hooks.
 *
 * <p>Defaults mirror com.appilis.core.mvc.controller.ControllerMeta exactly.</p>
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

  /**
   * Build the route of one controller: the declared path comes from its
   * <code>@RequestMapping</code> (null for the CRUD controllers that derive it
   * through <code>getDefaultPath()</code>), the rest from the getDefault*()
   * hooks, read on the probe instance PolywikiRoutes instantiated AFTER
   * registering the static metadata (the hooks read getObjectType()).
   */
  public static Route fromController(Class<? extends Controller> controller, String declaredPath, Controller probe)
  {
    String path = declaredPath == null ? "" : declaredPath;
    String viewBase = probe.getDefaultViewBase();
    String menu = probe.getDefaultMenu();
    String objectType = probe.getDefaultObjectType();
    String success = probe.getDefaultSuccess();
    String title = probe.getDefaultTitle();
    String[] navigation = probe.getDefaultNavigation();

    return new Route(
        path,
        controller,
        path.startsWith("^") ? Pattern.compile(path) : null,
        viewBase == null ? "" : viewBase,
        menu == null ? "main" : menu,
        "main",
        objectType == null ? "" : objectType,
        success == null ? "" : success,
        title == null ? "" : title,
        "",
        "",
        navigation == null ? new String[] { "" } : navigation,
        probe.getDefaultService(),
        probe.getDefaultValidator(),
        null,
        true,
        probe.getDefaultUseMultipleTokens(),
        false,
        0);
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
