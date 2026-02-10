/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2025
 */

package ch.epfl.kis.polywiki.system;

import ch.epfl.kis.polywiki.model.User;
import ch.epfl.kis.polywiki.system.oidc.*;
import com.appilis.core.security.ServletSecurityContext;
import com.nimbusds.jwt.JWT;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.jwk.source.RemoteJWKSet;
import com.nimbusds.jose.proc.JWSKeySelector;
import com.nimbusds.jose.proc.JWSVerificationKeySelector;
import com.nimbusds.jose.proc.SecurityContext;
import com.nimbusds.oauth2.sdk.*;
import com.nimbusds.oauth2.sdk.auth.ClientSecretBasic;
import com.nimbusds.oauth2.sdk.auth.Secret;
import com.nimbusds.oauth2.sdk.http.HTTPResponse;
import com.nimbusds.oauth2.sdk.id.ClientID;
import com.nimbusds.oauth2.sdk.id.Issuer;
import com.nimbusds.oauth2.sdk.pkce.CodeVerifier;
import com.nimbusds.openid.connect.sdk.*;
import com.nimbusds.openid.connect.sdk.claims.IDTokenClaimsSet;
import com.nimbusds.openid.connect.sdk.validators.IDTokenValidator;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.net.URI;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Abstract class for OIDC filters.
 * Contains common logic for OIDC authentication with different providers.
 * Concrete classes must provide the provider configuration via getProviderConfig().
 */
public abstract class AbstractOidcFilter implements Filter
{
  private static final Logger _log = Logger.getLogger(AbstractOidcFilter.class.getName());

  // Session attribute keys (prefix will be added by getSessionAttributeName)
  private static final String SESSION_USER = ServletSecurityContext.SESSION_ATTRIBUTE_USER;
  private static final String ATTR_STATE = "STATE";
  private static final String ATTR_NONCE = "NONCE";
  private static final String ATTR_CODE_VERIFIER = "CODE_VERIFIER";
  private static final String ATTR_ORIGINAL_URL = "ORIGINAL_URL";

  // JWT validator (cached)
  protected IDTokenValidator idTokenValidator;
  protected OidcProviderConfig cachedConfig;
  protected boolean isConfigured = false;

  /**
   * Returns the OIDC provider configuration.
   * Must be implemented by concrete classes.
   *
   * @return the OIDC provider configuration.
   */
  protected abstract OidcProviderConfig getProviderConfig();

  @Override
  public void init(FilterConfig filterConfig) throws ServletException
  {
    try
    {
      cachedConfig = getProviderConfig();
      _log.fine("Initializing OIDC filter for provider: " + cachedConfig.getProviderType());

      // Initialize ID token validator
      JWKSource<SecurityContext> jwkSource = new RemoteJWKSet<>(cachedConfig.getJwksUri().toURL());
      JWSAlgorithm expectedAlg = JWSAlgorithm.RS256;
      JWSKeySelector<SecurityContext> keySelector = new JWSVerificationKeySelector<>(expectedAlg, jwkSource);

      idTokenValidator = new IDTokenValidator(
          new Issuer(cachedConfig.getIssuer()),
          new ClientID(cachedConfig.getClientId()),
          keySelector,
          null
      );

      isConfigured = true;
      _log.info("OIDC filter initialized successfully for provider: " + cachedConfig.getProviderType());
    }
    catch (Exception e)
    {
      _log.log(Level.WARNING, "Failed to initialize OIDC filter (provider will be unavailable): " + e.getMessage());
      isConfigured = false;
      // Do not throw exception to allow the application to start
    }
  }

