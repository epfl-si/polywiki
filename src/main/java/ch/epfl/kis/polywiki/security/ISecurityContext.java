/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.security;

import java.security.Principal;

/**
 * The per-request security context. Phase 3 of the Appilis ejection: faithful
 * port of com.appilis.core.security.ISecurityContext.
 */
public interface ISecurityContext {

  boolean isUserInRole(String role);

  Principal getPrincipal();

  String getFootprint();
}
