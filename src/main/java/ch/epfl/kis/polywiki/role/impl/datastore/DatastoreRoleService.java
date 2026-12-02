/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.role.impl.datastore;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import ch.epfl.kis.polywiki.datastore.IDatastoreService;

import ch.epfl.kis.polywiki.role.IRoleService;
import ch.epfl.kis.polywiki.role.RoleEntry;
import ch.epfl.kis.polywiki.system.Factory;
import ch.epfl.kis.polywiki.util.ArrayUtil;

/**
 * The datastore-backed global role service with a full in-memory cache loaded
 * once at class initialization. Phase 5 of the Appilis ejection: the role
 * API types are now polywiki's ({@link IRoleService}, {@link RoleEntry}).
 * Phase 3 of the Appilis ejection: faithful port of
 * com.appilis.core.role.impl.datastore.DatastoreRoleService.
 *
 * Unlike the cache and mail services, this class CANNOT also implement the
 * jar's com.appilis.core.role.IRoleService: the two interfaces use the two
 * distinct RoleEntry classes in their signatures, so the implementations
 * would clash on erasure. The jar Factory would throw a ClassCastException
 * if anything ever resolved "appilis.factory.roleService" through the jar -
 * today nothing does (the jar classes calling Factory.roleService() are
 * never loaded), and the whole concern dies with the jar in phase 9.
 */
public class DatastoreRoleService implements IRoleService {

  private static final IDatastoreService _datastore = Factory.datastore();

  private static final Map<Long, List<RoleEntry>> _cache = new HashMap<Long, List<RoleEntry>>();

  @Override
  public boolean isUserInRole(long userId, String roleName) {
    List<RoleEntry> userRoles = _cache.get(userId);
    if (userRoles == null || userRoles.isEmpty()) {
      return false;
    }
    for (RoleEntry userRole : userRoles) {
      RoleEntry entry = userRole;
      if (entry.getRole().equals(roleName)) {
        return true;
      }
    }
    return false;
  }

  @Override
  public boolean isUserInRoles(long userId, String[] roles) {
    List<RoleEntry> userRoles = _cache.get(userId);
    if (userRoles == null || userRoles.isEmpty()) {
      return false;
    }
    for (RoleEntry userRole : userRoles) {
      RoleEntry entry = userRole;
      if (ArrayUtil.contains(entry.getRole(), roles)) {
        return true;
      }
    }
    return false;
  }

  @Override
  public List<RoleEntry> byUserId(long userId) {
    List<RoleEntry> list = _cache.get(userId);
    if (list == null) {
      return null;
    }
    return Collections.unmodifiableList(list);
  }

  @Override
  public void insert(RoleEntry roleEntry) {
    _datastore.insert(roleEntry);
    putInCache(roleEntry);
  }

  @Override
  public void delete(RoleEntry roleEntry) {
    _datastore.delete(roleEntry);
    removeFromCache(roleEntry);
  }

  private static void loadCache() {
    List<RoleEntry> roles = _datastore.all(RoleEntry.class);
    for (Object e : roles) {
      RoleEntry roleEntry = (RoleEntry) e;
      putInCache(roleEntry);
    }
  }

  private static void putInCache(RoleEntry roleEntry) {
    Long userId = roleEntry.getUserId();
    List<RoleEntry> userRoles = _cache.get(userId);
    if (userRoles == null) {
      userRoles = new ArrayList<RoleEntry>();
      _cache.put(userId, userRoles);
    }
    userRoles.add(roleEntry);
  }

  private static void removeFromCache(RoleEntry roleEntry) {
    Long userId = roleEntry.getUserId();
    List<RoleEntry> userRoles = _cache.get(userId);
    userRoles.remove(roleEntry);
    if (userRoles.isEmpty()) {
      _cache.remove(userId);
    }
  }

  static {
    try {
      loadCache();
    }
    catch (Exception e) {
      throw new ExceptionInInitializerError(e);
    }
  }
}
