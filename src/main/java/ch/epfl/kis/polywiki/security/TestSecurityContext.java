/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.security;

import java.security.Principal;

/**
 * A programmable context for test cases (and for the OIDC filters, which set
 * the principal explicitly after a successful token validation). Phase 3 of
 * the Appilis ejection: faithful port of
 * com.appilis.core.security.TestSecurityContext.
 */
public class TestSecurityContext implements ISecurityContext {

  private String _username;
  private long _userId;
  private String _roles;
  private String _footprint;
  private Principal _principal;

  public TestSecurityContext() {
    _principal = new TestPrincipal();
  }

  public TestSecurityContext(String username, long userId, String roles, String footprint) {
    _username = username;
    _userId = userId;
    _roles = roles;
    _footprint = footprint;
    _principal = new TestPrincipal(username);
  }

  @Override
  public boolean isUserInRole(String role) {
    return _roles != null && _roles.lastIndexOf(role) != -1;
  }

  @Override
  public Principal getPrincipal() {
    return _principal;
  }

  public TestSecurityContext setPrincipal(Principal principal) {
    _principal = principal;
    return this;
  }

  public String getUsername() {
    return _username;
  }

  public TestSecurityContext setUsername(String username) {
    _username = username;
    return this;
  }

  @Override
  public String getFootprint() {
    return _footprint;
  }

  public TestSecurityContext setFootprint(String footprint) {
    _footprint = footprint;
    return this;
  }

  public long getUserId() {
    return _userId;
  }

  public TestSecurityContext setUserId(long userId) {
    _userId = userId;
    return this;
  }

  public String getRoles() {
    return _roles;
  }

  public TestSecurityContext setRoles(String roles) {
    _roles = roles;
    return this;
  }

  private static class TestPrincipal implements Principal {

    private String _name;

    public TestPrincipal() {
    }

    public TestPrincipal(String name) {
      _name = name;
    }

    @Override
    public String getName() {
      return _name;
    }

    public void setName(String name) {
      _name = name;
    }
  }
}
