/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.system.mvc.controller;

/**
 * The 404 page (phase 1 of the Appilis ejection: faithful port of
 * com.appilis.core.mvc.controller.Page404Controller).
 */
public class Page404Controller extends PublicController {

  @Override
  public String getView() throws Exception {
    return this.page404();
  }
}
