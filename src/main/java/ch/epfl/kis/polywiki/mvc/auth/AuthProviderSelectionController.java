/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2025
 */

package ch.epfl.kis.polywiki.mvc.auth;

import ch.epfl.kis.polywiki.system.mvc.controller.*;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Controller that displays the authentication provider selection page.
 * Users can choose between Entra ID (EPFL) or edu-ID (guest) authentication.
 */

@Controller
@RequestMapping("/auth/select-provider.go")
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

  @Override
  public String getDefaultViewBase()
  {
    return "auth/selectProvider";
  }
}
