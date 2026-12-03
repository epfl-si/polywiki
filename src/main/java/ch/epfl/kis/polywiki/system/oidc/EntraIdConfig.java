/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2025
 */

package ch.epfl.kis.polywiki.system.oidc;

import ch.epfl.kis.polywiki.system.Config;

import java.net.URI;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Configuration for the Microsoft Entra ID provider (Azure AD).
 * Reads configuration from polywiki.application.properties (prefix "oidc.").
 */
public class EntraIdConfig implements OidcProviderConfig
{
  private final String baseUrl;
  private final String tenantId;
  private final String clientId;
  private final String clientSecret;
  private final String redirectUri;
  private final String callbackPath;
  private final String scopes;
  private final String claimUniqueId;
  private final String claimUsername;
  private static final Logger _log = LogManager.getLogger(OidcProviderConfig.class.getName());


  /**
   * Constructor that loads configuration from properties.
   */
  public EntraIdConfig()
  {
    // Load configuration from polywiki.application.properties
    String configBaseUrl = Config.get("entraid.baseUrl");
    this.baseUrl = (configBaseUrl != null && !configBaseUrl.isEmpty())
        ? configBaseUrl : "https://login.microsoftonline.com";
    
    this.tenantId = Config.get("entraid.tenantId");
    this.clientId = Config.get("entraid.clientId");
    this.clientSecret = Config.get("entraid.clientSecret");
    
    this.redirectUri = Config.get("entraid.redirectUri");

    // Validate required properties
    if (this.tenantId == null || this.tenantId.isEmpty())
    {
      throw new IllegalStateException("Entra ID configuration error: entraid.tenantId is not configured");
    }
    if (this.clientId == null || this.clientId.isEmpty())
    {
      throw new IllegalStateException("Entra ID configuration error: entraid.clientId is not configured");
    }
    if (this.clientSecret == null || this.clientSecret.isEmpty())
    {
      throw new IllegalStateException("Entra ID configuration error: entraid.clientSecret is not configured");
    }
    if (this.redirectUri == null || this.redirectUri.isEmpty())
    {
      throw new IllegalStateException("Entra ID configuration error: entraid.redirectUri is not configured");
    }

    // Optional properties with default values
    String configCallbackPath = Config.get("entraid.callbackPath");
    this.callbackPath = (configCallbackPath != null && !configCallbackPath.isEmpty())
        ? configCallbackPath : "/auth/oidc/callback";

    String configScopes = Config.get("entraid.scopes");
    this.scopes = (configScopes != null && !configScopes.isEmpty())
        ? configScopes : "openid profile email";

    String configClaimUniqueId = Config.get("entraid.claim.uniqueId");
    this.claimUniqueId = (configClaimUniqueId != null && !configClaimUniqueId.isEmpty())
        ? configClaimUniqueId : "uniqueid";

    String configClaimUsername = Config.get("entraid.claim.username");
    this.claimUsername = (configClaimUsername != null && !configClaimUsername.isEmpty())
        ? configClaimUsername : "gaspar";
  }

  @Override
  public OidcProviderType getProviderType()
  {
    return OidcProviderType.ENTRA_ID;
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
    return baseUrl + "/" + tenantId + "/v2.0";
  }

  @Override
  public URI getAuthorizationEndpoint()
  {
    return URI.create(baseUrl + "/" + tenantId + "/oauth2/v2.0/authorize");
  }

  @Override
  public URI getTokenEndpoint()
  {
    return URI.create(baseUrl + "/" + tenantId + "/oauth2/v2.0/token");
  }

  @Override
  public URI getJwksUri()
  {
    return URI.create(baseUrl + "/" + tenantId + "/discovery/v2.0/keys");
  }

  @Override
  public String getSessionAttributePrefix()
  {
    return "OIDC_";
  }

  @Override
  public String getClaimUniqueId()
  {
    return claimUniqueId;
  }

  @Override
  public String getClaimUsername()
  {
    return claimUsername;
  }

  @Override
  public boolean isGuestProvider()
  {
    return false;
  }

  /**
   * Retourne le tenant ID.
   *
   * @return le tenant ID Entra ID.
   */
  public String getTenantId()
  {
    return tenantId;
  }
}

