/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.system.mvc.app;

import ch.epfl.kis.polywiki.system.mvc.controller.PublicController;

/**
 * The home page (phase 1 of the Appilis ejection: faithful port of
 * com.appilis.core.mvc.app.BaseIndexController).
 */
public class BaseIndexController extends PublicController {

  @Override
  public String getView() throws Exception {
    return "index";
  }
}
