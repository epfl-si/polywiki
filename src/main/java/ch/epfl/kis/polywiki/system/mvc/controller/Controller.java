/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.system.mvc.controller;

import java.lang.reflect.Constructor;
import java.security.Principal;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import com.appilis.core.datastore.IDatastoreService;
import ch.epfl.kis.polywiki.model.UserOwnedObject;
import ch.epfl.kis.polywiki.model.BaseUser;
import com.appilis.core.mvc.controller.ControllerMeta;
import com.appilis.core.service.ServiceMeta;
import ch.epfl.kis.polywiki.service.BaseSecurityService;
import ch.epfl.kis.polywiki.service.PermService;
import ch.epfl.kis.polywiki.service.QuotaService;
import com.appilis.core.system.ApplicationResources;
import com.appilis.core.system.Config;
import ch.epfl.kis.polywiki.system.Factory;
import com.appilis.core.system.Message;
import com.appilis.core.validator.Validator;

import org.apache.commons.lang.StringEscapeUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ch.epfl.kis.polywiki.util.Check;
import ch.epfl.kis.polywiki.util.HttpUtil;
import ch.epfl.kis.polywiki.util.JspUtil;
import ch.epfl.kis.polywiki.util.NumberUtil;
import ch.epfl.kis.polywiki.util.StringUtil;
import ch.epfl.kis.polywiki.util.UAgentInfo;

import jakarta.servlet.ServletRequest;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.jsp.PageContext;

/**
 * The webapp's controller base: parameter extraction, view-type machinery,
 * CSRF tokens, flash messages, locale/client-type resolution and the static
 * controller-metadata registry (service, validator, object class, ...).
 *
 * <p>Phase 1 of the Appilis ejection: faithful port of
 * com.appilis.core.mvc.controller.Controller (binary-only
 * libs/appilis-latest.jar), API-identical so the controller hierarchy can be
 * migrated mechanically. Parameter extraction now goes through the polywiki
 * {@link ch.epfl.kis.polywiki.util.Params} back-ends (NumberUtil/StringUtil).
 * Still riding on the jar until later phases: Factory/datastore and the
 * service/role layer (phase 2-3), Config/Message/ApplicationResources
 * (phase 4). The controller metadata is as code: {@link #meta()} reads the
 * {@link ControllerMeta} values registered at boot by PolywikiRoutes from the
 * Spring {@code @Controller} annotations and the getDefault*() hooks.</p>
 */
public abstract class Controller {

  private static final Logger _log = LoggerFactory.getLogger(Controller.class);

  public static final String STATIC_PATH = Config.get("appilis.staticPath");

  public static final int VIEW_TYPE_JSP = 0;
  public static final int VIEW_TYPE_REDIRECT = 1;
  public static final int VIEW_TYPE_SKIP = 2;
  public static final int VIEW_TYPE_PAGE = 3;
  public static final int VIEW_TYPE_HTML = 4;
  public static final int VIEW_TYPE_JSON = 5;
  public static final int VIEW_TYPE_STOP = 6;

  public static final String VIEW_INDEX = "index";
  public static final String VIEW_ERROR = "error";
  public static final String VIEW_SUCCESS = "success";
  public static final String VIEW_CANCEL = "cancel";
  public static final String VIEW_PREVIEW = "preview";
  public static final String VIEW_QUOTA = "quota";

  public static final int MOBILE_SUPPORT_NO_SUPPORT = 0;
  public static final int MOBILE_SUPPORT_SAME_VIEW = 1;
  public static final int MOBILE_SUPPORT_SPECIFIC_VIEW = 2;

  public static final String ATTRIBUTE_VIEW_BASE = "a6ViewBase";
  public static final String ATTRIBUTE_TEMPLATE = "a6Template";
  public static final String ATTRIBUTE_TEMPLATE_NO_OVERRIDE = "a6TemplateNoOverride";
  public static final String ATTRIBUTE_CONTENT = "a6Content";
  public static final String ATTRIBUTE_PATH = "a6Path";
  public static final String ATTRIBUTE_STATIC_PATH = "a6StaticPath";
  public static final String ATTRIBUTE_MENU = "a6Menu";
  public static final String ATTRIBUTE_NAVIGATION = "a6Navigation";
  public static final String ATTRIBUTE_PAGE_TITLE = "a6PageTitle";
  public static final String ATTRIBUTE_PAGE_ID = "a6PageId";
  public static final String ATTRIBUTE_PAGE_DESCRIPTION = "a6PageDescription";
  public static final String ATTRIBUTE_MOBILE_SUPPORT = "a6MobileSupport";
  public static final String ATTRIBUTE_LOCALE = "a6Locale";
  public static final String ATTRIBUTE_CLIENT_TYPE = "a6ClientType";
  public static final String ATTRIBUTE_OBJECT = "a6Object";
  public static final String ATTRIBUTE_OBJECT_CLASS = "a6ObjectClass";
  public static final String ATTRIBUTE_OBJECTS = "a6Objects";
  public static final String ATTRIBUTE_COUNT = "a6Count";
  public static final String ATTRIBUTE_VALIDATOR = "a6Validator";
  public static final String ATTRIBUTE_VALUES = "a6Values";
  public static final String ATTRIBUTE_ERRORS = "a6Errors";
  public static final String ATTRIBUTE_TOKEN_NAME = "a6TokenName";
  public static final String ATTRIBUTE_FLASH_MESSAGE = "a6FlashMessage";
  public static final String ATTRIBUTE_EXCEPTION = "a6Exception";

