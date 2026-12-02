/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.role;

/**
 * A global role assignment: one role name for one user, mapped by
 * hibernate/roleEntry.hbm.xml. Phase 5 of the Appilis ejection: faithful
 * port of com.appilis.core.role.RoleEntry (the jar kept setId
 * package-private; Hibernate gets a public one here).
 */
public class RoleEntry {

  private long _id;
  private long _userId;
  private String _role;

  public long getId() {
    return _id;
  }

  public void setId(long id) {
    _id = id;
  }

  public long getUserId() {
    return _userId;
  }

  public void setUserId(long userId) {
    _userId = userId;
  }

  public String getRole() {
    return _role;
  }

  public void setRole(String role) {
    _role = role;
  }
}
