/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.model;

import java.io.Serializable;

import ch.epfl.kis.polywiki.util.StringUtil;

/**
 * The base of every persisted business object. Phase 2 of the Appilis
 * ejection: faithful port of com.appilis.core.model.BusinessObject. Living in
 * the model package means every polywiki model rebases onto it without any
 * source change (same-package classes win over wildcard imports). The
 * {@link Attribute} field-validation annotation stays on the jar while the jar
 * Validator reads it reflectively.
 */
public abstract class BusinessObject implements Cloneable, Serializable {

  public static final int TYPE_TEXT = 0;
  public static final int TYPE_BIG_TEXT = 1;
  public static final int TYPE_BOOLEAN = 2;
  public static final int TYPE_ALPHA = 3;
  public static final int TYPE_ALPHANUMERIC = 4;
  public static final int TYPE_INT = 5;
  public static final int TYPE_INT_ENUM = 6;
  public static final int TYPE_LONG = 7;
  public static final int TYPE_PRICE_DOUBLE = 8;
  public static final int TYPE_ALLOWED_VALUES = 9;
  public static final int TYPE_URL = 10;
  public static final int TYPE_HOSTNAME = 11;
  public static final int TYPE_EMAIL = 12;
  public static final int TYPE_PHONE = 13;

  private long _id;

  public long getId() {
    return this._id;
  }

  public void setId(long id) {
    this._id = id;
  }

  public final String getObjectType() {
    return StringUtil.lowerCaseFirstChar(this.getClass().getSimpleName());
  }

  @Override
  public boolean equals(Object other) {
    if (other == null) {
      return false;
    }
    if (this == other) {
      return true;
    }
    if (other.getClass() != this.getClass()) {
      return false;
    }
    long otherId = ((BusinessObject) other).getId();
    return this._id == otherId;
  }

  @Override
  public int hashCode() {
    return Long.valueOf(this._id).hashCode();
  }

  @Override
  public String toString() {
    return "[id = " + this._id + ", class = " + this.getClass().getName() + "]";
  }

  @Override
  public Object clone() throws CloneNotSupportedException {
    return super.clone();
  }
}
