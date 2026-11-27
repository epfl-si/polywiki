/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2025
 */

package ch.epfl.kis.polywiki.mvc.auth;

import ch.epfl.kis.polywiki.system.oidc.*;
import ch.epfl.kis.polywiki.system.mvc.controller.*;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Controller to initiate the Entra ID OpenID Connect authentication flow.
 * This controller is called from the authentication provider selection page.
 */

@Controller
@RequestMapping("/auth/entraid/initiate")
public class EntraIdInitiateController extends PublicController
{
  @Override
  public String getView() throws Exception
  {
    // Get original URL from request parameter
    String originalUrl = getUrlParameter("originalUrl");
    
    // Get Entra ID configuration
    OidcProviderConfig config = OidcInitiateController.getConfigForProvider(OidcProviderType.ENTRA_ID);
    
    // Initiate OIDC flow
    OidcInitiateController.initiateOidcFlow(config, getRequest(), getResponse(), originalUrl);

    return null; // No view to render, redirect handled
  }
}
