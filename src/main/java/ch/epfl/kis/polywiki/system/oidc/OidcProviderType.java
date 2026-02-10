/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2025
 */

package ch.epfl.kis.polywiki.system.oidc;

/**
 * Énumération des types de providers OIDC supportés.
 */
public enum OidcProviderType
{
  /**
   * Microsoft Entra ID (Azure AD) - pour les utilisateurs EPFL.
   */
  ENTRA_ID,

  /**
   * edu-ID (Switch) - pour les utilisateurs guests.
   */
  EDU_ID
}


