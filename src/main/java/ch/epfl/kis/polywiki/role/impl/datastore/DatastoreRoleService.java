/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.role.impl.datastore;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.appilis.core.datastore.IDatastoreService;
import com.appilis.core.role.IRoleService;
import com.appilis.core.role.RoleEntry;

import ch.epfl.kis.polywiki.system.Factory;
import ch.epfl.kis.polywiki.util.ArrayUtil;

/**
 * The datastore-backed global role service with a full in-memory cache loaded
 * once at class initialization. The {@link IRoleService} interface and
 * {@link RoleEntry} stay on the jar as API types (jar Factory.roleService()
 * and the jar RoleTag cast to them) until Phase 5. Phase 3 of the Appilis
 * ejection: faithful port of
 * com.appilis.core.role.impl.datastore.DatastoreRoleService.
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
