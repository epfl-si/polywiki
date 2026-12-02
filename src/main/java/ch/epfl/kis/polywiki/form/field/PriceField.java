/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.form.field;

import ch.epfl.kis.polywiki.service.BaseFormatter;
import ch.epfl.kis.polywiki.system.Message;
import ch.epfl.kis.polywiki.util.NumberUtil;

/**
 * A price input rendering its value through the locale price format.
 * Phase 8 of the Appilis ejection: faithful port of
 * com.appilis.core.form.field.PriceField.
 */
public class PriceField
  extends TextField {

  public PriceField(String name, String label, boolean required, int size, int maxLength) {
    super(name, label, required, size, maxLength);
  }

  @Override
  protected String getFormattedValue(String value) {
    char[] decimalSeparators = Message.getCharArray("appilis.price.decimalSeparator.allowed", getLocale());
    double valueDouble = NumberUtil.parseDoubleLenient(value, decimalSeparators, -1.0);
    if (valueDouble == -1.0) {
      return escapeStringValue(value);
    }
    return BaseFormatter.price(valueDouble, true, false, getLocale());
  }
}
