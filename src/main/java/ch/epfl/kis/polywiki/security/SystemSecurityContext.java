/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.security;

import java.security.Principal;

import ch.epfl.kis.polywiki.model.BaseUser;

/**
 * The all-powerful context for background tasks (mail digests, quotas,
 * scheduled jobs): every role check passes. Phase 3 of the Appilis ejection:
 * faithful port of com.appilis.core.security.SystemSecurityContext.
 */
public final class SystemSecurityContext implements ISecurityContext {

  public static final String SYSTEM_USERNAME = "system";

  private SystemPrincipal _principal = new SystemPrincipal();

  public SystemSecurityContext() {
    _principal.setUsername(SYSTEM_USERNAME);
  }

  @Override
  public boolean isUserInRole(String role) {
    return true;
  }

  @Override
  public Principal getPrincipal() {
    return _principal;
  }

  @Override
  public String getFootprint() {
    return SYSTEM_USERNAME;
  }

  private static class SystemPrincipal extends BaseUser {

    private SystemPrincipal() {
    }

    @Override
    public String getName() {
      return SYSTEM_USERNAME;
    }
  }
}
