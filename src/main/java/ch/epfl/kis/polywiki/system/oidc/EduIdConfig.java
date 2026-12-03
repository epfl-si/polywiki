/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2025
 */

package ch.epfl.kis.polywiki.system.oidc;

import ch.epfl.kis.polywiki.system.Config;

import java.net.URI;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Configuration for the edu-ID provider (Switch).
 * Reads configuration from polywiki.application.properties (prefix "eduid.").
 */
public class EduIdConfig implements OidcProviderConfig
{
  private static final Logger _log = LogManager.getLogger(EduIdConfig.class.getName());
  
  private final String clientId;
  private final String clientSecret;
  private final String redirectUri;
  private final String callbackPath;
  private final String scopes;
  private final String issuer;
  private final URI authorizationEndpoint;
  private final URI tokenEndpoint;
  private final URI jwksUri;

  /**
   * Constructor that loads configuration from properties.
   */
  public EduIdConfig()
  {
    // Load configuration from polywiki.application.properties
    this.clientId = Config.get("eduid.clientId");
    this.clientSecret = Config.get("eduid.clientSecret");
    this.redirectUri = Config.get("eduid.redirectUri");

    // Log the loaded values (without the full secret)
    String clientIdValue = (this.clientId != null) ? this.clientId : "NULL";
    String clientSecretValue = (this.clientSecret != null && this.clientSecret.length() > 4) 
        ? this.clientSecret.substring(0, 4) + "..." : "NULL";
    String redirectUriValue = (this.redirectUri != null) ? this.redirectUri : "NULL";
    
    _log.debug("=== edu-ID Configuration Loading ===");
    _log.debug("eduid.clientId: " + clientIdValue);
    _log.debug("eduid.clientSecret: " + clientSecretValue);
    _log.debug("eduid.redirectUri: " + redirectUriValue);
    _log.debug("====================================");

    // Validate required properties
    if (this.clientId == null || this.clientId.isEmpty())
    {
      throw new IllegalStateException("edu-ID configuration error: eduid.clientId is not configured (value: " + clientIdValue + ")");
    }
    if (this.clientSecret == null || this.clientSecret.isEmpty())
    {
      throw new IllegalStateException("edu-ID configuration error: eduid.clientSecret is not configured");
    }
    if (this.redirectUri == null || this.redirectUri.isEmpty())
    {
      throw new IllegalStateException("edu-ID configuration error: eduid.redirectUri is not configured (value: " + redirectUriValue + ")");
    }

    // Optional properties with default values
    String configCallbackPath = Config.get("eduid.callbackPath");
    this.callbackPath = (configCallbackPath != null && !configCallbackPath.isEmpty())
        ? configCallbackPath : "/auth/eduid/callback";

    String configScopes = Config.get("eduid.scopes");
    this.scopes = (configScopes != null && !configScopes.isEmpty())
        ? configScopes : "openid profile email";

    String configIssuer = Config.get("eduid.issuer");
    String defaultIssuer = "https://login.eduid.ch/";
    String issuerValue = (configIssuer != null && !configIssuer.isEmpty())
        ? configIssuer : defaultIssuer;
    // Normalize issuer: ensure trailing slash to match what edu-ID provider sends
    // edu-ID sends issuer with trailing slash: https://login.eduid.ch/
    this.issuer = issuerValue.endsWith("/") ? issuerValue : issuerValue + "/";

    // Endpoints edu-ID
    String configAuthEndpoint = Config.get("eduid.authorizationEndpoint");
    this.authorizationEndpoint = URI.create((configAuthEndpoint != null && !configAuthEndpoint.isEmpty())
        ? configAuthEndpoint : "https://login.eduid.ch/idp/profile/oidc/authorize");

    String configTokenEndpoint = Config.get("eduid.tokenEndpoint");
    this.tokenEndpoint = URI.create((configTokenEndpoint != null && !configTokenEndpoint.isEmpty())
        ? configTokenEndpoint : "https://login.eduid.ch/idp/profile/oidc/token");

    String configJwksUri = Config.get("eduid.jwksUri");
    this.jwksUri = URI.create((configJwksUri != null && !configJwksUri.isEmpty())
        ? configJwksUri : "https://login.eduid.ch/idp/profile/oidc/keyset");
  }

  @Override
  public OidcProviderType getProviderType()
  {
    return OidcProviderType.EDU_ID;
  }

  @Override
  public String getClientId()
  {
    return clientId;
  }

  @Override
  public String getClientSecret()
  {
    return clientSecret;
  }

  @Override
  public String getRedirectUri()
  {
    return redirectUri;
  }

  @Override
  public String getCallbackPath()
  {
    return callbackPath;
  }

  @Override
  public String getScopes()
  {
    return scopes;
  }

  @Override
  public String getIssuer()
  {
    return issuer;
  }

  @Override
  public URI getAuthorizationEndpoint()
  {
    return authorizationEndpoint;
  }

  @Override
  public URI getTokenEndpoint()
  {
    return tokenEndpoint;
  }

  @Override
  public URI getJwksUri()
  {
    return jwksUri;
  }

  @Override
  public String getSessionAttributePrefix()
  {
    return "EDUID_";
  }

  @Override
  public String getClaimUniqueId()
  {
    // edu-ID utilise le claim standard "sub" comme identifiant unique
    return "sub";
  }

  @Override
  public String getClaimUsername()
  {
    // For edu-ID, we use preferred_username as priority
    return "preferred_username";
  }

  @Override
  public boolean isGuestProvider()
  {
    return true;
  }
}

