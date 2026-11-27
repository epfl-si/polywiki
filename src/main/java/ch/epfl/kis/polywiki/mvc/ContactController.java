/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.mvc;

import ch.epfl.kis.polywiki.system.mvc.controller.*;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * ContactController
 */

@Controller
@RequestMapping("/public/contact.go")
public class ContactController extends PageController
{
  // no securityCheck(), it's a public Controller

  @Override
  public String getView() throws Exception
  {
    return getLocale().toString() + "/public/contact";
  }

  @Override
  public String getDefaultViewBase()
  {
    return "locale";
  }

  @Override
  public String getDefaultTitle()
  {
    return "common.contact";
  }

  @Override
  public String[] getDefaultNavigation()
  {
    return new String[] { "common.contact" };
  }
}
