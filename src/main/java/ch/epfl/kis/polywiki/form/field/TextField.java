/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.form.field;

import java.io.IOException;

/**
 * A single-line text input. Phase 8 of the Appilis ejection: faithful port
 * of com.appilis.core.form.field.TextField.
 */
public class TextField
  extends Field {

  private int _size;
  private int _maxLength = 255;
  private boolean _printValueIfZero = false;

  public TextField(String name, String label, boolean required, int size, int maxLength) {
    super(name, label, required);
    _size = size;
    _maxLength = maxLength;
  }

  @Override
  public void printBody() throws IOException {
    printStart();
    String value = (String)getValue();
    _out.print("<input id=\"" + getId() + "\" type=\"" + getInputType() + "\" name=\"" + getName() + "\"");
    if (_size != 0) {
      _out.print(" size=\"" + _size + "\"");
    }
    if (_maxLength != 0) {
      _out.print(" maxlength=\"" + _maxLength + "\"");
    }
    printCss();
    if (value != null && (_printValueIfZero || !value.equals("0") && !value.equals("0.0"))) {
      _out.print(" value=\"" + getFormattedValue(value) + "\"");
    }
    if (_extraHtml != null) {
      _out.print(" " + _extraHtml);
    }
    _out.print("/>");
    printEnd();
  }

  protected String getFormattedValue(String value) {
    return escapeStringValue(value);
  }

  protected String getInputType() {
    return "text";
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

  public boolean printValueIfZero() {
    return _printValueIfZero;
  }

  public void setPrintValueIfZero(boolean printValueIfZero) {
    _printValueIfZero = printValueIfZero;
  }
}
