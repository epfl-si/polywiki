/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.mvc;

import com.appilis.core.mvc.controller.*;

/**
 * FailoverController
 */

public class FailoverController extends PublicController
{
  // no securityCheck(), it's a public Controller

  @Override
  public String getView() throws Exception
  {
    return "failover";
  }
}