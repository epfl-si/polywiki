/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.mvc;

import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.system.mvc.controller.*;

/**
 * ControllerFilter for setting the correct wiki template.
 */
public class TemplateControllerFilter implements ControllerFilter
{
  @Override
  public void afterExecute(Controller controller)
  {
    Wiki wiki = (Wiki) controller.getAttribute("wiki");

    // we override the template only if there is a wiki and the controller has not put a veto
    if (wiki != null && controller.getAttribute(Controller.ATTRIBUTE_TEMPLATE_NO_OVERRIDE) == null)
    {
      String template = null;

      int templateId = wiki.getTemplateId();

      switch (templateId)
      {
      case 1:
        template = "standard/wiki";
        break;
      case 2:
        template = "web2010/index";
        break;
      }

      controller.setAttribute(Controller.ATTRIBUTE_TEMPLATE, template);
    }
  }
}