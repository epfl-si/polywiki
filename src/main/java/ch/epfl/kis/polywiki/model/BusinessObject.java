/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.model;

import ch.epfl.kis.polywiki.util.StringUtil;

import java.io.Serializable;

/**
 * Base class of the persistent business objects: synthetic id plus the equals/hashCode contract on it.
 */
public abstract class BusinessObject
  implements Cloneable,
  Serializable {

  private long _id;

  public long getId() {
    return _id;
  }

  public void setId(long id) {
    _id = id;
  }

  public final String getObjectType() {
    return StringUtil.lowerCaseFirstChar(this.getClass().getSimpleName());
  }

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
    long otherId = ((BusinessObject)other).getId();
    return _id == otherId;
  }

  public int hashCode() {
    return Long.valueOf(_id).hashCode();
  }

  public String toString() {
    return "[id = " + _id + ", class = " + this.getClass().getName() + "]";
  }

  public Object clone() throws CloneNotSupportedException {
    return super.clone();
  }
}
