/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.cache.impl;

import ch.epfl.kis.polywiki.cache.ICacheService;

import java.util.concurrent.ConcurrentHashMap;

/**
 * A minimal in-heap TTL cache: entries live in a ConcurrentHashMap and expire
 * lazily on read. ttl = 0 means no expiry (eternal), the semantic the callers
 * rely on.
 */
public class SimpleCacheService implements ICacheService {

  private static final ConcurrentHashMap<String, Entry> _cache = new ConcurrentHashMap<String, Entry>();

  private record Entry(Object value, long expiresAtMillis) { }

  @Override
  public Object get(String key) {
    Entry entry = _cache.get(key);
    if (entry == null) {
      return null;
    }
    if (entry.expiresAtMillis() > 0 && entry.expiresAtMillis() < System.currentTimeMillis()) {
      _cache.remove(key);
      return null;
    }
    return entry.value();
  }

  @Override
  public void put(String key, Object value) {
    _cache.put(key, new Entry(value, 0));
  }

  @Override
  public void put(String key, Object value, int seconds) {
    _cache.put(key, new Entry(value, (seconds == 0) ? 0 : System.currentTimeMillis() + seconds * 1000L));
  }

  @Override
  public void delete(String key) {
    _cache.remove(key);
  }

  @Override
  public void flush() {
    // no-op: entries expire lazily on read
  }
}
