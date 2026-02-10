/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.form;

import com.appilis.core.form.*;
import com.appilis.core.form.field.*;

import jakarta.servlet.jsp.*;

/**
 * SubscriptionForm
 */
public class SubscriptionForm extends Form
{
  public SubscriptionForm(PageContext context)
  {
    super(context);

    hidden("wikiId");

    hidden("pageId");

    radio("typeId", null, true)
        .addOptions("subscription.typeId.label")
        .setLayoutStyle(RadioField.LAYOUT_MULTIPLE_LINES);

    attribute("comments");

    attribute("email");
  }
}