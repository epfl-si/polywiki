/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.form.field;

/**
 * An email input that renders exactly like its parent - the jar overrides
 * getInputType() to return "text" (not "email"), a quirk kept for
 * behavioral identity. Phase 8 of the Appilis ejection: faithful port of
 * com.appilis.core.form.field.EmailField.
 */
public class EmailField
  extends TextField {

  public EmailField(String name, String label, boolean required, int size, int maxLength) {
    super(name, label, required, size, maxLength);
  }

  @Override
  protected String getInputType() {
    return "text";
  }
}
