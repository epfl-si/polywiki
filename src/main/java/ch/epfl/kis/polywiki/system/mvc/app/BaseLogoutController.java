/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.system.mvc.app;

import java.security.Principal;

import ch.epfl.kis.polywiki.service.BaseSecurityService;

import ch.epfl.kis.polywiki.system.mvc.controller.PublicController;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Logs the user out: invalidate the session, keep the client type (phase 1 of
 * the Appilis ejection: faithful port of
 * com.appilis.core.mvc.app.BaseLogoutController).
 */
@Controller
@RequestMapping("/noindex/logout.go")
public class BaseLogoutController extends PublicController {

  @Override
  public String getView() throws Exception {
    Principal principal = BaseSecurityService.getPrincipalIfAny();
    if (principal == null) {
      return this.redirect("/");
    }
    int clientType = this.getClientType();
    this.invalidateSession();
    this.setSessionAttribute("a6ClientType", clientType);
    return "success";
  }

  @Override
  public String getDefaultViewBase() {
    return "user/logout";
  }

  @Override
  public String[] getDefaultNavigation() {
    return new String[] { "common.logout" };
  }
}
