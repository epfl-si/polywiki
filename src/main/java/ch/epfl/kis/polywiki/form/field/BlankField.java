/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.form.field;

import java.io.IOException;

/**
 * An empty table row, used for spacing. Phase 8 of the Appilis ejection:
 * faithful port of com.appilis.core.form.field.BlankField.
 */
public class BlankField
  extends Field {

  @Override
  protected void printBody() throws IOException {
    printStart();
    _out.print("");
    printEnd();
  }
}
