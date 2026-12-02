/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.system;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import com.appilis.core.cache.ICacheService;
import com.appilis.core.datastore.IDatastoreService;
import com.appilis.core.mail.IMailService;
import com.appilis.core.payment.IPaymentService;
import com.appilis.core.system.Config;

import ch.epfl.kis.polywiki.role.IRoleService;

/**
 * The service locator. Phase 3 of the Appilis ejection: this registry is now
 * polywiki-owned and no longer delegates to the jar Factory. The property keys
 * still drive implementation selection (renamed in Phase 6), and the jar
 * Factory remains for the remaining jar-internal callers (jar Controller
 * statics) until Phase 6 - it resolves the same properties to the same
 * polywiki classes, and the heavy services (SessionFactory, CacheManager)
 * are static, so the two registries share all real resources.
 */
public class Factory {

  private static final Map<String, Object> _services = new ConcurrentHashMap<String, Object>();

  public static <T> T get(String applicationProperty) {
    Object service = _services.get(applicationProperty);
    if (service == null) {
      String className = Config.get(applicationProperty);
      if (className == null) {
        return null;
      }
      try {
        service = Class.forName(className).getDeclaredConstructor().newInstance();
      }
      catch (Exception e) {
        throw new RuntimeException(e);
      }
      _services.put(applicationProperty, service);
    }
    @SuppressWarnings("unchecked")
    T typedService = (T) service;
    return typedService;
  }

  public static <T> T get(Class<? extends T> klass) {
    Object service = _services.get(klass.getName());
    if (service == null) {
      try {
        service = klass.getDeclaredConstructor().newInstance();
      }
      catch (Exception e) {
        throw new RuntimeException(e);
      }
      _services.put(klass.getName(), service);
    }
    @SuppressWarnings("unchecked")
    T typedService = (T) service;
    return typedService;
  }

  public static IRoleService roleService() {
    return (IRoleService) get("appilis.factory.roleService");
  }

  public static IDatastoreService datastore() {
    return (IDatastoreService) get("appilis.factory.datastore");
  }

  public static IMailService mail() {
    return (IMailService) get("appilis.factory.mail");
  }

  public static ICacheService cache() {
    return (ICacheService) get("appilis.factory.cache");
  }

  public static IPaymentService payment() {
    return (IPaymentService) get("appilis.factory.payment");
  }
}
