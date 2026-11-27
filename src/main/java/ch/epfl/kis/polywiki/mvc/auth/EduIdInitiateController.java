/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2025
 */

package ch.epfl.kis.polywiki.mvc.auth;

import ch.epfl.kis.polywiki.system.oidc.*;
import ch.epfl.kis.polywiki.system.mvc.controller.*;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Controller that manually initiates the edu-ID OIDC authentication flow.
 * This is called from the provider selection page when the user chooses edu-ID.
 */

@Controller
@RequestMapping("/auth/eduid/initiate")
public class EduIdInitiateController extends PublicController
{
  @Override
  public String getView() throws Exception
  {
    // Get original URL from request parameter
    String originalUrl = getUrlParameter("originalUrl");
    
    // Get edu-ID configuration
    OidcProviderConfig config = OidcInitiateController.getConfigForProvider(OidcProviderType.EDU_ID);
    
    // Initiate OIDC flow
    OidcInitiateController.initiateOidcFlow(config, getRequest(), getResponse(), originalUrl);
    
    return null; // No view to render, redirect handled
  }
}
