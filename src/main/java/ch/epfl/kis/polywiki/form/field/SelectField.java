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
 * A select box; option labels go through Message.get at print time.
 * Phase 8 of the Appilis ejection: faithful port of
 * com.appilis.core.form.field.SelectField.
 */
public class SelectField
  extends Field {

  private Map<String, String> _options = new LinkedHashMap<String, String>();
  private int _size;
  private boolean _firstOptionEmpty = true;

  public SelectField(String name, String label, boolean required) {
    super(name, label, required);
  }

  @Override
  public void printBody() throws IOException {
    printStart();
    String value = (String)getValue();
    _out.print("<select id=\"" + getId() + "\" name=\"" + getName() + "\"");
    if (_size > 1) {
      _out.print(" size=\"" + _size + "\"");
    }
    printCss();
    _out.print(">");
    if (_firstOptionEmpty) {
      _out.print("<option></option>");
    }
    Set<String> keys = _options.keySet();
    for (String key : keys) {
      String label = _options.get(key);
      _out.print("<option value=\"" + key + "\"");
      if (key.equals(value)) {
        _out.print(" selected=\"selected\"");
      }
      _out.print(">");
      _out.print(Message.get(label, _locale));
      _out.print("</option>");
    }
    _out.print("</select>");
    printEnd();
  }

  public SelectField addOption(String value, String label) {
    _options.put(value, label);
    return this;
  }

  public SelectField addOptions(String key) {
    String[] labels = Message.getStringArray(key, _locale);
    for (int i = 0; i < labels.length; ++i) {
      addOption(String.valueOf(i + 1), labels[i]);
    }
    return this;
  }

  public Map<String, String> getOptions() {
    return _options;
  }

  public void setOptions(Map<String, String> options) {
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

  public SelectField setFirstOptionEmpty(boolean firstOptionEmpty) {
    _firstOptionEmpty = firstOptionEmpty;
    return this;
  }
}