  public static final String SESSION_ATTRIBUTE_TOKEN = "a6Token";

  public static final String PARAMETER_ID = "id";
  public static final String PARAMETER_VIEW = "view";
  public static final String PARAMETER_ACTION_CONFIRM = "actionConfirm";
  public static final String PARAMETER_ACTION_CANCEL = "actionCancel";
  public static final String PARAMETER_PREVIEW_ACCEPT = "a6PreviewAccept";
  public static final String PARAMETER_PREVIEW_REJECT = "a6PreviewReject";
  public static final String PARAMETER_NEXT = "a6Next";
  public static final String PARAMETER_LOCALE = "locale";

  public static final String COOKIE_LOCALE = "a6Locale";
  public static final int COOKIE_LOCALE_MAX_AGE = 155520000;

  public static final String TEMPLATE_MAIN = "main";
  public static final String TEMPLATE_ADMIN = "admin";

  public static final int CLIENT_TYPE_DESKTOP = 1;
  public static final int CLIENT_TYPE_MOBILE = 2;

  protected static final PermService _permService = Factory.get(PermService.class);
  protected static final IDatastoreService _datastore = Factory.datastore();

  private static final List<ControllerFilter> _filters = new ArrayList<ControllerFilter>();
  @SuppressWarnings("rawtypes")
  private static final Map<String, Constructor> _validatorContructorsCache = new HashMap<String, Constructor>();
  private static final Map<String, ServiceMeta> _serviceMetasCache = new HashMap<String, ServiceMeta>();
  @SuppressWarnings("rawtypes")
  private static final Map<String, Class> _objectClassesCache = new HashMap<String, Class>();
  @SuppressWarnings("rawtypes")
  private static final Map<String, Class> _servicesCache = new HashMap<String, Class>();
  private static final Map<String, String> _objectTypesCache = new HashMap<String, String>();
  private static final Map<String, String> _successesCache = new HashMap<String, String>();
  private static final Map<String, ControllerMeta> _controllerMetasCache = new HashMap<String, ControllerMeta>();

  protected HttpServletRequest _request;
  protected HttpServletResponse _response;
  protected int _viewType = 0;

  // -------------------------------------------------------------------------
  // Static controller-metadata registry (populated at boot by
  // PolywikiRoutes.register, exactly like MvcRouter.add used to)
  // -------------------------------------------------------------------------

  public static void setObjectClass(String className, Class objectClass) {
    _objectClassesCache.put(className, objectClass);
  }

  public static Class getObjectClass(String className) {
    return _objectClassesCache.get(className);
  }

  protected final Class getObjectClass() {
    return _objectClassesCache.get(this.getClass().getName());
  }

  public static void setService(String className, Class service) {
    _servicesCache.put(className, service);
  }

  public static Class getService(String className) {
    return _servicesCache.get(className);
  }

  protected final Class getService() {
    return _servicesCache.get(this.getClass().getName());
  }

  public static void setObjectType(String className, String objectType) {
    _objectTypesCache.put(className, objectType);
  }

  public static String getObjectType(String className) {
    return _objectTypesCache.get(className);
  }

  protected final String getObjectType() {
    return _objectTypesCache.get(this.getClass().getName());
  }

  public static void setSuccess(String className, String success) {
    _successesCache.put(className, success);
  }

  public static String getSuccess(String className) {
    return _successesCache.get(className);
  }

  protected final String getSuccess() {
    return _successesCache.get(this.getClass().getName());
  }

  @SuppressWarnings("rawtypes")
  public static void setValidatorConstructor(String className, Constructor validatorConstructor) {
    _validatorContructorsCache.put(className, validatorConstructor);
  }

  @SuppressWarnings("rawtypes")
  public static Constructor getValidatorConstructor(String className) {
    return _validatorContructorsCache.get(className);
  }

