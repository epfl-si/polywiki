/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.system.mvc.app;

import ch.epfl.kis.polywiki.system.mvc.controller.PublicController;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * The home page.
 */
@Controller
@RequestMapping("^/$")
public class BaseIndexController extends PublicController {

  @Override
  public String getView() throws Exception {
    return "index";
  }

  @Override
  public String getDefaultViewBase() {
    return "page";
  }
}
