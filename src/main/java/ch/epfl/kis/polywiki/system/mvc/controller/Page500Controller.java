/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.system.mvc.controller;

/**
 * The 500 page.
 */
public class Page500Controller extends PublicController {

  @Override
  public String getView() throws Exception {
    return this.page500();
  }
}