  @SuppressWarnings("rawtypes")
  protected final Constructor getValidatorConstructor() {
    return _validatorContructorsCache.get(this.getClass().getName());
  }

  public static void setServiceMeta(String className, ServiceMeta serviceMeta) {
    _serviceMetasCache.put(className, serviceMeta);
  }

  public static ServiceMeta getServiceMeta(String className) {
    return _serviceMetasCache.get(className);
  }

  protected final ServiceMeta getServiceMeta() {
    return _serviceMetasCache.get(this.getClass().getName());
  }

  public static void setControllerMeta(String className, ControllerMeta controllerMeta) {
    _controllerMetasCache.put(className, controllerMeta);
  }

  public final int getViewType() {
    return this._viewType;
  }

  // -------------------------------------------------------------------------
  // Quota and perm checks (service layer stays on the jar until phases 2-3)
  // -------------------------------------------------------------------------

  protected boolean hasEnoughQuota() {
    String quota = this.meta().quota();
    if (Check.isEmpty(quota)) {
      return true;
    }
    QuotaService quotaService = Factory.get(QuotaService.class);
    BaseUser user = BaseSecurityService.getBaseUser();
    return quotaService.hasEnoughQuota(user.getId(), quota);
  }

  protected String getQuotaView() {
    return this.pageQuota();
  }

  protected final String checkPerm() {
    BaseUser user = BaseSecurityService.getBaseUserIfAny();
    if (user == null) {
      return this.page403();
    }
    String perm = this.meta().perm();
    if (Check.isEmpty(perm)) {
      String objectType = this.getObjectType();
      String controllerType = this.getControllerType();
      if (Check.isEmpty(objectType) || Check.isEmpty(controllerType)) {
        throw new RuntimeException("Cannot guess Perm for Controller " + this.getClass().getName());
      }
      perm = objectType + "." + controllerType;
    }
    if (!_permService.hasPerm(perm)) {
      _log.info("User #" + user.getId() + " has not the required perm : " + perm);
      return this.page403();
    }
    return null;
  }

  // -------------------------------------------------------------------------
  // Standard views
  // -------------------------------------------------------------------------

  protected final String getIndexView() throws Exception {
    this.beforeIndex();
    return VIEW_INDEX;
  }

  protected String getInvalidTokenView() throws Exception {
    this.saveToken();
    return this.getIndexView();
  }

  protected String getErrorView() throws Exception {
    return VIEW_ERROR;
  }

  protected String getSuccessView() throws Exception {
    String success = this.getSuccess();
    if (success != null) {
      return this.redirect(JspUtil.parseEl((ServletRequest) this._request, success));
    }
    return VIEW_SUCCESS;
  }

  protected String getSuccessMessage() throws Exception {
    return this.getObjectType() + "." + this.getControllerType() + ".success";
  }

  protected String getControllerType() {
    return null;
  }

  protected String getCancelView() throws Exception {
    return VIEW_CANCEL;
  }

  protected String get404View() throws Exception {
    return this.page404();
  }

  /**
   * The controller metadata, as code: the {@link MetaValues} registered for
   * this controller class at boot by PolywikiRoutes (from the Spring
   * <code>@Controller</code>/<code>@RequestMapping</code> annotations and the
   * getDefault*() hooks), or the pure ControllerMeta defaults for the
   * controllers that have no route (the 404/500 fallbacks).
   */
  public final ControllerMeta meta() {
    ControllerMeta controllerMeta = _controllerMetasCache.get(this.getClass().getName());
    return controllerMeta != null ? controllerMeta : MetaValues.defaults();
  }

  public abstract String execute() throws Exception;

  public final void setTemplate(String template) {
    this.setAttributeUnescaped(ATTRIBUTE_TEMPLATE, template);
  }

  protected final void setPageTitle(String key) {
    this.setAttribute(ATTRIBUTE_PAGE_TITLE, Message.get(key, this.getLocale()));
  }

  protected final void setPageId(String id) {
    this.setAttribute(ATTRIBUTE_PAGE_ID, id);
  }

  protected final void setPageTitle(String key, Object arg1) {
    this.setAttribute(ATTRIBUTE_PAGE_TITLE, Message.format(key, this.getLocale(), arg1));
  }

  protected final void setPageDescription(String key) {
    this.setAttribute(ATTRIBUTE_PAGE_DESCRIPTION, Message.get(key, this.getLocale()));
  }

  protected final void setPageDescription(String key, Object arg1) {
    this.setAttribute(ATTRIBUTE_PAGE_DESCRIPTION, Message.format(key, this.getLocale(), arg1));
  }

  protected final void setPageDescription(String key, Object arg1, Object arg2) {
    this.setAttribute(ATTRIBUTE_PAGE_DESCRIPTION, Message.format(key, this.getLocale(), arg1, arg2));
  }

