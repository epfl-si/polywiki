/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.system.mvc.controller;

import java.util.Locale;
import java.util.Map;

import ch.epfl.kis.polywiki.service.ServiceMeta;
import ch.epfl.kis.polywiki.system.Factory;
import ch.epfl.kis.polywiki.validator.Validator;

import ch.epfl.kis.polywiki.util.HttpUtil;
import ch.epfl.kis.polywiki.util.JspUtil;

import jakarta.servlet.ServletRequest;

/**
 * Object creation with validator + CSRF token + optional preview (phase 1 of
 * the Appilis ejection: faithful port of
 * com.appilis.core.mvc.controller.InsertController; the service/validator
 * layer stays on the jar until phases 2+).
 */
public abstract class InsertController extends Controller {

  @Override
  public String securityCheck(Object object) throws Exception {
    return this.securityCheckLoggedUser();
  }

  @Override
  protected String getControllerType() {
    return "insert";
  }

  @Override
  public final String execute() throws Exception {
    String beforeExecute = this.beforeExecute();
    if (beforeExecute != null) {
      return beforeExecute;
    }
    String securityCheck = this.securityCheck(null);
    if (securityCheck != null) {
      return securityCheck;
    }
    this.setAttribute("a6ObjectClass", this.getObjectClass());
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
    Map<String, Object> values = HttpUtil.parametersMap(this._request, false, true);
    Validator validator = this.getValidator(values, this.getLocale());
    validator.validate();
    this.setAttribute("a6Validator", validator);
    if (validator.hasErrors()) {
      this.setAttribute("a6Values", validator.getValues());
      this.setAttribute("a6Errors", validator.getErrors());
      return this.getIndexView();
    }
    validator.completeObject();
    Object object = validator.getObject();
    this.setAttribute("a6Values", validator.getValues());
    this.setAttribute("a6Object", object);
    if (this.meta().hasPreview()) {
      if (this.isParamaterNull(PARAMETER_PREVIEW_ACCEPT) && this.isParamaterNull(PARAMETER_PREVIEW_REJECT)) {
        return "preview";
      }
      if (!this.isParamaterNull(PARAMETER_PREVIEW_REJECT)) {
        return this.getIndexView();
      }
    }
    if (!this.hasEnoughQuota()) {
      return this.getQuotaView();
    }
    this.insert(object);
    this.resetToken();
    return this.getSuccessView();
  }

  @SuppressWarnings({"rawtypes", "unchecked"})
  protected Validator getValidator(Map<String, Object> values, Locale locale) throws Exception {
    Object object = this.getObjectClass().newInstance();
    return (Validator) this.getValidatorConstructor().newInstance(object, values, 0, locale);
  }

  @SuppressWarnings("unchecked")
  protected void insert(Object object) throws Exception {
    Class service = this.getService();
    ServiceMeta serviceMeta = this.getServiceMeta();
    service.getMethod("insert", serviceMeta.objectClass()).invoke(Factory.get(service), object);
  }

  @Override
  public String getSuccessView() throws Exception {
    this.successMessageSession(this.getSuccessMessage());
    String success = this.getSuccess();
    if (success != null) {
      return this.redirect(JspUtil.parseEl((ServletRequest) this._request, success));
    }
    String objectType = this.getObjectType();
    return this.redirect("/private/" + objectType + "/my.go");
  }
}
