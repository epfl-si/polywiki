/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.security;

import java.security.Principal;

import ch.epfl.kis.polywiki.model.BaseUser;
import ch.epfl.kis.polywiki.util.HttpUtil;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

/**
 * The request-backed context installed by the {@link SecurityContextFilter}:
 * the principal lives in the HTTP session (attribute "a6User", written by the
 * OIDC filters on login). Phase 3 of the Appilis ejection: faithful port of
 * com.appilis.core.security.ServletSecurityContext.
 */
public class ServletSecurityContext implements ISecurityContext {

  public static final String SESSION_ATTRIBUTE_USER = "a6User";
  public static final String SESSION_ATTRIBUTE_USER_IP = "a6UserIp";

  private HttpServletRequest _request;

  public static void login(HttpServletRequest request, BaseUser user) {
    HttpSession session = request.getSession();
    session.setAttribute(SESSION_ATTRIBUTE_USER, user);
    session.setAttribute(SESSION_ATTRIBUTE_USER_IP, HttpUtil.getIp(request));
  }

  public ServletSecurityContext(HttpServletRequest request) {
    _request = request;
  }

  @Override
  public boolean isUserInRole(String role) {
    return _request.isUserInRole(role);
  }

  @Override
  public Principal getPrincipal() {
    return (Principal) _request.getSession().getAttribute(SESSION_ATTRIBUTE_USER);
  }

  @Override
  public String getFootprint() {
    return HttpUtil.getIp(_request);
  }
}
