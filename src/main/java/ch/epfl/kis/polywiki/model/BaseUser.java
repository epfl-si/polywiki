/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.model;

import java.security.Principal;

/**
 * The base of the user hierarchy: username/password plus the failed-login
 * counter, and the Principal contract for the security contexts. Polywiki's
 * concrete {@link User} extends BusinessObject directly (it always has), so
 * this class serves the security layer (SystemSecurityContext principal,
 * PermService/QuotaService APIs). Phase 3 of the Appilis ejection: faithful
 * port of com.appilis.core.model.app.BaseUser.
 */
public class BaseUser extends BusinessObject implements Principal {

  private String _username;
  private String _password;
  private int _failedLogins;

  public String getUsername() {
    return _username;
  }

  public void setUsername(String username) {
    _username = username;
  }

  public String getPassword() {
    return _password;
  }

  public void setPassword(String password) {
    _password = password;
  }

  @Override
  public String getName() {
    return getUsername();
  }

  public int getFailedLogins() {
    return _failedLogins;
  }

  public void setFailedLogins(int failedLogins) {
    _failedLogins = failedLogins;
  }
}
