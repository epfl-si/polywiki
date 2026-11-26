/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.system.mvc.controller;

import ch.epfl.kis.polywiki.system.Factory;

import ch.epfl.kis.polywiki.util.JspUtil;

import jakarta.servlet.ServletRequest;

/**
 * Deletes several objects in one POST, without confirmation screen (phase 1 of
 * the Appilis ejection: faithful port of
 * com.appilis.core.mvc.controller.DeleteWithoutConfirmationController).
 */
public abstract class DeleteWithoutConfirmationController extends Controller {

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
    TOKEN_STATUS tokenStatus = this.tokenStatus();
    if (!tokenStatus.equals(TOKEN_STATUS.VALID) || !this.isPost()) {
      return this.page403();
    }
    long[] ids = this.getLongsParameter("id");
    if (ids == null) {
      return this.getCancelView();
    }
    for (long id : ids) {
      Object object = this.get(id);
      String securityCheck = this.securityCheck(object);
      if (securityCheck != null) {
        return securityCheck;
      }
      this.delete(object);
    }
    this.setAttribute("a6Count", ids.length);
    this.resetToken();
    return this.getSuccessView();
  }

  @SuppressWarnings("unchecked")
  protected void delete(Object object) throws Exception {
    Class service = this.getService();
    service.getMethod("delete", this.getObjectClass()).invoke(Factory.get(service), object);
  }

  protected Object get(long id) throws Exception {
    return _datastore.get(this.getObjectClass(), id);
  }

  public String getSuccessViewBaseUrl(String name) {
    return "/private/" + name + "/my.go";
  }

  @Override
  public String getSuccessView() {
    String objectType = this.getObjectType();
    Integer count = (Integer) this.getAttribute("a6Count");
    String flashMessage = count > 1 ? objectType + ".delete.plural.success" : objectType + ".delete.singular.success";
    this.successMessageSession(flashMessage);
    String success = this.getSuccess();
    if (success != null) {
      return this.redirect(JspUtil.parseEl((ServletRequest) this._request, success));
    }
    return this.redirect(this.getSuccessViewBaseUrl(objectType));
  }

  @Override
  public String getCancelView() {
    return this.redirect("/private/" + this.getObjectType() + "/my.go");
  }
}
