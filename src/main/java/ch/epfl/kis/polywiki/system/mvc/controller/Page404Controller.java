/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.system.mvc.controller;

/**
 * The 404 page.
 */
public class Page404Controller extends PublicController {

  @Override
  public String getView() throws Exception {
    return this.page404();
  }
}
