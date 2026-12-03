/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.datastore.impl.hibernate;

import java.io.Serializable;
import java.util.Date;
import java.util.List;
import java.util.Map;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.boot.MetadataSources;
import org.hibernate.boot.registry.StandardServiceRegistry;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import org.hibernate.cfg.Configuration;
import org.hibernate.query.NativeQuery;
import org.hibernate.query.Query;
import org.joda.time.DateTime;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ch.epfl.kis.polywiki.datastore.IDatastoreService;

import ch.epfl.kis.polywiki.datastore.Sort;
import ch.epfl.kis.polywiki.datastore.impl.BaseDatastoreService;

/**
 * The Hibernate datastore. Configured in polywiki.application.properties
(polywiki.factory.datastore); reads hibernate.cfg.xml from the classpath.
 */
@SuppressWarnings({"unchecked", "rawtypes"})
public class HibernateDatastoreService extends BaseDatastoreService {

  private static final ThreadLocal<Transaction> _threadTransaction = new ThreadLocal<Transaction>();
  private static final Logger _log = LoggerFactory.getLogger(HibernateDatastoreService.class);
  private static SessionFactory _sessionFactory = null;

  private Session getSession() {
    return _sessionFactory.getCurrentSession();
  }

  @Override
  public void beginTransaction() {
    Session session = this.getSession();
    Transaction transaction = session.beginTransaction();
    _threadTransaction.set(transaction);
  }

  @Override
  public void commitTransaction() {
    Transaction transaction = _threadTransaction.get();
    transaction.commit();
    _threadTransaction.set(null);
  }

  @Override
  public void rollbackTransaction() {
    Transaction transaction = _threadTransaction.get();
    transaction.rollback();
    _threadTransaction.set(null);
  }

  private Transaction getTransaction(Session session) {
    Transaction transaction = _threadTransaction.get();
    if (transaction != null) {
      return transaction;
    }
    return session.beginTransaction();
  }

  private void commit(Transaction transaction) {
    if (_threadTransaction.get() != null) {
      return;
    }
    transaction.commit();
  }

  private void handleError(Throwable e, Transaction transaction) {
    _log.error(e.getMessage(), e);
    if (transaction != null) {
      transaction.rollback();
    }
  }

  @Override
  public void insert(Object object) {
    Transaction transaction = null;
    try {
      Session session = this.getSession();
      transaction = this.getTransaction(session);
      session.persist(object);
      this.commit(transaction);
    }
    catch (Throwable e) {
      this.handleError(e, transaction);
      throw new RuntimeException(e);
    }
  }

  @Override
  public void update(Object object) {
    Transaction transaction = null;
    try {
      Session session = this.getSession();
      transaction = this.getTransaction(session);
      session.merge(object);
      this.commit(transaction);
    }
    catch (Throwable e) {
      this.handleError(e, transaction);
      throw new RuntimeException(e);
    }
  }

  @Override
  public int sqlUpdate(String query) {
    Transaction transaction = null;
    try {
      Session session = this.getSession();
      transaction = this.getTransaction(session);
      NativeQuery<?> updateQuery = session.createNativeQuery(query);
      int result = updateQuery.executeUpdate();
      this.commit(transaction);
      return result;
    }
    catch (Throwable e) {
      this.handleError(e, transaction);
      throw new RuntimeException(e);
    }
  }

  @Override
  public void delete(Object object) {
    Transaction transaction = null;
    try {
      Session session = this.getSession();
      transaction = this.getTransaction(session);
      session.remove(object);
      this.commit(transaction);
    }
    catch (Throwable e) {
      this.handleError(e, transaction);
      throw new RuntimeException(e);
    }
  }

  @Override
  public void delete(Class klass, long id) {
    this.delete(this.get(klass, id));
  }

  @Override
  public void deleteAll(Class klass) {
    Transaction transaction = null;
    try {
      Session session = this.getSession();
      transaction = this.getTransaction(session);
      Query query = session.createQuery("DELETE FROM " + klass.getName());
      query.executeUpdate();
      this.commit(transaction);
    }
    catch (Throwable e) {
      this.handleError(e, transaction);
      throw new RuntimeException(e);
    }
  }

