/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.form;

import ch.epfl.kis.polywiki.system.*;
import com.appilis.core.form.*;

import jakarta.servlet.jsp.*;

/**
 * WikiForm
 */
public class WikiForm extends Form
{
  public WikiForm(PageContext context)
  {
    super(context);

    hidden("id");

    attribute("label");

    attribute("name")
      .setPrefix(Constants.SITE_BASE_URL_SECURE + "/");

    select("templateId")
        .setFirstOptionEmpty(false)
        .addOptions("wiki.templateId.label")
        .setCssClass("formFieldMedium");

    select("themeId")
        .addOptions("wiki.themeId.label")
        .setCssClass("formFieldMedium");

    attribute("isPublic");
    attribute("description");
  }
}