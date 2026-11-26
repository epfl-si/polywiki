/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.system;

import com.appilis.core.cache.ICacheService;
import com.appilis.core.datastore.IDatastoreService;
import com.appilis.core.mail.IMailService;
import com.appilis.core.payment.IPaymentService;
import com.appilis.core.role.IRoleService;

/**
 * The service locator. Phase 2 of the Appilis ejection: the call sites now
 * reference this polywiki class, which still delegates to the jar's Factory so
 * the whole application keeps sharing ONE service cache (the jar's security
 * and taglib layer keeps calling the jar Factory internally until phases 3-5).
 * Phase 3 gives this class its own registry.
 */
public class Factory {

  public static <T> T get(String applicationProperty) {
    return com.appilis.core.system.Factory.get(applicationProperty);
  }

  public static <T> T get(Class<? extends T> klass) {
    return com.appilis.core.system.Factory.get(klass);
  }

  public static IRoleService roleService() {
    return com.appilis.core.system.Factory.roleService();
  }

  public static IDatastoreService datastore() {
    return com.appilis.core.system.Factory.datastore();
  }

  public static IMailService mail() {
    return com.appilis.core.system.Factory.mail();
  }

  public static ICacheService cache() {
    return com.appilis.core.system.Factory.cache();
  }

  public static IPaymentService payment() {
    return com.appilis.core.system.Factory.payment();
  }
}
