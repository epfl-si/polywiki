/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.service;

import java.security.Principal;

import ch.epfl.kis.polywiki.model.BaseUser;
import ch.epfl.kis.polywiki.model.UserOwnedObject;
import ch.epfl.kis.polywiki.role.IRoleService;
import ch.epfl.kis.polywiki.security.ISecurityContext;
import ch.epfl.kis.polywiki.security.SecurityContextService;
import ch.epfl.kis.polywiki.security.SystemSecurityContext;
import ch.epfl.kis.polywiki.security.TestSecurityContext;
import ch.epfl.kis.polywiki.system.Factory;
import ch.epfl.kis.polywiki.util.ArrayUtil;

/**
 * The static facade over the thread's {@link ISecurityContext}: principal
 * access, perm and role checks. Phase 3 of the Appilis ejection: faithful
 * port of com.appilis.core.service.app.BaseSecurityService (including the
 * original remoteSecurityContext spelling).
 */
public class BaseSecurityService {

  protected static final IRoleService _roleService = Factory.roleService();
  protected static final PermService _permService = Factory.get(PermService.class);

  public static BaseUser getBaseUser() {
    return (BaseUser) getISecurityContext().getPrincipal();
  }

  public static BaseUser getBaseUserIfAny() {
    ISecurityContext context = SecurityContextService.getISecurityContext();
    if (context == null) {
      return null;
    }
    return (BaseUser) context.getPrincipal();
  }

  public static Principal getPrincipalIfAny() {
    ISecurityContext context = SecurityContextService.getISecurityContext();
    if (context == null) {
      return null;
    }
    return context.getPrincipal();
  }

  public static String getFootprint() {
    return getISecurityContext().getFootprint();
  }

  public static ISecurityContext getISecurityContext() {
    ISecurityContext context = SecurityContextService.getISecurityContext();
    if (context == null) {
      throw new SecurityException("No security context");
    }
    return context;
  }

  public static void remoteSecurityContext() {
    SecurityContextService.removeSecurityContext();
  }

  public static void setSecurityContext(ISecurityContext context) {
    SecurityContextService.setSecurityContext(context);
  }

  public static void setSystemSecurityContext() {
    SecurityContextService.setSecurityContext(new SystemSecurityContext());
  }

  public static void setUserContext(BaseUser user) {
    SecurityContextService.setTestCaseSecurityContext().setFootprint("127.0.0.1").setPrincipal(user);
  }

  public static void checkUser() {
    BaseUser user = getBaseUser();
    if (user == null) {
      throw new SecurityException("No logged user");
    }
  }

  public static boolean canManageObject(UserOwnedObject userOwnedObject) {
    BaseUser user = getBaseUser();
    return userOwnedObject.getUserId() == user.getId();
  }

  public static void checkSystemSecurityContext() {
    ISecurityContext context = getISecurityContext();
    if (!(context instanceof SystemSecurityContext)) {
      throw new SecurityException("Expecting a SystemSecurityContext but got : " + context);
    }
  }

  public static void checkUpdateUser(BaseUser user) {
    BaseUser logged = getBaseUser();
    if (logged.getId() != user.getId()) {
      throw new SecurityException("User #" + logged.getId() + " is not allowed to update user " + user.getId());
    }
  }

  public static void checkManageObject(UserOwnedObject userOwnedObject) {
    BaseUser user = getBaseUser();
    if (userOwnedObject.getUserId() != user.getId()) {
      throw new SecurityException("User #" + user.getId() + " is not allowed to manage object " + userOwnedObject + " because it belongs to user #" + userOwnedObject.getUserId());
    }
  }

  public static boolean hasPerm(String perm) {
    return _permService.hasPerm(perm);
  }

  public static void checkPerm(String perm) {
    BaseUser user = getBaseUser();
    if ("system".equals(user.getUsername())) {
      return;
    }
    if (!_permService.hasPerm(user, perm)) {
      throw new SecurityException("User #" + user.getId() + " has not the required perm : " + perm);
    }
  }

  public static void checkRole(String role) {
    BaseUser user = getBaseUser();
    if ("system".equals(user.getUsername())) {
      return;
    }
    if (!_roleService.isUserInRole(user.getId(), role)) {
      throw new SecurityException("User #" + user.getId() + " has not the required role : " + role);
    }
  }

  public static void checkRoles(String[] roles) {
    BaseUser user = getBaseUser();
    if (!_roleService.isUserInRoles(user.getId(), roles)) {
      throw new SecurityException("User #" + user.getId() + " has not one of the required roles : " + ArrayUtil.arrayToString(roles, ","));
    }
  }
}
