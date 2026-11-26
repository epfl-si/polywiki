/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.model;

/**
 * One perm flag of one user (the PermService cache is keyed by userId).
 * Phase 3 of the Appilis ejection: faithful port of
 * com.appilis.core.model.app.Perm.
 */
public class Perm extends BusinessObject {

  public static final String PERM_ADMIN_AREA = "a6AdminArea";

  private long _userId;
  private String _name;
  private boolean _value;

  public long getUserId() {
    return _userId;
  }

  public void setUserId(long userId) {
    _userId = userId;
  }

  public String getName() {
    return _name;
  }

  public void setName(String name) {
    _name = name;
  }

  public boolean getValue() {
    return _value;
  }

  public void setValue(boolean value) {
    _value = value;
  }
}
