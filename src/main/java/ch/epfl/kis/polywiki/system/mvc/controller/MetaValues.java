/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.system.mvc.controller;

import com.appilis.core.mvc.controller.ControllerMeta;
import ch.epfl.kis.polywiki.system.mvc.Route;

import java.lang.annotation.Annotation;

/**
 * The controller metadata, as code: an immutable implementation of the
 * (binary-only) Appilis {@code @ControllerMeta} annotation interface, built
 * from a {@link Route} at registration time instead of an annotation woven
 * into the compiled classes.
 *
 * <p>Instances are registered per controller class by PolywikiRoutes and read
 * back through {@link Controller#meta()}. {@link #defaults()} answers for the
 * controllers that have no route (the 404/500 fallbacks); it mirrors the
 * annotation member defaults exactly. {@link #sort()} is the annotation
 * default: the route registry never carried a sort column, the list controllers
 * expose their sort through {@code getSortDefault()} overrides.</p>
 */
public final class MetaValues implements ControllerMeta {

  private static final String SORT_DEFAULT = "-created";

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

  @Override
  public String template() {
    return _template;
  }

  @Override
  public String menu() {
    return _menu;
  }

  @Override
  public String viewBase() {
    return _viewBase;
  }

  @Override
  public Class<?> objectClass() {
    return _objectClass;
  }

  @Override
  public String objectType() {
    return _objectType;
  }

  @Override
  public String sort() {
    return SORT_DEFAULT;
  }

  @Override
  public String path() {
    return _path;
  }

  @Override
  public String perm() {
    return _perm;
  }

  @Override
  public Class<?> validator() {
    return _validator;
  }

  @Override
  public Class<?> service() {
    return _service;
  }

  @Override
  public String title() {
    return _title;
  }

  @Override
  public String success() {
    return _success;
  }

  @Override
  public String[] navigation() {
    return _navigation;
  }

  @Override
  public String quota() {
    return _quota;
  }

  @Override
  public boolean tokenCheck() {
    return _tokenCheck;
  }

  @Override
  public boolean useMultipleTokens() {
    return _useMultipleTokens;
  }

  @Override
  public int mobileSupport() {
    return _mobileSupport;
  }

  @Override
  public boolean hasPreview() {
    return _hasPreview;
  }

  @Override
  public Class<? extends Annotation> annotationType() {
    return ControllerMeta.class;
  }
}
