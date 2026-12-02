/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.model;

import java.util.Date;

/**
 * A {@link BusinessObject} owned by a user, with creation tracking.
 * Phase 8 of the Appilis ejection: faithful port of
 * com.appilis.core.model.UserOwnedObject.
 */
public class UserOwnedObject
  extends BusinessObject {

  private long _userId;
  private Date _created;
  private String _createdFootprint;

  public long getUserId() {
    return _userId;
  }

  public void setUserId(long userId) {
    _userId = userId;
  }

  public Date getCreated() {
    return _created;
  }

  public void setCreated(Date created) {
    _created = created;
  }

  public String getCreatedFootprint() {
    return _createdFootprint;
  }

  public void setCreatedFootprint(String createdFootprint) {
    _createdFootprint = createdFootprint;
  }

  @Override
  public String toString() {
    return "[id = " + getId() + ", userId = " + _userId + ", class = " + this.getClass() + "]";
  }
}
