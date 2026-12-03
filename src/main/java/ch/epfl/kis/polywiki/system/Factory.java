/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.system;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import ch.epfl.kis.polywiki.cache.ICacheService;
import ch.epfl.kis.polywiki.datastore.IDatastoreService;
import ch.epfl.kis.polywiki.mail.IMailService;

import ch.epfl.kis.polywiki.role.IRoleService;

/**
 * The service locator.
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
    return (IRoleService) get("polywiki.factory.roleService");
  }

  public static IDatastoreService datastore() {
    return (IDatastoreService) get("polywiki.factory.datastore");
  }

  public static IMailService mail() {
    return (IMailService) get("polywiki.factory.mail");
  }

  public static ICacheService cache() {
    return (ICacheService) get("polywiki.factory.cache");
  }
}
