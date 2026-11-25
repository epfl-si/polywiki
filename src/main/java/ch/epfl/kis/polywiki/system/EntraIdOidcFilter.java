/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2025
 */
package ch.epfl.kis.polywiki.system;

import ch.epfl.kis.polywiki.model.EntraIdUser;
import ch.epfl.kis.polywiki.model.User;
import ch.epfl.kis.polywiki.service.IdentityReconciliationService;
import ch.epfl.kis.polywiki.system.oidc.EntraIdConfig;
import ch.epfl.kis.polywiki.system.oidc.OidcProviderConfig;
import com.nimbusds.openid.connect.sdk.claims.IDTokenClaimsSet;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Filter that handles OpenID Connect authentication with Microsoft Entra ID (Azure AD).
 * Extends AbstractOidcFilter to use the common OIDC logic with Entra ID configuration.
 * 
 * This filter also performs automatic identity reconciliation when a user logs in,
 * matching their email with existing objectRole entries created via email.
 */
public class EntraIdOidcFilter extends AbstractOidcFilter
{
  private static final Logger _log = LogManager.getLogger(EntraIdOidcFilter.class);
  private final OidcProviderConfig config = new EntraIdConfig();
  private static final IdentityReconciliationService _reconciliationService = new IdentityReconciliationService();

  @Override
  protected OidcProviderConfig getProviderConfig()
  {
    return config;
  }

  /**
   * This filter also performs automatic identity reconciliation when a user logs in,
   * matching their email with existing objectRole entries created via email.
   */
  @Override
  protected User buildUserFromClaims(IDTokenClaimsSet claims) throws Exception
  {
    User user = super.buildUserFromClaims(claims);
    
    if (user instanceof EntraIdUser)
    {
      EntraIdUser entraIdUser = (EntraIdUser) user;

      try
      {
        String email = (String) claims.getClaim("email");
        String preferredUsername = (String) claims.getClaim("preferred_username");
        String emailFromUser = entraIdUser.getEmail();

        _log.debug("EntraID reconciliation: email claim=" + email + ", preferred_username=" + preferredUsername + ", emailFromUser=" + emailFromUser);

        // Use email from claims first, then preferred_username, then fallback to email from user object
        String emailToUse = email;
        if (emailToUse == null || emailToUse.trim().isEmpty())
        {
          emailToUse = preferredUsername;
        }
        if (emailToUse == null || emailToUse.trim().isEmpty())
        {
          emailToUse = emailFromUser;
        }

        _log.debug("EntraID reconciliation: using email=" + emailToUse + " for user " + entraIdUser.getName());

        if (emailToUse != null && !emailToUse.trim().isEmpty())
        {
          int reconciled = _reconciliationService.reconcileNewWikiAccess(entraIdUser, emailToUse);

          if (reconciled > 0)
          {
            _log.debug("Wiki access reconciliation completed: " + reconciled + " objectRole(s) updated for EntraID user " + entraIdUser.getName());
          }
          else
          {
            _log.debug("EntraID reconciliation: no objectRole to reconcile for user " + entraIdUser.getName());
          }
        }
      }
      catch (Exception e)
      {
        _log.warn("Error during wiki access reconciliation (authentication will continue): " + e.getMessage(), e);
      }
    }

    return user;
  }
}

