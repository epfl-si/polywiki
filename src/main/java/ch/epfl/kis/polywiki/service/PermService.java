/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import ch.epfl.kis.polywiki.cache.ICacheService;
import ch.epfl.kis.polywiki.datastore.IDatastoreService;
import ch.epfl.kis.polywiki.service.ServiceMeta;

import ch.epfl.kis.polywiki.model.BaseUser;
import ch.epfl.kis.polywiki.model.Perm;
import ch.epfl.kis.polywiki.system.Factory;

/**
 * The perm flags of users, cached per user in ehcache. Phase 3 of the Appilis
 * ejection: faithful port of com.appilis.core.service.app.PermService. The
 * {@link ServiceMeta} annotation stays on the jar until Phase 4 (read by
 * PolywikiRoutes through the jar AnnotationService).
 */
@ServiceMeta(objectType = "perm", objectClass = Perm.class)
public class PermService {

  private static final String CACHE_PREFIX = "perm_userId_";

  protected static final IDatastoreService _datastore = Factory.datastore();
  protected static final ICacheService _cache = Factory.cache();

  public void insert(Perm perm) {
    BaseSecurityService.checkPerm("perm.update");
    _datastore.insert(perm);
    flushCache(perm.getUserId());
  }

  public void update(long userId, Map<String, Boolean> newPerms, String[] perms) {
    BaseSecurityService.checkPerm("perm.update");
    flushCache(userId);
    List<Perm> currentPermsList = _datastore.byAttribute(Perm.class, "userId", userId);
    HashMap<String, Perm> currentPerms = new HashMap<String, Perm>();
    for (Perm perm : currentPermsList) {
      currentPerms.put(perm.getName(), perm);
    }
    for (String permName : perms) {
      Perm perm;
      boolean currentPerm = false;
      if (currentPerms.containsKey(permName)) {
        currentPerm = currentPerms.get(permName).getValue();
      }
      boolean newPerm = false;
      if (newPerms.containsKey(permName)) {
        newPerm = newPerms.get(permName);
      }
      if (newPerm == currentPerm) {
        continue;
      }
      if (currentPerms.containsKey(permName)) {
        perm = currentPerms.get(permName);
        if (newPerm) {
          perm.setValue(newPerm);
          _datastore.update(perm);
          continue;
        }
        _datastore.delete(perm);
        continue;
      }
      if (!newPerm) {
        continue;
      }
      perm = new Perm();
      perm.setUserId(userId);
      perm.setValue(newPerm);
      perm.setName(permName);
      _datastore.insert(perm);
    }
  }

  public boolean hasPerm(String perm) {
    return hasPerm(BaseSecurityService.getBaseUserIfAny(), perm);
  }

  public boolean hasPerm(BaseUser user, String perm) {
    if (user == null) {
      return false;
    }
    Map<String, Boolean> map = byUser(user.getId());
    if (!map.containsKey(perm)) {
      return false;
    }
    return map.get(perm);
  }

  public Map<String, Boolean> byUser(long userId) {
    Object cached = _cache.get(CACHE_PREFIX + userId);
    if (cached != null) {
      @SuppressWarnings("unchecked")
      Map<String, Boolean> map = (Map<String, Boolean>) cached;
      return map;
    }
    List<Perm> perms = _datastore.byAttribute(Perm.class, "userId", userId);
    HashMap<String, Boolean> map = new HashMap<String, Boolean>();
    for (Perm perm : perms) {
      map.put(perm.getName(), perm.getValue());
    }
    if (!map.isEmpty()) {
      _cache.put(CACHE_PREFIX + userId, map);
    }
    return map;
  }

  public void flushCache(long userId) {
    _cache.delete(CACHE_PREFIX + userId);
  }
}
