/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.service;

import java.util.ArrayList;
import java.util.List;

import ch.epfl.kis.polywiki.cache.ICacheService;
import ch.epfl.kis.polywiki.datastore.IDatastoreService;
import ch.epfl.kis.polywiki.service.AnnotationService;

import ch.epfl.kis.polywiki.datastore.Sort;
import ch.epfl.kis.polywiki.system.Factory;

/**
 * The base of the business-object services. Phase 2 of the Appilis ejection:
 * faithful port of com.appilis.core.service.BusinessObjectService. Living in
 * the service package means every polywiki service rebases onto it without any
 * source change (same-package classes win over wildcard imports). Phase 7 of
 * the Appilis ejection: the {@link ServiceMeta} annotation and the
 * {@link AnnotationService} reader are polywiki's now; the security service
 * moved to this package in Phase 3.
 */
public abstract class BusinessObjectService {

  protected static final IDatastoreService _datastore = Factory.datastore();
  protected static final ICacheService _cache = Factory.cache();
  private List<IBusinessObjectServiceListener> _listeners = new ArrayList<IBusinessObjectServiceListener>();

  public void addListener(IBusinessObjectServiceListener listener) {
    for (IBusinessObjectServiceListener _listener : this._listeners) {
      if (!listener.getClass().equals(_listener.getClass())) {
        continue;
      }
      return;
    }
    this._listeners.add(listener);
  }

  public void removeListener(IBusinessObjectServiceListener listener) {
    this._listeners.remove(listener);
  }

  public List<IBusinessObjectServiceListener> getListeners() {
    return this._listeners;
  }

  protected void preInsert(Object object) {
    BusinessObjectServiceEvent event = new BusinessObjectServiceEvent(object);
    for (IBusinessObjectServiceListener listener : this._listeners) {
      listener.preInsert(event);
    }
  }

  protected void postInsert(Object object) {
    BusinessObjectServiceEvent event = new BusinessObjectServiceEvent(object);
    for (IBusinessObjectServiceListener listener : this._listeners) {
      listener.postInsert(event);
    }
  }

  protected void preUpdate(Object object) {
    BusinessObjectServiceEvent event = new BusinessObjectServiceEvent(object);
    for (IBusinessObjectServiceListener listener : this._listeners) {
      listener.preUpdate(event);
    }
  }

  protected void postUpdate(Object object) {
    BusinessObjectServiceEvent event = new BusinessObjectServiceEvent(object);
    for (IBusinessObjectServiceListener listener : this._listeners) {
      listener.postUpdate(event);
    }
  }

  protected void preDelete(Object object) {
    BusinessObjectServiceEvent event = new BusinessObjectServiceEvent(object);
    for (IBusinessObjectServiceListener listener : this._listeners) {
      listener.preDelete(event);
    }
  }

  protected void postDelete(Object object) {
    BusinessObjectServiceEvent event = new BusinessObjectServiceEvent(object);
    for (IBusinessObjectServiceListener _listener : this._listeners) {
      _listener.postDelete(event);
    }
  }

  @SuppressWarnings("unchecked")
  public Class objectClass() {
    return AnnotationService.getServiceMeta(this.getClass()).objectClass();
  }

  public long count() {
    return _datastore.count(this.objectClass());
  }

  @SuppressWarnings("unchecked")
  public List all(Sort sort, int offset, int limit) {
    return _datastore.all(this.objectClass(), Sort.toWire(sort), offset, limit);
  }

  protected void checkPerm(String perm) {
    BaseSecurityService.checkPerm(perm);
  }
}
