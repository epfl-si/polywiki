/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.form.field;

import ch.epfl.kis.polywiki.system.Message;

import java.io.IOException;

/**
 * A section header row. Phase 8 of the Appilis ejection: faithful port of
 * com.appilis.core.form.field.SectionField.
 */
public class SectionField
  extends Field {

  public SectionField(String name, String label) {
    super(name, label, false);
  }

  @Override
  protected void printBody() throws IOException {
    getForm().printSectionLine(Message.get(_label, _locale));
  }
}
