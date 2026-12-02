/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.form.field;

import ch.epfl.kis.polywiki.system.Message;

import java.io.IOException;

/**
 * A yes/no radio pair (values "1"/"2"). The labels are resolved in the
 * field initializers, before the form assigns the locale - Message.get
 * falls back to the default locale, like the jar. Phase 8 of the Appilis
 * ejection: faithful port of com.appilis.core.form.field.YesOrNoField.
 */
public class YesOrNoField
  extends Field {

  public static final String VALUE_YES = "1";
  public static final String VALUE_NO = "2";

  private String _labelYes = Message.get("com.appilis.core.form.field.YesOrNoField.yes", getLocale());
  private String _labelNo = Message.get("com.appilis.core.form.field.YesOrNoField.no", getLocale());

  public YesOrNoField(String name, String label, boolean required) {
    super(name, label, required);
  }

  @Override
  public void printBody() throws IOException {
    printStart();
    String value = (String)getValue();
    _out.print("<input type=\"radio\" name=\"" + _name + "\" value=\"" + VALUE_YES + "\"");
    if (value != null && value.equals(VALUE_YES)) {
      _out.print(" checked=\"checked\"");
    }
    _out.print("/> " + _labelYes + " ");
    _out.print("<input type=\"radio\" name=\"" + _name + "\" value=\"" + VALUE_NO + "\"");
    if (value != null && value.equals(VALUE_NO)) {
      _out.print(" checked=\"checked\"");
    }
    _out.print("/> " + _labelNo);
    printEnd();
  }
}
