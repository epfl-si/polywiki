/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.form.field;

import java.io.IOException;

/**
 * A file input with an adjacent checkbox (two request inputs). The
 * unquoted HTML attribute syntax is from the jar. Phase 8 of the Appilis
 * ejection: faithful port of com.appilis.core.form.field.FileWithCheckboxField.
 */
public class FileWithCheckboxField
  extends Field {

  protected int _size;
  protected String _checkboxName;
  protected String _checkboxLabel;

  public FileWithCheckboxField(String fileName, String fileLabel, String checkboxName, String checkboxLabel, boolean required, int size) {
    super(fileName, fileLabel, required);
    _checkboxName = checkboxName;
    _checkboxLabel = checkboxLabel;
    _size = size;
  }

  @Override
  public void printBody() throws IOException {
    printStart();
    _out.print("<input id=\"" + getId() + "\" type=file name=" + getName());
    if (_size != 0) {
      _out.print(" size=" + _size);
    }
    printCss();
    _out.print(">");
    String checkBoxValue = (String)getValues().get(_checkboxName);
    printCheckBox(checkBoxValue);
    printEnd();
  }

  protected void printCheckBox(String checkboxValue) throws IOException {
    _out.print(" <input type=checkbox value=true id=" + _checkboxName + " name=" + _checkboxName);
    if (checkboxValue != null && !checkboxValue.equals("false")) {
      _out.print(" checked");
    }
    _out.print("> <label for=" + _checkboxName + ">" + _checkboxLabel + "</label>");
  }

  @Override
  public String[] getInputs() {
    return new String[] {_name, _checkboxName};
  }

  public int getSize() {
    return _size;
  }

  public void setSize(int size) {
    _size = size;
  }
}
