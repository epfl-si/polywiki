/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.mvc;

import ch.epfl.kis.polywiki.system.mvc.controller.*;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * FailoverController
 */

@Controller
@RequestMapping("/public/failover.go")
public class FailoverController extends PublicController
{
  // no securityCheck(), it's a public Controller

  @Override
  public String getView() throws Exception
  {
    return "failover";
  }

  @Override
  public String getDefaultViewBase()
  {
    return "page";
  }
}
