/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.mvc;

import ch.epfl.kis.polywiki.system.*;
import ch.epfl.kis.polywiki.system.mvc.controller.*;
import ch.epfl.kis.polywiki.util.*;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Controller that simply redirects the user to the given url. This is used
 * when an url starts with /public/... but needs an authentication in
 * some cases (e.g. PageViewController when the Wiki is private). We then
 * redirect the user to /private/url.go?url=thePublicUrl thus forcing
 * authentication.
 */

@Controller
@RequestMapping("/private/url.go")
public class PrivateUrlController extends PrivateNoTokenController
{
  /**
   * The valid redirects prefixes
   */
  public static final String[] VALID_REDIRECTS =
      {
          "/",
          Constants.SITE_BASE_URL,
          Constants.SITE_BASE_URL_SECURE
      };

  @Override
  public String securityCheck(Object object) throws Exception
  {
    // the security check will be done on
    // the redirected page
    return null;
  }

  @Override
  public String afterSecurityCheck() throws Exception
  {
    String url = getUrlParameter("url");

    if (Check.isEmpty(url))
    {
      url = "/";
    }

    boolean valid = false;

    for (String s : VALID_REDIRECTS)
    {
      if (url.startsWith(s))
      {
        valid = true;

        break;
      }
    }

    if (!valid)
    {
      url = "/";
    }

    return redirect(url);
  }
}
