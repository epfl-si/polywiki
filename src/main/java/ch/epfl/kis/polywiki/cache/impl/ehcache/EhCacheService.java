/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.cache.impl.ehcache;

import java.io.Serializable;

import com.appilis.core.cache.ICacheService;

import ch.epfl.kis.polywiki.util.FileUtil;

import net.sf.ehcache.Cache;
import net.sf.ehcache.CacheManager;
import net.sf.ehcache.Element;

/**
 * The ehcache-backed cache service. Phase 2 of the Appilis ejection: faithful
 * port of com.appilis.core.cache.impl.ehcache.EhCacheService, implementing the
 * jar ICacheService API type. Configured in appilis.application.properties
 * (appilis.factory.cache); reads /ehcache.xml exactly like the jar version.
 */
public class EhCacheService implements ICacheService {

  private static Cache _cache;

  @Override
  public Object get(String key) {
    Element element = _cache.get((Serializable) key);
    if (element == null) {
      return null;
    }
    return element.getObjectValue();
  }

  @Override
  public void put(String key, Object value) {
    _cache.put(new Element(key, value));
  }

  @Override
  public void put(String key, Object value, int ttl) {
    Element element = new Element(key, value);
    if (ttl != 0) {
      element.setTimeToLive(ttl);
    }
    _cache.put(element);
  }

  @Override
  public void delete(String key) {
    _cache.remove((Serializable) key);
  }

  @Override
  public void flush() {
    _cache.flush();
  }

  static {
    CacheManager manager = CacheManager.newInstance(FileUtil.getAbsolutePath("/ehcache.xml"));
    _cache = manager.getCache("infinite");
  }
}