  protected final void setMobileSupport(int mobileSupport) {
    this.setAttribute(ATTRIBUTE_MOBILE_SUPPORT, mobileSupport);
  }

  protected final void setNavigation(String key) {
    this.setAttribute(ATTRIBUTE_NAVIGATION, new String[] { Message.get(key, this.getLocale()) });
  }

  protected final void setNavigation(String[] navigation) {
    this.setAttribute(ATTRIBUTE_NAVIGATION, navigation);
  }

  protected final void setViewBase(String viewBase) {
    this.setAttributeUnescaped(ATTRIBUTE_VIEW_BASE, viewBase);
  }

  protected final String json(String view) {
    this._viewType = VIEW_TYPE_JSON;
    return view;
  }

  public final String redirect(String url) {
    this._viewType = VIEW_TYPE_REDIRECT;
    return url;
  }

  public final String redirectEl(String url) {
    return this.redirect(JspUtil.parseEl((ServletRequest) this._request, url));
  }

  public final String skip() {
    this._viewType = VIEW_TYPE_SKIP;
    return null;
  }

  public final String stop() {
    this._viewType = VIEW_TYPE_STOP;
    return null;
  }

  protected final String redirectPlurality(int count, String url) {
    this._viewType = VIEW_TYPE_REDIRECT;
    url = count > 1 ? url + ".plural" : url + ".singular";
    return url;
  }

  protected final String redirectPluralityWithFlash(int count, String url, String singular, String plural) {
    this._viewType = VIEW_TYPE_REDIRECT;
    if (count > 1) {
      this.successMessageSession(plural);
    }
    else {
      this.successMessageSession(singular);
    }
    return url;
  }

  protected final String html(String html) {
    this._viewType = VIEW_TYPE_HTML;
    return html;
  }

  // -------------------------------------------------------------------------
  // Request/response plumbing
  // -------------------------------------------------------------------------

  public final HttpServletRequest getRequest() {
    return this._request;
  }

  public final void setRequest(HttpServletRequest request) {
    this._request = request;
  }

  public final HttpServletResponse getResponse() {
    return this._response;
  }

  public final void setResponse(HttpServletResponse response) {
    this._response = response;
  }

  protected final Cookie getCookie(String cookieName) {
    Cookie[] cookies = this._request.getCookies();
    if (cookies == null) {
      return null;
    }
    for (Cookie cookie : cookies) {
      if (!cookieName.equals(cookie.getName())) {
        continue;
      }
      return cookie;
    }
    return null;
  }

  public final String page403() {
    this._viewType = VIEW_TYPE_PAGE;
    this.setTemplate(TEMPLATE_MAIN);
    this.setResponseStatus(403);
    return "403";
  }

  public final String page404() {
    this._viewType = VIEW_TYPE_PAGE;
    this.setResponseStatus(404);
    return "404";
  }

  public final String pageQuota() {
    this._viewType = VIEW_TYPE_PAGE;
    return VIEW_QUOTA;
  }

  public final String page500() {
    this._viewType = VIEW_TYPE_PAGE;
    this.setResponseStatus(500);
    return "500";
  }

  public final String page(String page) {
    this._viewType = VIEW_TYPE_PAGE;
    return page;
  }

  protected final void setResponseStatus(int code) {
    this._response.setStatus(code);
  }

  public final void setContentType(String contentType) {
    this._response.setContentType(contentType);
  }

  public final void setContentLength(int length) {
    this._response.setContentLength(length);
  }

  public final void setHeader(String name, String value) {
    this._response.setHeader(name, value);
  }

  protected final void invalidateSession() {
    HttpSession session = this._request.getSession();
    if (session != null) {
      session.invalidate();
    }
  }

  public final void setAttribute(String name, Object value) {
    this._request.setAttribute(name, value);
  }

  public final void setAttribute(String name, String value) {
    this._request.setAttribute(name, this.escapeHtml(value));
  }

  public final void setAttributeUnescaped(String name, String value) {
    this._request.setAttribute(name, value);
  }

  public final void setSessionAttribute(String name, Object value) {
    this._request.getSession().setAttribute(name, value);
  }

  public final Object getSessionAttribute(String name) {
    return this._request.getSession().getAttribute(name);
  }

  public final void removeSessionAttribute(String name) {
    this._request.getSession().removeAttribute(name);
  }

  public final Validator getValidator() {
    return (Validator) this.getAttribute(ATTRIBUTE_VALIDATOR);
  }

  public final boolean hasErrors() {
    Validator validator = this.getValidator();
    return validator != null && validator.hasErrors();
  }

