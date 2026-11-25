/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2025
 */
package ch.epfl.kis.polywiki.system;

import ch.epfl.kis.polywiki.model.EduIdUser;
import ch.epfl.kis.polywiki.model.User;
import ch.epfl.kis.polywiki.service.IdentityReconciliationService;
import ch.epfl.kis.polywiki.system.oidc.EduIdConfig;
import ch.epfl.kis.polywiki.system.oidc.OidcProviderConfig;
import com.nimbusds.openid.connect.sdk.claims.IDTokenClaimsSet;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Filter that handles OpenID Connect authentication with edu-ID (Switch).
 * Extends AbstractOidcFilter to use the common OIDC logic with edu-ID configuration.
 * 
 * This filter also performs automatic identity reconciliation when a user logs in,
 * matching their email with existing data from the old Tequila system.
 */
public class EduIdOidcFilter extends AbstractOidcFilter
{
  private static final Logger _log = LogManager.getLogger(EduIdOidcFilter.class);
  private final OidcProviderConfig config = new EduIdConfig();
  private static final IdentityReconciliationService _reconciliationService = new IdentityReconciliationService();

  @Override
  protected OidcProviderConfig getProviderConfig()
  {
    return config;
  }

  /**
   * This filter also performs automatic identity reconciliation when a user logs in,
   * matching their email with existing data from the old Tequila system.
   */
  @Override
  protected User buildUserFromClaims(IDTokenClaimsSet claims) throws Exception
  {
    User user = super.buildUserFromClaims(claims);
    
    if (user instanceof EduIdUser)
    {
      EduIdUser eduIdUser = (EduIdUser) user;

      try
      {
        String email = (String) claims.getClaim("email");
        String emailFromUser = eduIdUser.getEmail();
        
        // Use email from claims first, fallback to email from user object
        String emailToUse = email;
        if (emailToUse == null || emailToUse.trim().isEmpty())
        {
          emailToUse = emailFromUser;
        }

        if (emailToUse != null && !emailToUse.trim().isEmpty())
        {
          int reconciled = _reconciliationService.reconcileNewWikiAccess(eduIdUser, emailToUse);

          if (reconciled > 0)
          {
            _log.debug("Wiki access reconciliation completed: " + reconciled + " objectRole(s) updated for EduID user " + eduIdUser.getName());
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

