/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.form;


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

    textArea("head")
        .setAdvice("wiki.head.advice");

    textArea("footer")
        .setAdvice("wiki.footer.advice");
  }
}