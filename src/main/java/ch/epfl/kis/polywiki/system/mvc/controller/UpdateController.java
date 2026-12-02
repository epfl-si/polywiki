/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.system.mvc.controller;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import ch.epfl.kis.polywiki.system.Factory;
import ch.epfl.kis.polywiki.validator.Validator;

import org.apache.commons.beanutils.BeanUtils;

import ch.epfl.kis.polywiki.util.HttpUtil;
import ch.epfl.kis.polywiki.util.JspUtil;

import jakarta.servlet.ServletRequest;

/**
 * Object update with validator + CSRF token (phase 1 of the Appilis ejection:
 * faithful port of com.appilis.core.mvc.controller.UpdateController).
 */
public abstract class UpdateController extends Controller {

  @Override
  public String securityCheck(Object object) throws Exception {
    return this.securityCheckUserOwnedObject(object);
  }

  @Override
  protected String getControllerType() {
    return "update";
  }

  @Override
  @SuppressWarnings("unchecked")
  public final String execute() throws Exception {
    String beforeExecute = this.beforeExecute();
    if (beforeExecute != null) {
      return beforeExecute;
    }
    long id = this.getIdParameter();
    if (id == 0L) {
      return this.getCancelView();
    }
    this.setAttribute("a6ObjectClass", this.getObjectClass());
    TOKEN_STATUS tokenStatus = this.tokenStatus();
    if (tokenStatus.equals(TOKEN_STATUS.INVALID)) {
      return this.getInvalidTokenView();
    }
    if (tokenStatus.equals(TOKEN_STATUS.NULL)) {
      this.saveToken();
      Object object = this.get(id);
      if (object == null) {
        return this.getCancelView();
      }
      String securityCheck = this.securityCheck(object);
      if (securityCheck != null) {
        return securityCheck;
      }
      Map values = BeanUtils.describe(object);
      this.setAttribute("a6Object", object);
      this.setAttribute("a6Values", values);
      this.setAttribute("a6Errors", new HashMap());
      return this.getIndexView();
    }
    if (!tokenStatus.equals(TOKEN_STATUS.VALID) || !this.isPost()) {
      return this.page403();
    }
    Object object = this.get(id);
    if (object == null) {
      return this.getCancelView();
    }
    String securityCheck = this.securityCheck(object);
    if (securityCheck != null) {
      return securityCheck;
    }
    Map<String, Object> values = HttpUtil.parametersMap(this._request, false, true);
    Validator validator = this.getValidator(object, values, this.getLocale());
    validator.validate();
    this.setAttribute("a6Validator", validator);
    Map errors = validator.getErrors();
    if (errors.size() > 0) {
      this.setAttribute("a6Object", object);
      this.setAttribute("a6Values", validator.getValues());
      this.setAttribute("a6Errors", errors);
      return this.getIndexView();
    }
    this.update(object);
    this.setAttribute("a6Object", validator.getObject());
    this.resetToken();
    return this.getSuccessView();
  }

  @Override
  protected String getInvalidTokenView() throws Exception {
    this.resetToken();
    return this.redirect("/private/" + this.getObjectType() + "/my.go");
  }

  protected Object get(long id) throws Exception {
    return _datastore.get(this.getObjectClass(), id);
  }

  @SuppressWarnings({"rawtypes", "unchecked"})
  protected Validator getValidator(Object object, Map<String, Object> values, Locale locale) throws Exception {
    return (Validator) this.getValidatorConstructor().newInstance(object, values, 1, locale);
  }

  @SuppressWarnings("unchecked")
  protected void update(Object object) throws Exception {
    Class service = this.getService();
    service.getMethod("update", this.getObjectClass()).invoke(Factory.get(service), object);
  }

  @Override
  protected String getSuccessView() throws Exception {
    this.successMessageSession(this.getSuccessMessage());
    String success = this.getSuccess();
    if (success != null) {
      return this.redirect(JspUtil.parseEl((ServletRequest) this._request, success));
    }
    String objectType = this.getObjectType();
    return this.redirect("/private/" + objectType + "/my.go");
  }

  @Override
  public String getCancelView() {
    return this.redirect("/private/" + this.getObjectType() + "/my.go");
  }
}
