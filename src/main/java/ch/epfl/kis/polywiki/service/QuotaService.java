/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.service;

import ch.epfl.kis.polywiki.service.ServiceMeta;
import ch.epfl.kis.polywiki.system.Config;

import ch.epfl.kis.polywiki.model.Quota;

/**
 * Per-user, per-action rate limiting, thresholded by application properties
 * (the action name is the property key). Phase 3 of the Appilis ejection:
 * faithful port of com.appilis.core.service.app.QuotaService. The
 * {@link ServiceMeta} annotation stays on the jar until Phase 4 (it feeds
 * BusinessObjectService.objectClass()).
 */
@ServiceMeta(objectClass = Quota.class)
public class QuotaService extends BusinessObjectService {

  public boolean hasEnoughQuota(long userId, String action) {
    boolean hasEnoughQuota;
    int quotaProperty;
    try {
      quotaProperty = Config.getInt(action);
    }
    catch (NumberFormatException e) {
      throw new RuntimeException("Application property " + action + " is not defined");
    }
    if (quotaProperty == 0) {
      return false;
    }
    Quota quota = byUserAndAction(userId, action);
    if (quota == null) {
      quota = new Quota();
      quota.setUserId(userId);
      quota.setAction(action);
      quota.setCount(1);
      _datastore.insert(quota);
      return true;
    }
    quota.setCount(quota.getCount() + 1);
    hasEnoughQuota = quota.getCount() <= quotaProperty;
    if (hasEnoughQuota) {
      _datastore.update(quota);
    }
    return hasEnoughQuota;
  }

  public Quota byUserAndAction(long userId, String action) {
    String[] attributes = new String[] { "userId", "action" };
    Object[] values = new Object[] { userId, action };
    return _datastore.firstByAttributes(Quota.class, attributes, values);
  }
}
