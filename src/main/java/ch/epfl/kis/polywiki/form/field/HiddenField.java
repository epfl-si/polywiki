/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.form.field;

import java.io.IOException;

/**
 * A hidden input, never focusable. Phase 8 of the Appilis ejection:
 * faithful port of com.appilis.core.form.field.HiddenField.
 */
public class HiddenField
  extends Field {

  public HiddenField(String name) {
    _name = name;
  }

  @Override
  public String getFocusFieldName() {
    return null;
  }

  @Override
  public void printBody() throws IOException {
    if (_value != null) {
      _out.print("<input type=\"hidden\" name=\"" + _name + "\" value=\"" + escapeStringValue((String)_value) + "\"/>");
    }
  }
}
