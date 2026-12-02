/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.form.field;

import jakarta.servlet.http.HttpServletRequest;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * A two-column checkbox grid backed by a "0101…" bitmap string. Phase 8 of
 * the Appilis ejection: faithful port of
 * com.appilis.core.form.field.CheckboxesField.
 */
public class CheckboxesField
  extends Field {

  private Map<String, String> _options;

  public CheckboxesField(String name) {
    _name = name;
  }

  @Override
  protected void printBody() throws IOException {
    _out.print("<tr><td colspan=\"2\">");
    _out.println("<table width=\"100%\" cellspacing=\"0\">");
    _out.println("<tr><td width=\"50%\" nowrap=\"nowrap\">");
    int size = _options.size();
    int middle = (int)Math.ceil((float)size / 2.0f);
    int i = 0;
    boolean split = false;
    transformValue();
    String[] value = (String[])getValue();
    HashMap valueMap = null;
    if (value != null) {
      valueMap = new HashMap();
      for (String string : value) {
        valueMap.put(string, null);
      }
    }
    Set<String> optionValues = _options.keySet();
    for (Object e : optionValues) {
      String optionValue = (String)e;
      String optionLabel = _options.get(optionValue);
      if (i == middle && !split) {
        _out.print("</td><td nowrap=\"nowrap\">");
        split = true;
      }
      _out.print("<input type=\"checkbox\" name=\"" + _name + "\" value=\"" + (i + 1) + "\"");
      if (valueMap != null && valueMap.containsKey(String.valueOf(i + 1))) {
        _out.println(" checked=\"checked\"");
      }
      _out.print("/> " + optionLabel + "<br/>");
      ++i;
    }
    _out.print("</td></tr></table>");
    _out.println("</td>");
    printEnd();
  }

  public Map<String, String> getOptions() {
    return _options;
  }

  public void setOptions(Map<String, String> options) {
    _options = options;
  }

  public static Object requestToValue(HttpServletRequest request, String parameter) {
    String[] parameterValues = request.getParameterValues(parameter);
    if (parameterValues == null) {
      return null;
    }
    HashMap parameterMap = new HashMap();
    int max = 0;
    for (int i = 0; i < parameterValues.length; ++i) {
      int value = Integer.parseInt(parameterValues[i]);
      if (value > max) {
        max = value;
      }
      parameterMap.put(i, null);
    }
    StringBuilder result = new StringBuilder(max);
    for (int i = 1; i <= max; ++i) {
      if (parameterMap.containsKey(i)) {
        result.append('1');
        continue;
      }
      result.append('0');
    }
    return result.toString();
  }

  private void transformValue() {
    if (_value != null && _value instanceof String) {
      String value = (String)_value;
      int length = value.length();
      int count = 0;
      ArrayList<String> result = new ArrayList<String>();
      for (int i = 0; i < length; ++i) {
        if (value.charAt(i) != '1') continue;
        result.add(String.valueOf(i + 1));
        ++count;
      }
      _value = result.toArray(new String[count]);
    }
  }
}
