/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2025
 */

package ch.epfl.kis.polywiki.mvc.auth;

import ch.epfl.kis.polywiki.system.oidc.*;
import com.nimbusds.oauth2.sdk.*;
import com.nimbusds.oauth2.sdk.id.ClientID;
import com.nimbusds.oauth2.sdk.id.State;
import com.nimbusds.oauth2.sdk.pkce.CodeChallenge;
import com.nimbusds.oauth2.sdk.pkce.CodeChallengeMethod;
import com.nimbusds.oauth2.sdk.pkce.CodeVerifier;
import com.nimbusds.openid.connect.sdk.Nonce;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.net.URI;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Helper class pour l'initiation du flow OIDC.
 * Fournit des méthodes statiques pour initier l'authentification avec différents providers OIDC.
 */
public class OidcInitiateController
{
  private static final Logger _log = LogManager.getLogger(OidcInitiateController.class);

  /**
   * Retourne la configuration pour un provider donné.
   *
   * @param providerType le type de provider.
   * @return la configuration du provider.
   */
  public static OidcProviderConfig getConfigForProvider(OidcProviderType providerType)
  {
    if (providerType == null)
    {
      throw new IllegalArgumentException("Provider type cannot be null");
    }

    switch (providerType)
    {
      case ENTRA_ID:
        return new EntraIdConfig();
      case EDU_ID:
        return new EduIdConfig();
      default:
        throw new IllegalArgumentException("Unknown provider type: " + providerType);
    }
  }

  /**
   * Initie le flow OIDC pour un provider donné.
   *
   * @param config la configuration du provider OIDC.
   * @param request la requête HTTP.
   * @param response la réponse HTTP.
   * @param originalUrl l'URL originale vers laquelle rediriger après authentification.
   * @throws IOException en cas d'erreur d'I/O.
   */
  public static void initiateOidcFlow(
      OidcProviderConfig config,
      HttpServletRequest request,
      HttpServletResponse response,
      String originalUrl) throws IOException
  {
    try
    {
      HttpSession session = request.getSession();

      // Generate state, nonce, and PKCE verifier
      State state = new State();
      Nonce nonce = new Nonce();
      CodeVerifier codeVerifier = new CodeVerifier();
      CodeChallenge codeChallenge = CodeChallenge.compute(CodeChallengeMethod.S256, codeVerifier);

      // Store in session with provider-specific prefix
      session.setAttribute(config.getSessionAttributePrefix() + "STATE", state.getValue());
      session.setAttribute(config.getSessionAttributePrefix() + "NONCE", nonce.getValue());
      session.setAttribute(config.getSessionAttributePrefix() + "CODE_VERIFIER", codeVerifier.getValue());

      // Store original URL for redirect after login
      _log.debug("OidcInitiateController: originalUrl parameter received: " +
                (originalUrl != null ? "'" + originalUrl + "'" : "null"));
      
      if (originalUrl == null || originalUrl.isEmpty() || "null".equals(originalUrl))
      {
        originalUrl = request.getContextPath() + "/";
        _log.debug("OidcInitiateController: originalUrl was null/empty, using default: " + originalUrl);
      }
      String attrName = config.getSessionAttributePrefix() + "ORIGINAL_URL";
      session.setAttribute(attrName, originalUrl);
      _log.debug("OidcInitiateController: stored originalUrl in session as '" + attrName + "': " + originalUrl);

      // Build authorization request
      Scope scope = Scope.parse(config.getScopes());
      AuthorizationRequest authRequest = new AuthorizationRequest.Builder(
          new ResponseType(ResponseType.Value.CODE),
          new ClientID(config.getClientId()))
          .scope(scope)
          .state(state)
          .redirectionURI(URI.create(config.getRedirectUri()))
          .endpointURI(config.getAuthorizationEndpoint())
          .codeChallenge(codeVerifier, CodeChallengeMethod.S256)
          .customParameter("nonce", nonce.getValue())
          .build();

      // Redirect to OIDC provider
      URI authUri = authRequest.toURI();
      _log.debug("Redirecting to " + config.getProviderType() + " for authentication");
      response.sendRedirect(authUri.toString());
    }
    catch (Exception e)
    {
      _log.error("Failed to initiate OIDC flow for " + config.getProviderType(), e);
      response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Authentication initialization failed");
    }
  }
}

