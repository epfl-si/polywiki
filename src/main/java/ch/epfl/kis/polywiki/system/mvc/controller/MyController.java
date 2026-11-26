/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.system.mvc.controller;

import java.util.List;

import ch.epfl.kis.polywiki.model.BaseUser;
import ch.epfl.kis.polywiki.service.BaseSecurityService;

/**
 * A {@link ListController} restricted to the objects owned by the logged-in
 * user (phase 1 of the Appilis ejection: faithful port of
 * com.appilis.core.mvc.controller.MyController).
 */
public class MyController extends ListController {

  @Override
  public String securityCheck(Object object) throws Exception {
    this.noCache();
    return this.securityCheckLoggedUser();
  }

  @Override
  public String getControllerType() {
    return "my";
  }

  @Override
  protected long count() throws Exception {
    BaseUser user = BaseSecurityService.getBaseUser();
    return _datastore.countByAttribute(this.getObjectClass(), "userId", user.getId());
  }

  @Override
  @SuppressWarnings("unchecked")
  protected List find(String sort, int offset, int limit) throws Exception {
    BaseUser user = BaseSecurityService.getBaseUser();
    return _datastore.byAttribute(this.getObjectClass(), "userId", user.getId(), sort, offset, limit);
  }

  @Override
  public String[] getDefaultNavigation() {
    return new String[] { this.getObjectType() + ".my" };
  }
}
