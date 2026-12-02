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
 * A radio group with one-line or multiple-lines layout. Phase 8 of the
 * Appilis ejection: faithful port of com.appilis.core.form.field.RadioField.
 */
public class RadioField
  extends Field {

  public static final int LAYOUT_ONE_LINE = 1;
  public static final int LAYOUT_MULTIPLE_LINES = 2;

  private Map<String, String> _options = new LinkedHashMap<String, String>();
  private int _layoutStyle = 1;

  public RadioField(String name, String label, boolean required) {
    super(name, label, required);
  }

  @Override
  protected void printBody() throws IOException {
    printStart();
    String value = (String)getValue();
    Set<String> keys = _options.keySet();
    for (String key : keys) {
      String label = _options.get(key);
      _out.print("<input type=\"radio\" name=\"" + _name + "\" value=\"" + key + "\" id=\"" + _name + key + "\"");
      if (key.equals(value)) {
        _out.print(" checked");
      }
      _out.print(">");
      _out.print("<label for=\"" + _name + key + "\"> " + Message.get(label, _locale) + "</label>");
      if (_layoutStyle == 1) {
        _out.print(" ");
        continue;
      }
      if (_layoutStyle != 2) continue;
      _out.print("<br/>");
    }
    printEnd();
  }

  public RadioField addOption(String value, String label) {
    _options.put(value, label);
    return this;
  }

  public RadioField addOptions(String key) {
    String[] labels = Message.getStringArray(key, _locale);
    for (int i = 0; i < labels.length; ++i) {
      addOption(String.valueOf(i + 1), labels[i]);
    }
    return this;
  }

  public int getLayoutStyle() {
    return _layoutStyle;
  }

  public RadioField setLayoutStyle(int layoutStyle) {
    _layoutStyle = layoutStyle;
    return this;
  }

  @Override
  protected void printStart() throws IOException {
    if (isMobile()) {
      _out.print("<tr>");
      printLabel();
      _out.print("</tr>\n");
      _out.print("<tr><td>");
    }
    else {
      if (2 == _layoutStyle) {
        _out.print("<tr valign=\"top\">");
      }
      else {
        _out.print("<tr>");
      }
      printLabel();
      _out.print("<td colspan=\"2\">");
      printPrefix();
    }
  }
}
