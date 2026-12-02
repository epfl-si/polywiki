/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.form.field;

import ch.epfl.kis.polywiki.system.Message;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * A select box with an adjacent checkbox (two request inputs). Unlike
 * {@link SelectField} the option labels print verbatim. Phase 8 of the
 * Appilis ejection: faithful port of
 * com.appilis.core.form.field.SelectWithCheckboxField.
 */
public class SelectWithCheckboxField
  extends Field {

  private Map _options;
  private int _size;
  private boolean _firstOptionEmpty = true;
  private String _checkboxName;
  private String _checkboxLabel;

  public SelectWithCheckboxField(String selectName, String selectLabel, String checkboxName, String checkboxLabel, boolean required) {
    super(selectName, selectLabel, required);
    _checkboxName = checkboxName;
    _checkboxLabel = checkboxLabel;
  }

  @Override
  public String[] getInputs() {
    return new String[] {_name, _checkboxName};
  }

  @Override
  public void printBody() throws IOException {
    printStart();
    Map values = getValues();
    String selectValue = (String)values.get(getName());
    String checkBoxValue = (String)values.get(_checkboxName);
    _out.print("<select id=\"" + getId() + "\" name=\"" + getName() + "\"");
    if (_size > 1) {
      _out.print(" size=\"" + _size + "\"");
    }
    printCss();
    _out.print(">");
    if (_firstOptionEmpty) {
      _out.print("<option></option>");
    }
    if (_options == null) {
      _out.print("</select>");
      printCheckBox(checkBoxValue);
      printEnd();
      return;
    }
    Set keys = _options.keySet();
    for (Object object : keys) {
      String key = (String)object;
      String label = (String)_options.get(key);
      _out.print("<option value=\"" + key + "\"");
      if (key.equals(selectValue)) {
        _out.print(" selected=\"selected\"");
      }
      _out.print(">");
      _out.print(label);
      _out.print("</option>");
    }
    _out.print("</select>");
    printCheckBox(checkBoxValue);
    printEnd();
  }

  private void printCheckBox(String checkboxValue) throws IOException {
    _out.print(" <input type=\"checkbox\" id=\"" + _checkboxName + "\" name=\"" + _checkboxName + "\" value=\"true\"");
    if (checkboxValue != null && !checkboxValue.equals("false")) {
      _out.print(" checked=\"checked\"");
    }
    _out.print("/> <label for=\"" + _checkboxName + "\">" + Message.get(_checkboxLabel, _locale) + "</label>");
  }

  public void addOption(String value, String label) {
    if (_options == null) {
      _options = new LinkedHashMap();
    }
    _options.put(value, label);
  }

  public Map getOptions() {
    return _options;
  }

  public void setOptions(Map options) {
    _options = options;
  }

  public int getSize() {
    return _size;
  }

  public void setSize(int size) {
    _size = size;
  }

  public boolean isFirstOptionEmpty() {
    return _firstOptionEmpty;
  }

  public void setFirstOptionEmpty(boolean firstOptionEmpty) {
    _firstOptionEmpty = firstOptionEmpty;
  }
}
