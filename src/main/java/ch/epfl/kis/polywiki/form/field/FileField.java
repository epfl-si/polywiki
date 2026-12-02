/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.form.field;

import java.io.IOException;

/**
 * A file upload input (the form switches to multipart encoding). Phase 8
 * of the Appilis ejection: faithful port of
 * com.appilis.core.form.field.FileField.
 */
public class FileField
  extends Field {

  private int _size;

  public FileField(String name, String label, boolean required, int size) {
    super(name, label, required);
    _size = size;
  }

  @Override
  public void printBody() throws IOException {
    printStart();
    _out.print("<input id=\"" + getId() + "\" type=\"file\" name=\"" + getName() + "\"");
    if (_size != 0) {
      _out.print(" size=\"" + _size + "\"");
    }
    printCss();
    _out.print("/>");
    printEnd();
  }

  public int getSize() {
    return _size;
  }

  public void setSize(int size) {
    _size = size;
  }
}
