/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2025
 */

package ch.epfl.kis.polywiki.mvc.auth;

import com.appilis.core.mvc.controller.*;

/**
 * Controller that displays the authentication provider selection page.
 * Users can choose between Entra ID (EPFL) or edu-ID (guest) authentication.
 */
@ControllerMeta
    (
        path = "/auth/select-provider.go",
        viewBase = "auth/selectProvider"
    )
public class AuthProviderSelectionController extends PublicController
{
  @Override
  public String getView() throws Exception
  {
    // Store the original URL if provided (for redirect after authentication)
    String originalUrl = getUrlParameter("originalUrl");
    
    if (originalUrl != null && !originalUrl.isEmpty())
    {
      setAttribute("originalUrl", originalUrl);
    }
    
    return VIEW_INDEX;
  }
}

