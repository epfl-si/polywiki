/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.form.field;

import ch.epfl.kis.polywiki.system.Message;

import java.io.IOException;

/**
 * A single checkbox. Phase 8 of the Appilis ejection: faithful port of
 * com.appilis.core.form.field.CheckboxField.
 */
public class CheckboxField
  extends Field {

  public CheckboxField(String name, String label, boolean required) {
    super(name, label, required);
  }

  @Override
  protected void printBody() throws IOException {
    printStart();
    _out.print("<input id=\"" + getId() + "\" name=\"" + _name + "\" type=\"checkbox\" value=\"true\"");
    boolean checked = Boolean.parseBoolean((String)getValue());
    if (checked) {
      _out.print(" checked=\"checked\"");
    }
    printCss();
    _out.print("/>");
    printEnd();
  }

  @Override
  protected void printSuffix() throws IOException {
    if (_suffix != null) {
      _out.print("<label for=\"" + getId() + "\"> ");
      _out.print(Message.get(_suffix, _locale));
      _out.print("</label>");
    }
  }
}
