/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2025
 */

package ch.epfl.kis.polywiki.system.oidc;

import java.net.URI;

/**
 * Interface définissant la configuration d'un provider OIDC.
 * Chaque provider (Entra ID, edu-ID) implémente cette interface
 * pour fournir sa configuration spécifique.
 */
public interface OidcProviderConfig
{
  /**
   * Retourne le type de provider.
   *
   * @return le type de provider OIDC.
   */
  OidcProviderType getProviderType();

  /**
   * Retourne le client ID (application ID) enregistré auprès du provider.
   *
   * @return le client ID.
   */
  String getClientId();

  /**
   * Retourne le client secret.
   *
   * @return le client secret.
   */
  String getClientSecret();

  /**
   * Retourne l'URI de redirection après authentification.
   *
   * @return l'URI de redirection.
   */
  String getRedirectUri();

  /**
   * Retourne le chemin du callback (relatif au contexte).
   *
   * @return le chemin du callback (ex: "/auth/oidc/callback").
   */
  String getCallbackPath();

  /**
   * Retourne les scopes OAuth 2.0 demandés.
   *
   * @return les scopes séparés par des espaces.
   */
  String getScopes();

  /**
   * Retourne l'issuer (émetteur) du provider OIDC.
   *
   * @return l'issuer.
   */
  String getIssuer();

  /**
   * Retourne l'endpoint d'autorisation OAuth 2.0.
   *
   * @return l'URI de l'endpoint d'autorisation.
   */
  URI getAuthorizationEndpoint();

  /**
   * Retourne l'endpoint d'échange de token OAuth 2.0.
   *
   * @return l'URI de l'endpoint de token.
   */
  URI getTokenEndpoint();

  /**
   * Retourne l'URI des clés publiques JWKS pour la validation des tokens.
   *
   * @return l'URI du JWKS.
   */
  URI getJwksUri();

  /**
   * Retourne le préfixe pour les attributs de session.
   * Permet de distinguer les attributs de session entre les différents providers.
   *
   * @return le préfixe des attributs de session (ex: "OIDC_", "EDUID_").
   */
  String getSessionAttributePrefix();

  /**
   * Retourne le nom du claim contenant l'identifiant unique de l'utilisateur.
   *
   * @return le nom du claim (ex: "uniqueid", "sub").
   */
  String getClaimUniqueId();

  /**
   * Retourne le nom du claim contenant le username.
   *
   * @return le nom du claim (ex: "gaspar", "preferred_username").
   */
  String getClaimUsername();

  /**
   * Indique si ce provider est utilisé pour les guests.
   *
   * @return true si c'est un provider pour guests, false sinon.
   */
  boolean isGuestProvider();
}