  @Override
  public <T> T get(Class<? extends T> klass, long id) {
    Transaction transaction = null;
    try {
      if (id == 0L) {
        return null;
      }
      Session session = this.getSession();
      transaction = this.getTransaction(session);
      Object result = session.get(klass, (Serializable) Long.valueOf(id));
      this.commit(transaction);
      return (T) result;
    }
    catch (Throwable e) {
      this.handleError(e, transaction);
      throw new RuntimeException(e);
    }
  }

  @Override
  public <T> T firstByAttribute(Class<? extends T> klass, String attribute, Object value) {
    List<T> result = this.byAttribute(klass, attribute, value, null, 0, 1);
    if (result.isEmpty()) {
      return null;
    }
    return result.get(0);
  }

  @Override
  public long countByAttribute(Class klass, String attribute, Object value) {
    Transaction transaction = null;
    try {
      Session session = this.getSession();
      transaction = this.getTransaction(session);
      Query query = session.createQuery("SELECT COUNT(*) FROM " + klass.getName() + " WHERE " + attribute + " = ?1");
      query.setParameter(1, value);
      Long result = (Long) query.uniqueResult();
      this.commit(transaction);
      return result;
    }
    catch (Throwable e) {
      this.handleError(e, transaction);
      throw new RuntimeException(e);
    }
  }

  @Override
  public long countByNonNullAttribute(Class klass, String attribute) {
    Transaction transaction = null;
    try {
      Session session = this.getSession();
      transaction = this.getTransaction(session);
      Query query = session.createQuery("SELECT COUNT(*) FROM " + klass.getName() + " WHERE " + attribute + " IS NOT NULL");
      Long result = (Long) query.uniqueResult();
      this.commit(transaction);
      return result;
    }
    catch (Throwable e) {
      this.handleError(e, transaction);
      throw new RuntimeException(e);
    }
  }

  @Override
  public long countByAttributes(Class klass, String[] attributes, Object[] values, int limit) {
    Transaction transaction = null;
    try {
      Session session = this.getSession();
      transaction = this.getTransaction(session);
      StringBuilder queryBuilder = new StringBuilder("SELECT COUNT(*) FROM " + klass.getName() + " WHERE " + attributes[0] + " = ?1");
      for (int i = 1; i < attributes.length; ++i) {
        queryBuilder.append(" AND ").append(attributes[i]).append(" = ?").append(i + 1);
      }
      Query query = session.createQuery(queryBuilder.toString());
      for (int i = 0; i < attributes.length; ++i) {
        query.setParameter(i + 1, values[i]);
      }
      Long result = (Long) query.uniqueResult();
      this.commit(transaction);
      return result;
    }
    catch (Throwable e) {
      this.handleError(e, transaction);
      throw new RuntimeException(e);
    }
  }

  @Override
  public <T> List<T> all(Class<? extends T> klass) {
    Transaction transaction = null;
    try {
      Session session = this.getSession();
      transaction = this.getTransaction(session);
      Query query = session.createQuery("FROM " + klass.getName());
      List result = query.getResultList();
      this.commit(transaction);
      return result;
    }
    catch (Throwable e) {
      this.handleError(e, transaction);
      throw new RuntimeException(e);
    }
  }

  @Override
  public <T> List<T> byAttribute(Class<? extends T> klass, String attribute, Object value) {
    Transaction transaction = null;
    try {
      Session session = this.getSession();
      transaction = this.getTransaction(session);
      Query query = session.createQuery("FROM " + klass.getName() + " WHERE " + attribute + " = ?1");
      query.setParameter(1, value);
      List result = query.getResultList();
      this.commit(transaction);
      return result;
    }
    catch (Throwable e) {
      this.handleError(e, transaction);
      throw new RuntimeException(e);
    }
  }

  @Override
  public <T> List<T> byAttribute(Class<? extends T> klass, String attribute, Object value, String sort, int offset, int limit) {
    Transaction transaction = null;
    try {
      sort = HibernateDatastoreService.getCleanSort(sort);
      Session session = this.getSession();
      transaction = this.getTransaction(session);
      Query query = sort != null ? session.createQuery("FROM " + klass.getName() + " WHERE " + attribute + " = ?1 ORDER BY " + sort) : session.createQuery("FROM " + klass.getName() + " WHERE " + attribute + " = ?1");
      query.setParameter(1, value);
      query.setFirstResult(offset);
      query.setMaxResults(limit);
      List result = query.getResultList();
      this.commit(transaction);
      return result;
    }
    catch (Throwable e) {
      this.handleError(e, transaction);
      throw new RuntimeException(e);
    }
  }