  public static Object getValidatorAttribute(PageContext context, String attribute) {
    Validator validator = (Validator) context.findAttribute(ATTRIBUTE_VALIDATOR);
    if (validator == null) {
      return null;
    }
    return validator.getAttribute(attribute);
  }

  public final Object getAttribute(String name) {
    return this._request.getAttribute(name);
  }

  protected final String getStringAttribute(String name) {
    return (String) this._request.getAttribute(name);
  }

  protected final boolean getBooleanAttribute(String name) {
    Object value = this._request.getAttribute(name);
    if (value == null) {
      return false;
    }
    return Boolean.parseBoolean(value.toString());
  }

  protected final long getLongAttribute(String name) {
    Object value = this._request.getAttribute(name);
    if (value == null) {
      return 0L;
    }
    return Long.parseLong(value.toString());
  }

  protected final void addCookie(Cookie cookie) {
    this._response.addCookie(cookie);
  }

  protected final String escapeHtml(String subject) {
    return StringEscapeUtils.escapeHtml(subject);
  }

  protected final String getReferer() {
    return HttpUtil.getReferer(this._request);
  }

  protected final String getRequestUrl() {
    return HttpUtil.getRequestUrl(this._request);
  }

  protected final String getRefererUri() {
    return HttpUtil.getRefererUri(this._request);
  }

  public abstract String securityCheck(Object object) throws Exception;

  // -------------------------------------------------------------------------
  // Parameter extraction (semantics of the jar family, through the polywiki
  // util ports - see Params for the same family with an explicit request)
  // -------------------------------------------------------------------------

  public final long getIdParameter() {
    return NumberUtil.parseLong(this._request.getParameter(PARAMETER_ID), 0L);
  }

  public final int getIntParameter(String name) {
    return this.getIntParameter(name, 0);
  }

  public final int getIntParameter(String name, int defaultValue) {
    return NumberUtil.parseIntLenient(this._request.getParameter(name), defaultValue);
  }

  public final long getLongParameter(String name) {
    return this.getLongParameter(name, 0);
  }

  public final long getLongParameter(String name, int defaultValue) {
    return NumberUtil.parseLong(this._request.getParameter(name), defaultValue);
  }

  public final int[] getIntsParameter(String name) {
    String[] strings = this._request.getParameterValues(name);
    if (strings == null || strings.length < 1) {
      return null;
    }
    try {
      int[] ints = new int[strings.length];
      int i = 0;
      for (String string : strings) {
        ints[i] = Integer.parseInt(string);
        ++i;
      }
      return ints;
    }
    catch (Exception e) {
      return null;
    }
  }

  public final long[] getLongsParameter(String name) {
    String[] strings = this._request.getParameterValues(name);
    if (strings == null || strings.length < 1) {
      return null;
    }
    try {
      long[] longs = new long[strings.length];
      int i = 0;
      for (String string : strings) {
        longs[i] = Long.parseLong(string);
        ++i;
      }
      return longs;
    }
    catch (Exception e) {
      return null;
    }
  }

  public final String getUnsafeParameter(String name) {
    return this._request.getParameter(name);
  }

  public final String getEscapedParameter(String name) {
    return this.escapeHtml(this._request.getParameter(name));
  }

  public final boolean getBooleanParameter(String name) {
    return Boolean.parseBoolean(this._request.getParameter(name));
  }

  public final boolean getCheckboxParameter(String name) {
    String value = this._request.getParameter(name);
    return value != null && value.toLowerCase().equals("on");
  }

  public final String getAlphaParameter(String name) {
    return StringUtil.alpha(this._request.getParameter(name), null);
  }

  public final String getAlphaParameter(String name, String additionalChars) {
    return StringUtil.alpha(this._request.getParameter(name), additionalChars);
  }

  public final String getAlphaParameter(String name, String additionalChars, int maxLength) {
    return StringUtil.alpha(this._request.getParameter(name), additionalChars, maxLength);
  }

  public final String getNumericParameter(String name) {
    return StringUtil.numeric(this._request.getParameter(name), null);
  }

  public final String getNumericParameter(String name, String additionalChars) {
    return StringUtil.numeric(this._request.getParameter(name), additionalChars);
  }

  public final String getAlphanumericParameter(String name) {
    return StringUtil.alphanumeric(this._request.getParameter(name), null);
  }

  public final String getAlphanumericParameter(String name, int maxLength) {
    return StringUtil.alphanumeric(this._request.getParameter(name), null, maxLength);
  }

  public final String getAlphanumericParameter(String name, String additionalChars) {
    return StringUtil.alphanumeric(this._request.getParameter(name), additionalChars);
  }

  public final String getAlphanumericParameter(String name, String additionalChars, int maxLength) {
    return StringUtil.alphanumeric(this._request.getParameter(name), additionalChars, maxLength);
  }

