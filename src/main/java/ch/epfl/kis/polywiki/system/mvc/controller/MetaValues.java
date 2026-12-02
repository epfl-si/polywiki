/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.system.mvc.controller;

import ch.epfl.kis.polywiki.datastore.Sort;
import ch.epfl.kis.polywiki.system.mvc.Route;

/**
 * The controller metadata, as code: the immutable values that the woven
 * <code>@ControllerMeta</code> annotation used to carry, built from a
 * {@link Route} at registration time.
 *
 * <p>Instances are registered per controller class by PolywikiRoutes and read
 * back through {@link Controller#meta()}. {@link #defaults()} answers for the
 * controllers that have no route (the 404/500 fallbacks); it mirrors the
 * former annotation member defaults exactly. {@link #sort()} is the former
 * annotation default as a typed {@link Sort}: the route registry never carried
 * a sort column, the list controllers expose their sort through
 * {@code getSortDefault()} overrides.</p>
 */
public final class MetaValues {

  private static final Sort SORT_DEFAULT = Sort.desc("created");

  private final String _template;
  private final String _menu;
  private final String _viewBase;
  private final Class<?> _objectClass;
  private final String _objectType;
  private final String _path;
  private final String _perm;
  private final Class<?> _validator;
  private final Class<?> _service;
  private final String _title;
  private final String _success;
  private final String[] _navigation;
  private final String _quota;
  private final boolean _tokenCheck;
  private final boolean _useMultipleTokens;
  private final int _mobileSupport;
  private final boolean _hasPreview;

  private MetaValues(String template, String menu, String viewBase, Class<?> objectClass,
      String objectType, String path, String perm, Class<?> validator, Class<?> service,
      String title, String success, String[] navigation, String quota, boolean tokenCheck,
      boolean useMultipleTokens, int mobileSupport, boolean hasPreview) {
    _template = template;
    _menu = menu;
    _viewBase = viewBase;
    _objectClass = objectClass;
    _objectType = objectType;
    _path = path;
    _perm = perm;
    _validator = validator;
    _service = service;
    _title = title;
    _success = success;
    _navigation = navigation;
    _quota = quota;
    _tokenCheck = tokenCheck;
    _useMultipleTokens = useMultipleTokens;
    _mobileSupport = mobileSupport;
    _hasPreview = hasPreview;
  }

  /** The metadata of one route (null Class members fall back to the annotation defaults). */
  public static MetaValues of(Route route) {
    return new MetaValues(
        route.template(),
        route.menu(),
        route.viewBase(),
        route.objectClass() != null ? route.objectClass() : Object.class,
        route.objectType(),
        route.path(),
        route.perm(),
        route.validator() != null ? route.validator() : Object.class,
        route.service() != null ? route.service() : Object.class,
        route.title(),
        route.success(),
        route.navigation(),
        route.quota(),
        route.tokenCheck(),
        route.useMultipleTokens(),
        route.mobileSupport(),
        route.hasPreview());
  }

  /** The pure annotation defaults, for the controllers that have no route. */
  public static MetaValues defaults() {
    return new MetaValues("main", "main", "", Object.class, "", "", "", Object.class, Object.class,
        "", "", new String[] { "" }, "", true, false, 0, false);
  }

  public String template() {
    return _template;
  }

  public String menu() {
    return _menu;
  }

  public String viewBase() {
    return _viewBase;
  }

  public Class<?> objectClass() {
    return _objectClass;
  }

  public String objectType() {
    return _objectType;
  }

  /** The default sort of the list controllers, as a typed {@link Sort}. */
  public Sort sort() {
    return SORT_DEFAULT;
  }

  public String path() {
    return _path;
  }

  public String perm() {
    return _perm;
  }

  public Class<?> validator() {
    return _validator;
  }

  public Class<?> service() {
    return _service;
  }

  public String title() {
    return _title;
  }

  public String success() {
    return _success;
  }

  public String[] navigation() {
    return _navigation;
  }

  public String quota() {
    return _quota;
  }

  public boolean tokenCheck() {
    return _tokenCheck;
  }

  public boolean useMultipleTokens() {
    return _useMultipleTokens;
  }

  public int mobileSupport() {
    return _mobileSupport;
  }

  public boolean hasPreview() {
    return _hasPreview;
  }
}