  @Override
  public <T> List<T> byAttributeLike(Class<? extends T> klass, String attribute, String value, String sort, int offset, int limit) {
    Transaction transaction = null;
    try {
      sort = HibernateDatastoreService.getCleanSort(sort);
      value = "%" + value + "%";
      Session session = this.getSession();
      transaction = this.getTransaction(session);
      Query query = sort != null ? session.createQuery("FROM " + klass.getName() + " WHERE " + attribute + " LIKE ?1 ORDER BY " + sort) : session.createQuery("FROM " + klass.getName() + " WHERE " + attribute + " LIKE ?1");
      query.setParameter(1, value);
      query.setFirstResult(offset);
      query.setMaxResults(limit);
      List result = query.getResultList();
      this.commit(transaction);
      return result;
    }
    catch (Throwable e) {
      this.handleError(e, transaction);
      throw new RuntimeException(e);
    }
  }

  @Override
  public long count(Class klass) {
    return this.count("SELECT COUNT(*) FROM " + klass.getName());
  }

  @Override
  public long count(String countQuery) {
    Transaction transaction = null;
    try {
      Session session = this.getSession();
      transaction = this.getTransaction(session);
      Long result = (Long) session.createQuery(countQuery).uniqueResult();
      this.commit(transaction);
      return result;
    }
    catch (Throwable e) {
      this.handleError(e, transaction);
      throw new RuntimeException(e);
    }
  }

  @Override
  public <T> List<T> all(Class<? extends T> klass, String sort, int offset, int limit) {
    Transaction transaction = null;
    try {
      sort = HibernateDatastoreService.getCleanSort(sort);
      Session session = this.getSession();
      transaction = this.getTransaction(session);
      Query query = sort != null ? session.createQuery("FROM " + klass.getName() + " ORDER BY " + sort) : session.createQuery("FROM " + klass.getName());
      query.setFirstResult(offset);
      query.setMaxResults(limit);
      List result = query.getResultList();
      this.commit(transaction);
      return result;
    }
    catch (Throwable e) {
      this.handleError(e, transaction);
      throw new RuntimeException(e);
    }
  }

  @Override
  public <T> List<T> byDate(Class<? extends T> klass, String attribute, Date value, String sort, int offset, int limit) {
    Transaction transaction = null;
    try {
      sort = HibernateDatastoreService.getCleanSort(sort);
      DateTime startDate = new DateTime(value).toLocalDate().toDateTimeAtStartOfDay();
      DateTime endDate = new DateTime(startDate).plusDays(1);
      Session session = this.getSession();
      transaction = this.getTransaction(session);
      StringBuilder queryBuilder = new StringBuilder();
      queryBuilder.append("FROM ").append(klass.getName()).append(" WHERE ").append(attribute).append(" >= ?1 ").append(" AND ").append(attribute).append(" < ?2");
      if (sort != null) {
        queryBuilder.append(" ORDER BY ").append(sort);
      }
      Query query = session.createQuery(queryBuilder.toString());
      query.setParameter(1, startDate.toDate());
      query.setParameter(2, endDate.toDate());
      query.setFirstResult(offset);
      query.setMaxResults(limit);
      List result = query.getResultList();
      this.commit(transaction);
      return result;
    }
    catch (Throwable e) {
      this.handleError(e, transaction);
      throw new RuntimeException(e);
    }
  }

  @Override
  public long countByDate(Class klass, String attribute, Date value) {
    Transaction transaction = null;
    try {
      DateTime startDate = new DateTime(value).toLocalDate().toDateTimeAtStartOfDay();
      DateTime endDate = new DateTime(startDate).plusDays(1);
      Session session = this.getSession();
      transaction = this.getTransaction(session);
      StringBuilder queryBuilder = new StringBuilder();
      queryBuilder.append("SELECT COUNT(*) FROM ").append(klass.getName()).append(" WHERE ").append(attribute).append(" >= ?1 ").append(" AND ").append(attribute).append(" < ?2");
      Query query = session.createQuery(queryBuilder.toString());
      query.setParameter(1, startDate.toDate());
      query.setParameter(2, endDate.toDate());
      Long result = (Long) query.uniqueResult();
      this.commit(transaction);
      return result;
    }
    catch (Throwable e) {
      this.handleError(e, transaction);
      throw new RuntimeException(e);
    }
  }

