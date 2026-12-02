/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.system;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import ch.epfl.kis.polywiki.cache.ICacheService;
import ch.epfl.kis.polywiki.datastore.IDatastoreService;
import ch.epfl.kis.polywiki.mail.IMailService;
import ch.epfl.kis.polywiki.payment.IPaymentService;

import ch.epfl.kis.polywiki.role.IRoleService;

/**
 * The service locator. Phase 3 of the Appilis ejection: this registry is now
 * polywiki-owned and no longer delegates to the jar Factory. Phase 6 of the
 * Appilis ejection: the polywiki code resolves services through this
 * registry only; the jar Factory remains solely for jar-internal callers
 * (the live tests' jar BaseTest bootstrap) and shares all real resources
 * (the heavy services - SessionFactory, CacheManager - are static). The
 * properties file and the appilis.* keys keep their names until the jar
 * leaves the classpath: the jar ApplicationInitializer and Factory read
 * them literally.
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
