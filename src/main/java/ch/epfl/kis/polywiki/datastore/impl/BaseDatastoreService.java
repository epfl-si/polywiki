/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.datastore.impl;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import ch.epfl.kis.polywiki.cache.ICacheService;
import ch.epfl.kis.polywiki.datastore.IDatastoreService;

import ch.epfl.kis.polywiki.datastore.Sort;
import ch.epfl.kis.polywiki.system.Factory;

/**
 * Datastore base: cached query variants plus first/last helpers. Phase 2 of
 * the Appilis ejection: faithful port of
 * com.appilis.core.datastore.impl.BaseDatastoreService. Phase 7 of the
 * Appilis ejection: the IDatastoreService/ICacheService API types are now
 * polywiki's; the class also still implements the jar IDatastoreService -
 * the live tests' jar BaseTest resolves the datastore through the jar
 * Factory, which casts to it (bridge until the jar leaves the classpath).
 */
public abstract class BaseDatastoreService implements IDatastoreService, com.appilis.core.datastore.IDatastoreService {

  protected static final ICacheService _cache = Factory.cache();
  private static final Map<String, Map<String, String>> _allowedSort = new HashMap<String, Map<String, String>>();

  @Override
  public void addAllowedSort(Class klass, String sort) {
    BaseDatastoreService.addAllowedSortStatic(klass, sort);
  }

  protected static void addAllowedSortStatic(Class klass, String sort) {
    Map<String, String> attributes = _allowedSort.get(klass.getName());
    if (attributes == null) {
      attributes = new HashMap<String, String>();
      _allowedSort.put(klass.getName(), attributes);
    }
    attributes.put(sort, null);
  }

  protected boolean isSortAllowed(String klass, String sort) {
    if (sort == null) {
      return true;
    }
    Sort sortSpec = Sort.fromWire(sort);
    Map<String, String> allowed = _allowedSort.get(klass);
    return sortSpec != null && allowed != null && allowed.containsKey(sortSpec.column());
  }

  @Override
  public long countByAttributeCache(Class klass, String attribute, Object value, int ttl) {
    String cacheKey = "countByAttribute-" + klass.getName() + "-" + attribute + "-" + value;
    Object cache = _cache.get(cacheKey);
    if (cache != null) {
      return (Long) cache;
    }
    long result = this.countByAttribute(klass, attribute, value);
    if (result != 0L) {
      _cache.put(cacheKey, result, ttl);
    }
    return result;
  }

  @Override
  @SuppressWarnings("unchecked")
  public <T> List<T> byAttributeCache(Class<? extends T> klass, String attribute, Object value, String sort, int offset, int limit, int ttl) {
    String cacheKey = this.byAttributeCacheKey(klass, attribute, value, sort, offset, limit);
    Object cache = _cache.get(cacheKey);
    if (cache != null) {
      return (List<T>) cache;
    }
    List<T> result = this.byAttribute(klass, attribute, value, sort, offset, limit);
    if (!result.isEmpty()) {
      _cache.put(cacheKey, result, ttl);
    }
    return result;
  }

  @Override
  public String byAttributeCacheKey(Class klass, String attribute, Object value, String sort, int offset, int limit) {
    return "byAttribute-" + klass.getName() + "-" + attribute + "-" + value + "-" + sort + "-" + offset + "-" + limit;
  }

  @Override
  @SuppressWarnings("unchecked")
  public <T> T firstByAttributeCache(Class<? extends T> klass, String attribute, Object value, int ttl) {
    String cacheKey = this.firstByAttributeCacheKey(klass, attribute, value);
    Object cache = _cache.get(cacheKey);
    if (cache != null) {
      return (T) cache;
    }
    T result = this.firstByAttribute(klass, attribute, value);
    if (result != null) {
      _cache.put(cacheKey, result, ttl);
    }
    return result;
  }

  @Override
  public String firstByAttributeCacheKey(Class klass, String attribute, Object value) {
    return "firstByAttribute-" + klass.getName() + "-" + attribute + "-" + value;
  }

  @Override
  public <T> T first(Class<? extends T> klass) {
    List<T> all = this.all(klass, Sort.asc("created").toWire(), 0, 1);
    return all.get(0);
  }

  @Override
  public <T> T last(Class<? extends T> klass) {
    List<T> all = this.all(klass, Sort.desc("created").toWire(), 0, 1);
    return all.get(0);
  }
}