  public final String getEmailParameter(String name) {
    return StringUtil.email(this._request.getParameter(name));
  }

  public final String getUrlParameter(String name) {
    return StringUtil.url(this._request.getParameter(name));
  }

  // -------------------------------------------------------------------------
  // CSRF tokens
  // -------------------------------------------------------------------------

  protected final String getTokenView() throws Exception {
    TOKEN_STATUS tokenStatus = this.tokenStatus();
    if (tokenStatus.equals(TOKEN_STATUS.NULL)) {
      this.saveToken();
      return this.getIndexView();
    }
    if (tokenStatus.equals(TOKEN_STATUS.INVALID)) {
      return this.getInvalidTokenView();
    }
    if (!tokenStatus.equals(TOKEN_STATUS.VALID) || !this.isPost()) {
      return this.page403();
    }
    return null;
  }

  protected final void errorMessageRequest(String message) {
    this.setAttribute(ATTRIBUTE_FLASH_MESSAGE, "error:" + message);
  }

  protected final void errorMessageSession(String message) {
    this.setSessionAttribute(ATTRIBUTE_FLASH_MESSAGE, "error:" + message);
  }

  protected final void successMessageRequest(String message) {
    this.setAttribute(ATTRIBUTE_FLASH_MESSAGE, "success:" + message);
  }

  public final void successMessageSession(String message) {
    this.setSessionAttribute(ATTRIBUTE_FLASH_MESSAGE, "success:" + message);
  }

  public final void successMessageSession(String message, int count) {
    message = count > 1 ? message + ".plural" : message + ".singular";
    this.setSessionAttribute(ATTRIBUTE_FLASH_MESSAGE, "success:" + message);
  }

  protected final boolean isParamaterNull(String name) {
    return this._request.getParameter(name) == null;
  }

  protected final Map<String, Object> getObjectValues() {
    @SuppressWarnings("unchecked")
    HashMap<String, Object> values = (HashMap<String, Object>) this.getAttribute(ATTRIBUTE_VALUES);
    if (values == null) {
      values = new HashMap<String, Object>();
      this._request.setAttribute(ATTRIBUTE_VALUES, values);
    }
    return values;
  }

  protected final Map<String, String> getObjectErrors() {
    @SuppressWarnings("unchecked")
    HashMap<String, String> errors = (HashMap<String, String>) this.getAttribute(ATTRIBUTE_ERRORS);
    if (errors == null) {
      errors = new HashMap<String, String>();
      this._request.setAttribute(ATTRIBUTE_ERRORS, errors);
    }
    return errors;
  }

  public final void addValue(String key, Object value) {
    Map<String, Object> values = this.getObjectValues();
    values.put(key, value);
  }

  protected final void addError(String key, String value) {
    Map<String, String> errors = this.getObjectErrors();
    String errorMessage = Message.get(value, this.getLocale());
    errors.put(key, errorMessage);
  }

  protected final String addUnsafeValue(String parameter) {
    Map<String, Object> values = this.getObjectValues();
    String value = this.escapeHtml(this._request.getParameter(parameter));
    values.put(parameter, value);
    return value;
  }

  public final int addIntValue(String parameter) {
    return this.addIntValue(parameter, 0);
  }

  public final int addIntValue(String parameter, int defaultValue) {
    Map<String, Object> values = this.getObjectValues();
    int value = this.getIntParameter(parameter, defaultValue);
    values.put(parameter, String.valueOf(value));
    return value;
  }

  public final long addLongValue(String parameter) {
    return this.addLongValue(parameter, 0);
  }

  public final long addLongValue(String parameter, int defaultValue) {
    Map<String, Object> values = this.getObjectValues();
    long value = this.getLongParameter(parameter, defaultValue);
    values.put(parameter, String.valueOf(value));
    return value;
  }

  public final String addAlphanumericValue(String parameter) {
    return this.addAlphanumericValue(parameter, null);
  }

  public final String addAlphanumericValue(String parameter, String additionalChars) {
    Map<String, Object> values = this.getObjectValues();
    String value = this.getAlphanumericParameter(parameter, additionalChars);
    values.put(parameter, String.valueOf(value));
    return value;
  }

  public void beforeIndex() throws Exception {
  }

  protected final boolean isPost() {
    return this._request.getMethod().equalsIgnoreCase("POST");
  }

  protected final boolean isMultipartRequest() {
    String contentType = this._request.getContentType();
    return contentType != null && contentType.startsWith("multipart/form-data");
  }

  protected final void saveToken() {
    if (this.meta().useMultipleTokens()) {
      this.saveTokenWithRandomName();
      return;
    }
    this.setSessionAttribute(SESSION_ATTRIBUTE_TOKEN, StringUtil.randomString(32));
  }

