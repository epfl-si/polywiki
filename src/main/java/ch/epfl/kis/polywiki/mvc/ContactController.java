/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.mvc;

import ch.epfl.kis.polywiki.system.mvc.controller.*;

/**
 * ContactController
 */

public class ContactController extends PageController
{
  // no securityCheck(), it's a public Controller

  @Override
  public String getView() throws Exception
  {
    return getLocale().toString() + "/public/contact";
  }
}