  @Override
  public <T> List<T> beforeDate(Class<? extends T> klass, String attribute, Date value, String sort, int offset, int limit) {
    Transaction transaction = null;
    try {
      sort = HibernateDatastoreService.getCleanSort(sort);
      DateTime startDate = new DateTime(value).toLocalDate().toDateTimeAtStartOfDay();
      Session session = this.getSession();
      transaction = this.getTransaction(session);
      StringBuilder queryBuilder = new StringBuilder();
      queryBuilder.append("FROM ").append(klass.getName()).append(" WHERE ").append(attribute).append(" < ?1");
      if (sort != null) {
        queryBuilder.append(" ORDER BY ").append(sort);
      }
      Query query = session.createQuery(queryBuilder.toString());
      query.setParameter(1, startDate.toDate());
      query.setFirstResult(offset);
      query.setMaxResults(limit);
      List result = query.getResultList();
      this.commit(transaction);
      return result;
    }
    catch (Throwable e) {
      this.handleError(e, transaction);
      throw new RuntimeException(e);
    }
  }

  @Override
  public <T> List<T> byAttributeOr(Class<? extends T> klass, String attribute, Object[] values, String sort, int offset, int limit) {
    Transaction transaction = null;
    try {
      sort = HibernateDatastoreService.getCleanSort(sort);
      Session session = this.getSession();
      transaction = this.getTransaction(session);
      StringBuilder queryBuilder = new StringBuilder();
      queryBuilder.append("FROM ").append(klass.getName()).append(" WHERE ").append(attribute).append(" = ?1");
      for (int i = 1; i < values.length; ++i) {
        queryBuilder.append(" OR ").append(attribute).append(" = ?").append(i + 1);
      }
      if (sort != null) {
        queryBuilder.append(" ORDER BY ").append(sort);
      }
      Query query = session.createQuery(queryBuilder.toString());
      for (int i = 0; i < values.length; ++i) {
        query.setParameter(i + 1, values[i]);
      }
      List result = query.getResultList();
      query.setFirstResult(offset);
      query.setMaxResults(limit);
      this.commit(transaction);
      return result;
    }
    catch (Throwable e) {
      this.handleError(e, transaction);
      throw new RuntimeException(e);
    }
  }

  @Override
  public <T> List<T> byAttributes(Class<? extends T> klass, String[] attributes, Object[] values) {
    Transaction transaction = null;
    try {
      Session session = this.getSession();
      transaction = this.getTransaction(session);
      StringBuilder queryBuilder = new StringBuilder("FROM " + klass.getName() + " WHERE " + attributes[0] + " = ?1");
      for (int i = 1; i < attributes.length; ++i) {
        queryBuilder.append(" AND ").append(attributes[i]).append(" = ?").append(i + 1);
      }
      Query query = session.createQuery(queryBuilder.toString());
      for (int i = 0; i < attributes.length; ++i) {
        query.setParameter(i + 1, values[i]);
      }
      List result = query.getResultList();
      this.commit(transaction);
      return result;
    }
    catch (Throwable e) {
      this.handleError(e, transaction);
      throw new RuntimeException(e);
    }
  }

  @Override
  public <T> List<T> byAttributes(Class<? extends T> klass, String[] attributes, Object[] values, String sort, int offset, int limit) {
    Transaction transaction = null;
    try {
      sort = HibernateDatastoreService.getCleanSort(sort);
      Session session = this.getSession();
      transaction = this.getTransaction(session);
      StringBuilder queryBuilder = new StringBuilder("FROM " + klass.getName() + " WHERE " + attributes[0] + " = ?1");
      for (int i = 1; i < attributes.length; ++i) {
        queryBuilder.append(" AND ").append(attributes[i]).append(" = ?").append(i + 1);
      }
      if (sort != null) {
        queryBuilder.append(" ORDER BY ").append(sort);
      }
      Query query = session.createQuery(queryBuilder.toString());
      for (int i = 0; i < attributes.length; ++i) {
        query.setParameter(i + 1, values[i]);
      }
      query.setFirstResult(offset);
      if (limit != 0) {
        query.setMaxResults(limit);
      }
      List result = query.getResultList();
      this.commit(transaction);
      return result;
    }
    catch (Throwable e) {
      this.handleError(e, transaction);
      throw new RuntimeException(e);
    }
  }