  protected final TOKEN_STATUS tokenStatus() {
    if (this.meta().useMultipleTokens()) {
      return this.tokenStatusWithRandomName();
    }
    String value = (String) this.getSessionAttribute(SESSION_ATTRIBUTE_TOKEN);
    if (!this.isPost()) {
      return TOKEN_STATUS.NULL;
    }
    if (value == null) {
      if (this.isPost()) {
        return TOKEN_STATUS.INVALID;
      }
      return TOKEN_STATUS.NULL;
    }
    if (value.equals(this._request.getParameter(SESSION_ATTRIBUTE_TOKEN))) {
      return TOKEN_STATUS.VALID;
    }
    return TOKEN_STATUS.INVALID;
  }

  protected final boolean isTokenValid() {
    TOKEN_STATUS tokenStatus = this.tokenStatus();
    return tokenStatus.equals(TOKEN_STATUS.VALID) && this.isPost();
  }

  protected final void resetToken() {
    if (this.meta().useMultipleTokens()) {
      this.resetTokenWithRandomName();
      return;
    }
    this.removeSessionAttribute(SESSION_ATTRIBUTE_TOKEN);
  }

  protected final void saveTokenWithRandomName() {
    String name;
    int count = 0;
    HttpSession session = this.getRequest().getSession();
    Enumeration<String> attributes = session.getAttributeNames();
    while (attributes.hasMoreElements()) {
      name = attributes.nextElement();
      if (!name.startsWith("token-") || ++count <= 100) {
        continue;
      }
      throw new RuntimeException("Too many tokens saved in the session");
    }
    name = "token-" + StringUtil.randomString(8);
    String value = StringUtil.randomString(32);
    this.setAttributeUnescaped(ATTRIBUTE_TOKEN_NAME, name);
    session.setAttribute(name, value);
  }

  protected final TOKEN_STATUS tokenStatusWithRandomName() {
    HttpSession session = this.getRequest().getSession();
    Enumeration<String> attributes = session.getAttributeNames();
    while (attributes.hasMoreElements()) {
      String parameter;
      String name = attributes.nextElement();
      if (!name.startsWith("token-") || (parameter = this._request.getParameter(name)) == null) {
        continue;
      }
      String value = (String) session.getAttribute(name);
      if (parameter.equals(value)) {
        this.setAttributeUnescaped(ATTRIBUTE_TOKEN_NAME, name);
        return TOKEN_STATUS.VALID;
      }
      return TOKEN_STATUS.INVALID;
    }
    if (this.isPost()) {
      return TOKEN_STATUS.INVALID;
    }
    return TOKEN_STATUS.NULL;
  }

  protected final void resetTokenWithRandomName() {
    this.removeSessionAttribute((String) this.getAttribute(ATTRIBUTE_TOKEN_NAME));
  }

  // -------------------------------------------------------------------------
  // Locale / client type
  // -------------------------------------------------------------------------

  protected final String getContextPath() {
    return this._request.getContextPath();
  }

  public static String getPath(PageContext context) {
    Object path = context.findAttribute(ATTRIBUTE_PATH);
    if (path == null) {
      return null;
    }
    return path.toString();
  }

  public static String getChangeLocaleUrls(PageContext context) {
    Object urls = context.findAttribute("a6ChangeLocaleUrls");
    if (urls == null) {
      return null;
    }
    return urls.toString();
  }

  protected final void setChangeLocaleUrls(String urls) {
    this.setAttribute("a6ChangeLocaleUrls", urls);
  }

  public static Locale getLocale(PageContext context) {
    return Controller.getLocale((HttpServletRequest) context.getRequest());
  }

  public static void setLocaleAttribute(HttpServletRequest request) {
    Controller.getLocale(request);
  }

  protected final Principal getUserPrincipal() {
    return this._request.getUserPrincipal();
  }

  protected final String getUserAgent() {
    return HttpUtil.getUserAgent(this._request);
  }

  public final String getIp() {
    return HttpUtil.getIp(this._request);
  }

  public final Locale getLocale() {
    return Controller.getLocale(this._request);
  }

  protected final String getQueryString() {
    return this._request.getQueryString();
  }

  protected final int getClientType() {
    return Controller.getClientType(this._request);
  }

  public static int getClientType(PageContext context) {
    return Controller.getClientType((HttpServletRequest) context.getRequest());
  }

