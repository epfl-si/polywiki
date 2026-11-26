/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.model;

/**
 * One quota counter of one user for one action. Phase 3 of the Appilis
 * ejection: faithful port of com.appilis.core.model.app.Quota.
 */
public class Quota extends BusinessObject {

  private long _userId;
  private String _action;
  private int _count;

  public long getUserId() {
    return _userId;
  }

  public void setUserId(long userId) {
    _userId = userId;
  }

  public String getAction() {
    return _action;
  }

  public void setAction(String action) {
    _action = action;
  }

  public int getCount() {
    return _count;
  }

  public void setCount(int count) {
    _count = count;
  }
}
