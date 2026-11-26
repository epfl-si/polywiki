/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.system.mvc.controller;

import ch.epfl.kis.polywiki.system.Factory;

import ch.epfl.kis.polywiki.util.JspUtil;

import jakarta.servlet.ServletRequest;

/**
 * Deletes one object, with a confirmation screen and CSRF token (phase 1 of
 * the Appilis ejection: faithful port of
 * com.appilis.core.mvc.controller.DeleteSingleController).
 */
public abstract class DeleteSingleController extends Controller {

  @Override
  public String securityCheck(Object object) throws Exception {
    return this.securityCheckUserOwnedObject(object);
  }

  @Override
  protected String getControllerType() {
    return "delete";
  }

  @Override
  public final String execute() throws Exception {
    long id = this.getIdParameter();
    if (id == 0L) {
      return this.page404();
    }
    if (!this.isParamaterNull(PARAMETER_ACTION_CANCEL)) {
      return this.getCancelView();
    }
    TOKEN_STATUS tokenStatus = this.tokenStatus();
    if (!this.isParamaterNull(PARAMETER_ACTION_CONFIRM)) {
      return this.handleDeletion(id, tokenStatus);
    }
    Object object = this.get(id);
    if (object == null) {
      return this.page404();
    }
    String securityCheck = this.securityCheck(object);
    if (securityCheck != null) {
      return securityCheck;
    }
    this.saveToken();
    this.setAttribute("a6Object", object);
    return this.getIndexView();
  }

  private String handleDeletion(long id, TOKEN_STATUS token) throws Exception {
    if (!token.equals(TOKEN_STATUS.VALID) || !this.isPost()) {
      return this.page403();
    }
    Object object = this.get(id);
    if (object == null) {
      return this.page404();
    }
    String securityCheck = this.securityCheck(object);
    if (securityCheck != null) {
      return securityCheck;
    }
    this.delete(object);
    this.setAttribute("a6Object", object);
    this.resetToken();
    return this.getSuccessView();
  }

  public String getSuccessViewBaseUrl(String name) {
    return "/private/" + name + "/my.go";
  }

  @Override
  public String getSuccessView() {
    String objectType = this.getObjectType();
    String flashMessage = objectType + ".delete.singular.success";
    this.successMessageSession(flashMessage);
    String success = this.getSuccess();
    if (success != null) {
      return this.redirect(JspUtil.parseEl((ServletRequest) this._request, success));
    }
    return this.redirect(this.getSuccessViewBaseUrl(objectType));
  }

  @Override
  public String getCancelView() throws Exception {
    return this.redirect("/private/" + this.getObjectType() + "/my.go");
  }

  @SuppressWarnings("unchecked")
  protected void delete(Object object) throws Exception {
    Class serviceClass = this.getService();
    serviceClass.getMethod("delete", this.getObjectClass()).invoke(Factory.get(serviceClass), object);
  }

  protected Object get(long id) throws Exception {
    return _datastore.get(this.getObjectClass(), id);
  }

  @Override
  public String[] getDefaultNavigation() {
    return new String[] { "common.delete" };
  }
}