  public static int getClientType(HttpServletRequest request) {
    @SuppressWarnings("unchecked")
    Integer fromAttribute = (Integer) request.getAttribute(ATTRIBUTE_CLIENT_TYPE);
    if (fromAttribute != null) {
      return fromAttribute;
    }
    HttpSession session = request.getSession();
    @SuppressWarnings("unchecked")
    Integer clientType = (Integer) session.getAttribute(ATTRIBUTE_CLIENT_TYPE);
    if (clientType != null) {
      request.setAttribute(ATTRIBUTE_CLIENT_TYPE, clientType);
      return clientType;
    }
    clientType = CLIENT_TYPE_DESKTOP;
    UAgentInfo agent = new UAgentInfo(request.getHeader("User-Agent"), request.getHeader("Accept"));
    if (agent.detectMobileLong()) {
      clientType = CLIENT_TYPE_MOBILE;
    }
    request.setAttribute(ATTRIBUTE_CLIENT_TYPE, clientType);
    session.setAttribute(ATTRIBUTE_CLIENT_TYPE, clientType);
    return clientType;
  }

  public final boolean isClientTypeMobile() {
    return Controller.getClientType(this._request) == CLIENT_TYPE_MOBILE;
  }

  public static boolean isClientTypeMobile(HttpServletRequest request) {
    return Controller.getClientType(request) == CLIENT_TYPE_MOBILE;
  }

  public static Locale getLocale(HttpServletRequest request) {
    @SuppressWarnings("unchecked")
    Locale fromAttribute = (Locale) request.getAttribute(ATTRIBUTE_LOCALE);
    if (fromAttribute != null) {
      return fromAttribute;
    }
    HttpSession session = request.getSession();
    @SuppressWarnings("unchecked")
    Locale locale = (Locale) session.getAttribute(ATTRIBUTE_LOCALE);
    if (locale != null) {
      request.setAttribute(ATTRIBUTE_LOCALE, locale);
      return locale;
    }
    Cookie cookie = HttpUtil.getCookie(request, COOKIE_LOCALE);
    if (cookie != null && cookie.getValue() != null) {
      locale = new Locale(cookie.getValue());
      locale = ApplicationResources.findBestLocale(locale);
      session.setAttribute(ATTRIBUTE_LOCALE, locale);
      request.setAttribute(ATTRIBUTE_LOCALE, locale);
      return locale;
    }
    locale = request.getLocale();
    locale = ApplicationResources.findBestLocale(locale);
    session.setAttribute(ATTRIBUTE_LOCALE, locale);
    request.setAttribute(ATTRIBUTE_LOCALE, locale);
    return locale;
  }

  // -------------------------------------------------------------------------
  // Route defaults (queried by PolywikiRoutes.register like MvcRouter.add did)
  // -------------------------------------------------------------------------

  public String getDefaultPath() {
    return "/private/" + this.getObjectType() + "/" + this.getControllerType() + ".go";
  }

  public String getDefaultTitle() {
    if (this.getObjectType() == null) {
      return null;
    }
    return this.getObjectType() + "." + this.getControllerType();
  }

  public String[] getDefaultNavigation() {
    return null;
  }

  public String getDefaultViewBase() {
    return this.getObjectType() + "/" + this.getControllerType();
  }

  /** The service class of this controller (null for the pure view controllers). */
  public Class<?> getDefaultService() {
    return null;
  }

  public String getDefaultMenu() {
    return "main";
  }

  public String getDefaultSuccess() {
    return null;
  }

  public Class<?> getDefaultValidator() {
    return null;
  }

  /** Overrides the object type the service's @ServiceMeta provides (the former tsv column). */
  public String getDefaultObjectType() {
    return null;
  }

  public boolean getDefaultUseMultipleTokens() {
    return false;
  }

  public static void addFilter(ControllerFilter controllerFilter) {
    _filters.add(controllerFilter);
  }

  protected final void noCache() {
    this._response.setHeader("Cache-Control", "no-cache");
    this._response.setDateHeader("Expires", 0L);
  }

  public String beforeExecute() throws Exception {
    return null;
  }

  public void afterExecute() throws Exception {
  }

  public final void executeFilters() {
    for (ControllerFilter filter : _filters) {
      filter.afterExecute(this);
    }
  }

  protected final void debug() {
    System.out.println(HttpUtil.getDebugInfo(this._request));
  }

  protected final String securityCheckLoggedUser() {
    BaseUser user = BaseSecurityService.getBaseUserIfAny();
    if (user == null) {
      return this.page403();
    }
    return null;
  }

  protected final String securityCheckUserOwnedObject(Object object) {
    UserOwnedObject userOwnedObject = (UserOwnedObject) object;
    if (userOwnedObject.getUserId() != BaseSecurityService.getBaseUser().getId()) {
      return this.page403();
    }
    return null;
  }

  public enum TOKEN_STATUS {
    NULL,
    VALID,
    INVALID
  }
}
