/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.form;

import com.appilis.core.form.*;

import jakarta.servlet.jsp.*;

/**
 * WikiAdvancedForm
 */
public class WikiAdvancedForm extends Form
{
  public WikiAdvancedForm(PageContext context)
  {
    super(context);

    hidden("id");

    attribute("contactEmail")
        .setAdvice("wiki.contactEmail.advice");

    attribute("head")
        .setAdvice("wiki.head.advice");

    attribute("footer")
        .setAdvice("wiki.footer.advice");
  }
}