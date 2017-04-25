/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.mvc;

import com.appilis.core.mvc.controller.*;

/**
 * ContactController
 */
@ControllerMeta
    (
        viewBase = "locale",
        path = "/public/contact.go",
        title = "common.contact",
        navigation = "common.contact"
    )
public class ContactController extends PageController
{
  // no securityCheck(), it's a public Controller

  @Override
  public String getView() throws Exception
  {
    return getLocale().toString() + "/public/contact";
  }
}