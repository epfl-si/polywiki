/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.datastore;

import java.util.Date;
import java.util.List;

/**
 * The persistence contract: implemented by
 * {@link ch.epfl.kis.polywiki.datastore.impl.hibernate.HibernateDatastoreService}
 * and resolved by the Factory from the "appilis.factory.datastore" property.
 * Phase 7 of the Appilis ejection: faithful port of
 * com.appilis.core.datastore.IDatastoreService. The class also still
 * implements the jar interface: the live tests' jar BaseTest resolves the
 * datastore through the jar Factory, which casts to it - the bridge dies
 * when the jar leaves the classpath.
 */
public interface IDatastoreService {

  void insert(Object object);

  void update(Object object);

  void delete(Object object);

  void delete(Class klass, long id);

  void deleteAll(Class klass);

  <T> T get(Class<? extends T> klass, long id);

  <T> T first(Class<? extends T> klass);

  <T> T last(Class<? extends T> klass);

  long count(Class klass);

  <T> List<T> all(Class<? extends T> klass);

  <T> List<T> all(Class<? extends T> klass, String sort, int offset, int limit);

  <T> List<T> byDate(Class<? extends T> klass, String attribute, Date date, String sort, int offset, int limit);

  <T> List<T> beforeDate(Class<? extends T> klass, String attribute, Date date, String sort, int offset, int limit);

  <T> List<T> byAttribute(Class<? extends T> klass, String attribute, Object value);

  <T> List<T> byAttributeOr(Class<? extends T> klass, String attribute, Object[] values, String sort, int offset, int limit);

  <T> List<T> byAttribute(Class<? extends T> klass, String attribute, Object value, String sort, int offset, int limit);

  <T> List<T> byAttributeCache(Class<? extends T> klass, String attribute, Object value, String sort, int offset, int limit, int cacheSeconds);

  String byAttributeCacheKey(Class klass, String attribute, Object value, String sort, int offset, int limit);

  <T> List<T> byAttributeLike(Class<? extends T> klass, String attribute, String value, String sort, int offset, int limit);

  <T> T firstByAttribute(Class<? extends T> klass, String attribute, Object value);

  <T> T firstByAttributeCache(Class<? extends T> klass, String attribute, Object value, int cacheSeconds);

  String firstByAttributeCacheKey(Class klass, String attribute, Object value);

  long countByAttribute(Class klass, String attribute, Object value);

  long countByDate(Class klass, String attribute, Date date);

  long countByAttributeCache(Class klass, String attribute, Object value, int cacheSeconds);

  long countByNonNullAttribute(Class klass, String attribute);

  <T> List<T> byAttributes(Class<? extends T> klass, String[] attributes, Object[] values);

  <T> List<T> byAttributes(Class<? extends T> klass, String[] attributes, Object[] values, String sort, int offset, int limit);

  <T> T firstByAttributes(Class<? extends T> klass, String[] attributes, Object[] values);

  long countByAttributes(Class klass, String[] attributes, Object[] values, int cacheSeconds);

  <T> List<T> byQuery(Class<? extends T> klass, String query, Object[] parameters);

  <T> List<T> byQuery(Class<? extends T> klass, String query, Object[] parameters, String sort, int offset, int limit);

  long countByQuery(String query, Object[] parameters);

  <T> T firstByQuery(Class<? extends T> klass, String query, Object[] parameters);

  long count(String query);

  void beginTransaction();

  void commitTransaction();

  void rollbackTransaction();

  void addAllowedSort(Class klass, String attribute);

  int sqlUpdate(String query);
}
