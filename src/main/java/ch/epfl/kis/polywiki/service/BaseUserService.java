/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.service;

import ch.epfl.kis.polywiki.model.BaseUser;

/**
 * The base of the user services: the failed-login bookkeeping. Phase 3 of the
 * Appilis ejection: faithful port of com.appilis.core.service.app.BaseUserService.
 */
public class BaseUserService extends BusinessObjectService {

  public void failedLogin(BaseUser user) {
    user.setFailedLogins(user.getFailedLogins() + 1);
    _datastore.update(user);
  }
}
