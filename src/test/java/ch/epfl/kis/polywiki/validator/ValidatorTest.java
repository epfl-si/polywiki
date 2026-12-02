/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.validator;

import java.util.HashMap;
import java.util.Map;

import ch.epfl.kis.polywiki.test.BaseTest;

/**
 * Reject/accept test harness for validators.
 *
 * Port of the jar com.appilis.core.validator.ValidatorTest during the
 * Appilis ejection (phase 9); behavior unchanged, it now extends the
 * polywiki BaseTest and exercises the polywiki Validator.
 */
public abstract class ValidatorTest extends BaseTest {

  private String _validatingAttribute;
  private int _mode = 0;

  protected abstract Validator getValidator(Map<String, Object> values, int mode);

  protected void setValidatingAttribute(String attribute) {
    _validatingAttribute = attribute;
  }

  public void rejectEmpty() {
    reject("");
    reject(" ");
    reject("     ");
    reject(null);
  }

  public void reject(String value) {
    HashMap<String, Object> values = new HashMap<String, Object>();
    values.put(_validatingAttribute, value);
    Validator validator = getValidator(values, _mode);
    if (!validator.isValidatedAttribute(_validatingAttribute)) {
      throw new RuntimeException(_validatingAttribute + " is not a validated attribute");
    }
    String error = validator.getError(_validatingAttribute);
    if (error == null) {
      throw new RuntimeException("Value " + value + " was accepted but should not");
    }
    debug("Value " + value + " for attribute " + _validatingAttribute + " properly rejected : " + error);
  }

  public void accept(String value) {
    HashMap<String, Object> values = new HashMap<String, Object>();
    values.put(_validatingAttribute, value);
    Validator validator = getValidator(values, _mode);
    if (!validator.isValidatedAttribute(_validatingAttribute)) {
      throw new RuntimeException(_validatingAttribute + " is not a validated attribute");
    }
    String error = validator.getError(_validatingAttribute);
    if (error != null) {
      throw new RuntimeException("Value " + value + " is not accepted but should be : " + error);
    }
  }

  public void accept(String value, String shouldBe) {
    HashMap<String, Object> values = new HashMap<String, Object>();
    values.put(_validatingAttribute, value);
    Validator validator = getValidator(values, _mode);
    if (!validator.isValidatedAttribute(_validatingAttribute)) {
      throw new RuntimeException(_validatingAttribute + " is not a validated attribute");
    }
    String error = validator.getError(_validatingAttribute);
    if (error != null) {
      throw new RuntimeException("Value " + value + " is not accepted but should be : " + error);
    }
    String formatted = validator.getValueAsString(_validatingAttribute);
    if (!shouldBe.equals(formatted)) {
      throw new RuntimeException("Value should be " + shouldBe + " but is : " + formatted);
    }
  }
}
