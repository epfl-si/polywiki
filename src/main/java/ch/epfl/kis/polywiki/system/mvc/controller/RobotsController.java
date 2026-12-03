/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.system.mvc.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Serves <code>/robots.txt</code> straight from the views.
 */
@Controller
@RequestMapping("/robots.txt")
public class RobotsController extends PublicController {

  @Override
  public String getView() throws Exception {
    return this.skip();
  }
}
