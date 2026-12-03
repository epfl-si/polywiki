/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.security;

import java.security.Principal;

/**
 * The per-request security context.
 */
public interface ISecurityContext {

  boolean isUserInRole(String role);

  Principal getPrincipal();

  String getFootprint();
}