  @Override
  public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain filterChain)
      throws IOException, ServletException
  {
    // If the provider is not configured, pass to the next filter
    if (!isConfigured || cachedConfig == null)
    {
      filterChain.doFilter(servletRequest, servletResponse);
      return;
    }

    HttpServletRequest request = (HttpServletRequest) servletRequest;
    HttpServletResponse response = (HttpServletResponse) servletResponse;
    HttpSession session = request.getSession();

    String requestPath = request.getRequestURI();
    String contextPath = request.getContextPath();

    // Remove context path to get relative path
    if (requestPath.startsWith(contextPath))
    {
      requestPath = requestPath.substring(contextPath.length());
    }

    // Check if this is the callback path
    if (requestPath.equals(cachedConfig.getCallbackPath()))
    {
      handleCallback(request, response, session);
      return;
    }

    // Check if user is already authenticated
    User user = (User) session.getAttribute(SESSION_USER);

    if (user != null)
    {
      // User is authenticated, proceed
      filterChain.doFilter(request, response);
      return;
    }

    // User not authenticated - initiate OIDC flow
    initiateOidcFlow(request, response, session);
  }

  /**
   * Initiates the authentication flow by redirecting to the provider selection page.
   */
  protected void initiateOidcFlow(HttpServletRequest request, HttpServletResponse response, HttpSession session)
      throws IOException
  {
    try
    {
      // Store original URL for redirect after login
      String originalUrl = getRequestUrl(request);
      session.setAttribute(getSessionAttributeName(ATTR_ORIGINAL_URL), originalUrl);

      // Redirect to provider selection page
      String selectionUrl = request.getContextPath() + "/auth/select-provider.go?originalUrl=" +
          java.net.URLEncoder.encode(originalUrl, "UTF-8");

      _log.fine("Redirecting to authentication provider selection page");
      response.sendRedirect(selectionUrl);
    }
    catch (Exception e)
    {
      _log.log(Level.SEVERE, "Failed to redirect to provider selection", e);
      response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Authentication initialization failed");
    }
  }

  /**
   * Handles the callback from the OIDC provider after user authentication.
   */
  protected void handleCallback(HttpServletRequest request, HttpServletResponse response, HttpSession session)
      throws IOException, ServletException
  {
    try
    {
      OidcProviderConfig config = cachedConfig;

      // Parse authorization response - use getRequestUrl() to handle proxies correctly
      String callbackUrl = getRequestUrl(request);
      AuthorizationResponse authResponse = AuthorizationResponse.parse(new URI(callbackUrl));

      if (!authResponse.indicatesSuccess())
      {
        AuthorizationErrorResponse errorResponse = authResponse.toErrorResponse();
        _log.severe("Authorization failed: " + errorResponse.getErrorObject().getCode() + " - " +
            errorResponse.getErrorObject().getDescription());
        response.sendError(HttpServletResponse.SC_FORBIDDEN, "Authentication failed");
        return;
      }

      AuthorizationSuccessResponse successResponse = authResponse.toSuccessResponse();

      // Verify state
      String stateAttrName = getSessionAttributeName(ATTR_STATE);
      String expectedState = (String) session.getAttribute(stateAttrName);
      String receivedState = successResponse.getState() != null ? successResponse.getState().getValue() : null;

      _log.fine("Verifying state: session attribute name=" + stateAttrName + ", expected=" + expectedState + ", received=" + receivedState);

      if (expectedState == null || !expectedState.equals(receivedState))
      {
        _log.severe("State mismatch: expected=" + expectedState + ", received=" + receivedState + ", session attribute name=" + stateAttrName);
        response.sendError(HttpServletResponse.SC_FORBIDDEN, "Invalid state parameter");
        return;
      }

      // Get authorization code
      AuthorizationCode code = successResponse.getAuthorizationCode();
      String codeVerifierAttrName = getSessionAttributeName(ATTR_CODE_VERIFIER);
      String codeVerifierValue = (String) session.getAttribute(codeVerifierAttrName);

      _log.fine("Authorization code: " + (code != null ? "present" : "null") + ", code verifier attribute name=" + codeVerifierAttrName);

      if (code == null || codeVerifierValue == null)
      {
        _log.severe("Missing authorization code or code verifier: code=" + (code != null ? "present" : "null") + 
            ", codeVerifier=" + (codeVerifierValue != null ? "present" : "null") + 
            ", session attribute name=" + codeVerifierAttrName);
        response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Missing required parameters");
        return;
      }

      // Exchange code for tokens
      TokenRequest tokenRequest = new TokenRequest(
          config.getTokenEndpoint(),
          new ClientSecretBasic(new ClientID(config.getClientId()), new Secret(config.getClientSecret())),
          new AuthorizationCodeGrant(code, URI.create(config.getRedirectUri()), new CodeVerifier(codeVerifierValue))
      );

      HTTPResponse tokenHttpResponse = tokenRequest.toHTTPRequest().send();
      TokenResponse tokenResponse = OIDCTokenResponse.parse(tokenHttpResponse);

      if (!tokenResponse.indicatesSuccess())
      {
        TokenErrorResponse errorResponse = tokenResponse.toErrorResponse();
        _log.severe("Token exchange failed: " + errorResponse.getErrorObject().getCode() + " - " +
            errorResponse.getErrorObject().getDescription());
        response.sendError(HttpServletResponse.SC_FORBIDDEN, "Token exchange failed");
        return;
      }

      OIDCTokenResponse oidcTokenResponse = (OIDCTokenResponse) tokenResponse.toSuccessResponse();
      JWT idToken = oidcTokenResponse.getOIDCTokens().getIDToken();
      _log.fine("OIDC ID token received: " + (idToken != null ? "present" : "null"));

      // Validate ID token
      String nonceAttrName = getSessionAttributeName(ATTR_NONCE);
      String expectedNonce = (String) session.getAttribute(nonceAttrName);
      
      if (expectedNonce == null)
      {
        _log.severe("Missing nonce in session: session attribute name=" + nonceAttrName);
        response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Missing nonce parameter");
        return;
      }
      
      if (idTokenValidator == null)
      {
        _log.severe("ID token validator is not initialized");
        response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Authentication service not properly configured");
        return;
      }
      
      // Log issuer information for debugging
      try
      {
        String tokenIssuer = idToken.getJWTClaimsSet().getIssuer();
        String expectedIssuer = config.getIssuer();
        _log.fine("ID Token issuer from token: " + tokenIssuer + ", expected issuer: " + expectedIssuer);
        
        // If issuer mismatch due to trailing slash, log warning but continue
        if (tokenIssuer != null && expectedIssuer != null)
        {
          String normalizedTokenIssuer = tokenIssuer.endsWith("/") ? tokenIssuer.substring(0, tokenIssuer.length() - 1) : tokenIssuer;
          String normalizedExpectedIssuer = expectedIssuer.endsWith("/") ? expectedIssuer.substring(0, expectedIssuer.length() - 1) : expectedIssuer;
          if (!normalizedTokenIssuer.equals(normalizedExpectedIssuer))
          {
            _log.warning("Issuer mismatch (after normalization): token=" + normalizedTokenIssuer + ", expected=" + normalizedExpectedIssuer);
          }
        }
      }
      catch (Exception e)
      {
        _log.warning("Could not extract issuer from ID token for logging: " + e.getMessage());
      }
      
      _log.fine("Validating ID token with nonce: session attribute name=" + nonceAttrName);
      IDTokenClaimsSet claims = idTokenValidator.validate(idToken, new Nonce(expectedNonce));

      // Build user from OIDC claims using the factory
      _log.fine("Building user from OIDC claims");

      User user = buildUserFromClaims(claims);

      if (user == null)
      {
        _log.severe("Failed to build user from OIDC claims");
        response.sendError(HttpServletResponse.SC_FORBIDDEN, "Failed to build user from authentication token");
        return;
      }

      _log.fine("User authenticated successfully: " + user.getName());

      // Store user in session
      session.setAttribute(SESSION_USER, user);

      // Clean up temporary session attributes
      session.removeAttribute(getSessionAttributeName(ATTR_STATE));
      session.removeAttribute(getSessionAttributeName(ATTR_NONCE));
      session.removeAttribute(getSessionAttributeName(ATTR_CODE_VERIFIER));

      // Redirect to original URL
      String originalUrlAttrName = getSessionAttributeName(ATTR_ORIGINAL_URL);
      String originalUrl = (String) session.getAttribute(originalUrlAttrName);
      session.removeAttribute(originalUrlAttrName);

      _log.fine("OIDC callback complete. Original URL attribute name: " + originalUrlAttrName +
                ", value: " + (originalUrl != null ? "'" + originalUrl + "'" : "null"));

      if (originalUrl != null && !originalUrl.isEmpty() && !"null".equals(originalUrl) && isRelativeUrl(originalUrl))
      {
        _log.fine("Redirecting to original URL: " + originalUrl);
        response.sendRedirect(originalUrl);
      }
      else
      {
        String defaultUrl = request.getContextPath() + "/";
        _log.fine("Original URL is null/empty, redirecting to default: " + defaultUrl);
        response.sendRedirect(defaultUrl);
      }
    }
    catch (Exception e)
    {
      _log.log(Level.SEVERE, "Failed to handle OIDC callback: " + e.getMessage(), e);
      _log.log(Level.SEVERE, "Exception type: " + e.getClass().getName());
      if (e.getCause() != null)
      {
        _log.log(Level.SEVERE, "Caused by: " + e.getCause().getMessage(), e.getCause());
      }
      response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Authentication processing failed");
    }
  }

  /**
   * Returns the full requested URL, handling proxies.
   */
  protected String getRequestUrl(HttpServletRequest request)
  {
    StringBuilder result = new StringBuilder();

    // Detect scheme from proxy headers first
    String scheme = request.getScheme();
    String forwardedProto = request.getHeader("X-Forwarded-Proto");
    String forwardedSsl = request.getHeader("X-Forwarded-Ssl");
    String forwardedScheme = request.getHeader("X-Forwarded-Scheme");

    if (forwardedProto != null && !forwardedProto.isEmpty())
    {
      scheme = forwardedProto.split(",")[0].trim();
    }
    else if ("on".equalsIgnoreCase(forwardedSsl))
    {
      scheme = "https";
    }
    else if (forwardedScheme != null && !forwardedScheme.isEmpty())
    {
      scheme = forwardedScheme.split(",")[0].trim();
    }

    result.append(scheme).append("://");

    // Check if behind proxy
    String forwardedHost = request.getHeader("X-Forwarded-Host");

    if (forwardedHost != null && !forwardedHost.isEmpty())
    {
      // X-Forwarded-Host can contain multiple hosts separated by comma, take the first one
      String firstHost = forwardedHost.split(",")[0].trim();
      result.append(firstHost);
    }
    else
    {
      result.append(request.getServerName());

      if (request.getServerPort() != 80 && request.getServerPort() != 443)
      {
        result.append(":").append(request.getServerPort());
      }
    }

    result.append(request.getRequestURI());

    String queryString = request.getQueryString();

    if (queryString != null)
    {
      result.append("?").append(queryString);
    }

    return result.toString();
  }

  /**
   * Builds a User object from OIDC claims using the factory.
   *
   * @param claims the ID token claims.
   * @return the User object constructed from claims.
   * @throws Exception if required claims are missing or invalid.
   */
  protected User buildUserFromClaims(IDTokenClaimsSet claims) throws Exception
  {
    return OidcUserFactory.createUser(cachedConfig, claims);
  }

  /**
   * Returns the session attribute name with the provider-specific prefix.
   *
   * @param attributeName the base attribute name.
   * @return the prefixed attribute name.
   */
  protected String getSessionAttributeName(String attributeName)
  {
    return cachedConfig.getSessionAttributePrefix() + attributeName;
  }

  /**
   * Validates that a URL is relative (starts with /) and not a protocol-relative URL (//evil.com).
   */
  private boolean isRelativeUrl(String url)
  {
    return url.startsWith("/") && !url.startsWith("//");
  }

  @Override
  public void destroy()
  {
    if (isConfigured && cachedConfig != null)
    {
      _log.fine("OIDC filter destroyed for provider: " + cachedConfig.getProviderType());
    }
  }
}

