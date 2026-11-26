/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.system.mvc.controller;

/**
 * An authenticated controller whose POST requests carry no CSRF token check
 * beyond the lifecycle below (phase 1 of the Appilis ejection: faithful port
 * of com.appilis.core.mvc.controller.PrivateNoTokenController).
 */
public abstract class PrivateNoTokenController extends Controller {

  @Override
  public abstract String securityCheck(Object object) throws Exception;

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
    return this.afterSecurityCheck();
  }

  public abstract String afterSecurityCheck() throws Exception;
}
