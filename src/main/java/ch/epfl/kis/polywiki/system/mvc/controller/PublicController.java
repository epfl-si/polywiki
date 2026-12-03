/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.system.mvc.controller;

/**
 * A controller reachable without authentication.
 */
public abstract class PublicController extends Controller {

  @Override
  public String securityCheck(Object object) throws Exception {
    return null;
  }

  @Override
  public final String execute() throws Exception {
    return this.getView();
  }

  public abstract String getView() throws Exception;
}
