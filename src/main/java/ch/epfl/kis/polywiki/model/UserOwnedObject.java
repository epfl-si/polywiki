/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.model;

import java.util.Date;

/**
 * A business object owned by a user. Phase 2 of the Appilis ejection: faithful
 * port of com.appilis.core.model.UserOwnedObject.
 */
public class UserOwnedObject extends BusinessObject {

  private long _userId;
  private Date _created;
  private String _createdFootprint;

  public long getUserId() {
    return this._userId;
  }

  public void setUserId(long userId) {
    this._userId = userId;
  }

  public Date getCreated() {
    return this._created;
  }

  public void setCreated(Date created) {
    this._created = created;
  }

  public String getCreatedFootprint() {
    return this._createdFootprint;
  }

  public void setCreatedFootprint(String createdFootprint) {
    this._createdFootprint = createdFootprint;
  }

  @Override
  public String toString() {
    return "[id = " + this.getId() + ", userId = " + this._userId + ", class = " + this.getClass() + "]";
  }
}
