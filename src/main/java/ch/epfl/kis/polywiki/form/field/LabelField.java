/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.form.field;

import java.io.IOException;

/**
 * A read-only label row printing its value as-is. Phase 8 of the Appilis
 * ejection: faithful port of com.appilis.core.form.field.LabelField.
 */
public class LabelField
  extends Field {

  public LabelField(String name, String label) {
    _name = name;
    _label = label;
  }

  @Override
  public String getFocusFieldName() {
    return null;
  }

  @Override
  public void printBody() throws IOException {
    printStart();
    if (_value != null) {
      _out.print((String)_value);
    }
    printEnd();
  }
}
