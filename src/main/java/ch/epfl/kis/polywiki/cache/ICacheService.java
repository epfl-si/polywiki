/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.cache;

/**
 * The cache contract: implemented by
 * {@link ch.epfl.kis.polywiki.cache.impl.ehcache.EhCacheService} and resolved
 * by the Factory from the "appilis.factory.cache" property. Phase 7 of the
 * Appilis ejection: faithful port of com.appilis.core.cache.ICacheService.
 */
public interface ICacheService {

  Object get(String key);

  void put(String key, Object value);

  void put(String key, Object value, int seconds);

  void delete(String key);

  void flush();
}
