/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.system.mvc.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Lets static resources (<code>/static/.*</code>) fall through to the container.
 */
@Controller
@RequestMapping("^/static/.*")
public class StaticController extends PublicController {

  @Override
  public String getView() throws Exception {
    return this.skip();
  }
}
