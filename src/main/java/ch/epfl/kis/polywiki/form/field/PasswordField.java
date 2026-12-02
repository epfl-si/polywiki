/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.form.field;

import java.io.IOException;

/**
 * A password input (echoes the value back, autocomplete off). Phase 8 of
 * the Appilis ejection: faithful port of
 * com.appilis.core.form.field.PasswordField.
 */
public class PasswordField
  extends Field {

  private int _size;
  private int _maxLength;

  public PasswordField(String name, String label, boolean required, int size, int maxLength) {
    super(name, label, required);
    _size = size;
    _maxLength = maxLength;
  }

  @Override
  public void printBody() throws IOException {
    printStart();
    String value = (String)getValue();
    _out.print("<input id=\"" + getId() + "\" type=\"password\" autocomplete=\"off\" name=\"" + getName() + "\"");
    if (_size != 0) {
      _out.print(" size=\"" + _size + "\"");
    }
    if (_maxLength != 0) {
      _out.print(" maxlength=\"" + _maxLength + "\"");
    }
    printCss();
    if (value != null) {
      _out.print(" value=\"" + value + "\"");
    }
    _out.print("/>");
    printEnd();
  }

  public int getSize() {
    return _size;
  }

  public void setSize(int size) {
    _size = size;
  }

  public int getMaxLength() {
    return _maxLength;
  }

  public void setMaxLength(int maxLength) {
    _maxLength = maxLength;
  }
}