  @Override
  public <T> T firstByAttributes(Class<? extends T> klass, String[] attributes, Object[] values) {
    List<T> result = this.byAttributes(klass, attributes, values, null, 0, 1);
    if (result.isEmpty()) {
      return null;
    }
    return result.get(0);
  }

  @Override
  public List byQuery(Class klass, String queryString, Object[] queryAttributes) {
    Transaction transaction = null;
    try {
      Session session = this.getSession();
      transaction = this.getTransaction(session);
      NativeQuery<?> query = session.createNativeQuery(queryString);
      query.addEntity(klass);
      if (queryAttributes != null) {
        for (int i = 0; i < queryAttributes.length; ++i) {
          query.setParameter(i + 1, queryAttributes[i]);
        }
      }
      List results = query.getResultList();
      this.commit(transaction);
      return results;
    }
    catch (Throwable e) {
      this.handleError(e, transaction);
      throw new RuntimeException(e);
    }
  }

  @Override
  public <T> T firstByQuery(Class<? extends T> klass, String queryString, Object[] queryAttributes) {
    List result = this.byQuery(klass, queryString, queryAttributes);
    if (result.isEmpty()) {
      return null;
    }
    return (T) result.get(0);
  }

  @Override
  public long countByQuery(String queryString, Object[] queryAttributes) {
    Transaction transaction = null;
    try {
      Session session = this.getSession();
      transaction = this.getTransaction(session);
      NativeQuery<?> query = session.createNativeQuery(queryString);
      if (queryAttributes != null) {
        for (int i = 0; i < queryAttributes.length; ++i) {
          query.setParameter(i + 1, queryAttributes[i]);
        }
      }
      Number result = (Number) query.uniqueResult();
      this.commit(transaction);
      return result.longValue();
    }
    catch (Throwable e) {
      this.handleError(e, transaction);
      throw new RuntimeException(e);
    }
  }

  @Override
  public List byQuery(Class klass, String queryString, Object[] queryAttributes, String sort, int offset, int limit) {
    Transaction transaction = null;
    try {
      sort = HibernateDatastoreService.getCleanSort(sort);
      Session session = this.getSession();
      transaction = this.getTransaction(session);
      NativeQuery<?> query = sort != null ? session.createNativeQuery(queryString + " ORDER BY " + sort) : session.createNativeQuery(queryString);
      if (queryAttributes != null) {
        for (int i = 0; i < queryAttributes.length; ++i) {
          query.setParameter(i + 1, queryAttributes[i]);
        }
      }
      query.addEntity(klass);
      query.setFirstResult(offset);
      query.setMaxResults(limit);
      List result = query.getResultList();
      this.commit(transaction);
      return result;
    }
    catch (Throwable e) {
      this.handleError(e, transaction);
      throw new RuntimeException(e);
    }
  }

  /**
 * Renders the sort for an ORDER BY clause. The IDatastoreService members carry sorts as wire strings
({@code [-]column}), so this is the one place left where the wire format is decoded next to SQL —
the format itself lives in {@link Sort}.
 */
  public static String getCleanSort(String sort) {
    Sort sortSpec = Sort.fromWire(sort);
    return sortSpec != null ? sortSpec.column() + " " + sortSpec.direction().name() : null;
  }

  static {
    try {
      Configuration configuration = new Configuration();
      configuration.configure();
      StandardServiceRegistry serviceRegistry = new StandardServiceRegistryBuilder().applySettings((Map) configuration.getProperties()).build();
      MetadataSources sources = new MetadataSources(serviceRegistry);
      sources.addResource("hibernate/comment.hbm.xml");
      sources.addResource("hibernate/deletedPage.hbm.xml");
      sources.addResource("hibernate/maskedWiki.hbm.xml");
      sources.addResource("hibernate/objectRole.hbm.xml");
      sources.addResource("hibernate/page.hbm.xml");
      sources.addResource("hibernate/pageArchive.hbm.xml");
      sources.addResource("hibernate/roleEntry.hbm.xml");
      sources.addResource("hibernate/subscription.hbm.xml");
      sources.addResource("hibernate/wiki.hbm.xml");
      _sessionFactory = sources.buildMetadata().buildSessionFactory();
    }
    catch (Throwable e) {
      throw new ExceptionInInitializerError(e);
    }
  }
}
