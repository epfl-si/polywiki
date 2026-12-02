/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.system.mvc.app;

import java.util.Locale;

import ch.epfl.kis.polywiki.system.ApplicationResources;

import ch.epfl.kis.polywiki.system.mvc.controller.PublicController;

import jakarta.servlet.http.Cookie;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Saves the requested locale in the session + cookie, then redirects back
 * (phase 1 of the Appilis ejection: faithful port of
 * com.appilis.core.mvc.app.BaseLocaleController).
 */
@Controller
@RequestMapping("/noindex/locale.go")
public class BaseLocaleController extends PublicController {

  public static final String ATTRIBUTE_CHANGE_LOCALE_URLS = "a6ChangeLocaleUrls";

  @Override
  public String getView() throws Exception {
    this.noCache();
    Locale locale = this.getRequestedLocale();
    this.setSessionAttribute("a6Locale", locale);
    this.saveLocaleCookie(locale);
    return this.getView(locale);
  }

  protected String getView(Locale locale) {
    String redirect = this.getReferer();
    if (redirect != null) {
      return this.redirect(redirect);
    }
    return this.redirect("/");
  }

  protected Locale getRequestedLocale() {
    String parameter = this.getAlphaParameter("locale");
    if (parameter == null || parameter.length() != 2) {
      return ApplicationResources.getDefaultLocale();
    }
    return ApplicationResources.findBestLocale(new Locale(parameter));
  }

  protected void saveLocaleCookie(Locale locale) {
    Cookie cookie = new Cookie("a6Locale", locale.toString());
    cookie.setMaxAge(155520000);
    cookie.setPath("/");
    this._response.addCookie(cookie);
  }
}
