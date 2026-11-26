/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.system.mvc.controller;

/**
 * Displays one object owned by the logged-in user (phase 1 of the Appilis
 * ejection: faithful port of com.appilis.core.mvc.controller.ViewController).
 */
public abstract class ViewController extends Controller {

  @Override
  public String securityCheck(Object object) throws Exception {
    return this.securityCheckUserOwnedObject(object);
  }

  @Override
  protected String getControllerType() {
    return "view";
  }

  @Override
  public final String execute() throws Exception {
    if (this.getAttribute("a6Object") != null) {
      return this.getIndexView();
    }
    long id = this.getIdParameter();
    if (id == 0L) {
      return this.get404View();
    }
    Object object = this.get(id);
    if (object == null) {
      return this.get404View();
    }
    String securityCheck = this.securityCheck(object);
    if (securityCheck != null) {
      return securityCheck;
    }
    this.setAttribute("a6Object", object);
    return this.getIndexView();
  }

  protected Object get(long id) throws Exception {
    return _datastore.get(this.getObjectClass(), id);
  }

  @Override
  public String get404View() throws Exception {
    return this.redirect("/private/" + this.getObjectType() + "/my.go");
  }
}
