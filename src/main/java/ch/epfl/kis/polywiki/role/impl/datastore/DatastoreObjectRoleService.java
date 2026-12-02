/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.role.impl.datastore;

import java.security.Principal;
import java.util.ArrayList;
import java.util.List;

import ch.epfl.kis.polywiki.datastore.IDatastoreService;
import ch.epfl.kis.polywiki.service.ServiceMeta;

import ch.epfl.kis.polywiki.datastore.Sort;
import ch.epfl.kis.polywiki.model.BusinessObject;
import ch.epfl.kis.polywiki.role.IObjectRoleService;
import ch.epfl.kis.polywiki.role.ObjectRole;
import ch.epfl.kis.polywiki.service.BusinessObjectService;
import ch.epfl.kis.polywiki.system.Factory;

/**
 * The datastore-backed object role service. Phase 2 of the Appilis ejection:
 * faithful port of
 * com.appilis.core.role.impl.datastore.DatastoreObjectRoleService, extending
 * the polywiki service base. Declared as the service of the objectRole
 * controllers (their getDefaultService() hooks); the {@link ServiceMeta}
 * annotation stays on the jar while the jar AnnotationService reads it in
 * PolywikiRoutes.
 */
@ServiceMeta(objectType = "objectRole", objectClass = ObjectRole.class)
public class DatastoreObjectRoleService extends BusinessObjectService implements IObjectRoleService {

  private static final IDatastoreService _datastore = Factory.datastore();

  private static final String[] HAS_ROLE_ATTRIBUTES = new String[] { "principalName", "principalClassName", "role", "businessObjectId", "businessObjectClassName" };
  private static final String[] BY_BUSINESS_OBJECT_ATTRIBUTES = new String[] { "businessObjectId", "businessObjectClassName" };
  private static final String[] BY_BUSINESS_OBJECT_AND_ROLE_ATTRIBUTES = new String[] { "businessObjectId", "businessObjectClassName", "role" };

  @Override
  public boolean isDeletePossible(BusinessObject businessObject, long[] ids) {
    ArrayList<ObjectRole> toDelete = new ArrayList<ObjectRole>();
    for (long id : ids) {
      ObjectRole role = this.get(id);
      toDelete.add(role);
    }
    int administratorsToDelete = 0;
    for (ObjectRole role : toDelete) {
      if (!role.getRole().equals("administrator")) {
        continue;
      }
      ++administratorsToDelete;
    }
    long totalAdministrators = this.byBusinessObjectAndRoleCount(businessObject, "administrator");
    return (long) administratorsToDelete < totalAdministrators;
  }

  @Override
  public boolean isUpdatePossible(ObjectRole objectRole, String newRole, BusinessObject businessObject) {
    if (newRole.equals("administrator")) {
      return true;
    }
    String oldRole = objectRole.getRole();
    if (!oldRole.equals("administrator")) {
      return true;
    }
    long totalAdministrators = this.byBusinessObjectAndRoleCount(businessObject, "administrator");
    return totalAdministrators > 1L;
  }

  @Override
  public List<ObjectRole> byPrincipal(Principal principal) {
    String[] attributesNames = new String[] { "principalName", "principalClassName" };
    Object[] attributesValues = new Object[] { principal.getName(), principal.getClass().getName() };
    return _datastore.byAttributes(ObjectRole.class, attributesNames, attributesValues);
  }

  @Override
  public List<ObjectRole> all() {
    return _datastore.all(ObjectRole.class);
  }

  @Override
  public List<ObjectRole> byPrincipal(Principal principal, Class businessObjectClass) {
    String[] attributesNames = new String[] { "principalName", "principalClassName", "businessObjectClassName" };
    Object[] attributesValues = new Object[] { principal.getName(), principal.getClass().getName(), businessObjectClass.getName() };
    return _datastore.byAttributes(ObjectRole.class, attributesNames, attributesValues);
  }

  @Override
  public List<ObjectRole> byBusinessObject(BusinessObject object) {
    Object[] attributesValues = new Object[] { object.getId(), object.getClass().getName() };
    return _datastore.byAttributes(ObjectRole.class, BY_BUSINESS_OBJECT_ATTRIBUTES, attributesValues);
  }

  @Override
  public List<ObjectRole> byBusinessObjectClass(Class klass) {
    return _datastore.byAttribute(ObjectRole.class, "businessObjectClassName", klass.getName());
  }

  @Override
  public List<ObjectRole> byBusinessObject(BusinessObject object, Sort sort, int offset, int limit) {
    Object[] attributesValues = new Object[] { object.getId(), object.getClass().getName() };
    return _datastore.byAttributes(ObjectRole.class, BY_BUSINESS_OBJECT_ATTRIBUTES, attributesValues, Sort.toWire(sort), offset, limit);
  }

  @Override
  public ObjectRole firstByBusinessObjectAndRole(BusinessObject businessObject, String role) {
    String[] attributesNames = new String[] { "businessObjectId", "businessObjectClassName", "role" };
    Object[] attributesValues = new Object[] { businessObject.getId(), businessObject.getClass().getName(), role };
    return _datastore.firstByAttributes(ObjectRole.class, attributesNames, attributesValues);
  }

  @Override
  public List<ObjectRole> byBusinessObjectAndRole(BusinessObject businessObject, String role) {
    String[] attributesNames = new String[] { "businessObjectId", "businessObjectClassName", "role" };
    Object[] attributesValues = new Object[] { businessObject.getId(), businessObject.getClass().getName(), role };
    return _datastore.byAttributes(ObjectRole.class, attributesNames, attributesValues);
  }

  @Override
  public long countByBusinessObject(BusinessObject object) {
    Object[] attributesValues = new Object[] { object.getId(), object.getClass().getName() };
    return _datastore.countByAttributes(ObjectRole.class, BY_BUSINESS_OBJECT_ATTRIBUTES, attributesValues, 0);
  }

  @Override
  public long byBusinessObjectAndRoleCount(BusinessObject object, String role) {
    Object[] attributesValues = new Object[] { object.getId(), object.getClass().getName(), role };
    return _datastore.countByAttributes(ObjectRole.class, BY_BUSINESS_OBJECT_AND_ROLE_ATTRIBUTES, attributesValues, 0);
  }

  @Override
  public ObjectRole firstByPrincipalAndBusinessObject(Principal principal, BusinessObject object) {
    String[] attributesNames = new String[] { "principalName", "principalClassName", "businessObjectId", "businessObjectClassName" };
    Object[] attributesValues = new Object[] { principal.getName(), principal.getClass().getName(), object.getId(), object.getClass().getName() };
    return _datastore.firstByAttributes(ObjectRole.class, attributesNames, attributesValues);
  }

  @Override
  public List<ObjectRole> byPrincipalAndBusinessObject(Principal principal, BusinessObject object) {
    String[] attributesNames = new String[] { "principalName", "principalClassName", "businessObjectId", "businessObjectClassName" };
    Object[] attributesValues = new Object[] { principal.getName(), principal.getClass().getName(), object.getId(), object.getClass().getName() };
    return _datastore.byAttributes(ObjectRole.class, attributesNames, attributesValues);
  }

  @Override
  public ObjectRole get(long id) {
    return _datastore.get(ObjectRole.class, id);
  }

  @Override
  public boolean hasRole(Principal principal, String role, BusinessObject object) {
    Object[] attributesValues = new Object[] { principal.getName(), principal.getClass().getName(), role, object.getId(), object.getClass().getName() };
    return null != _datastore.firstByAttributes(ObjectRole.class, HAS_ROLE_ATTRIBUTES, attributesValues);
  }

  @Override
  public ObjectRole addRole(String role, Principal principal, String principalLabel, BusinessObject object) {
    ObjectRole objectRole = new ObjectRole();
    objectRole.setPrincipalName(principal.getName());
    objectRole.setPrincipalClassName(principal.getClass().getName());
    objectRole.setPrincipalLabel(principalLabel);
    objectRole.setRole(role);
    objectRole.setBusinessObjectId(object.getId());
    objectRole.setBusinessObjectClassName(object.getClass().getName());
    this.insert(objectRole);
    return objectRole;
  }

  @Override
  public void removeRole(String role, Principal principal, BusinessObject object) {
    Object[] attributesValues = new Object[] { principal.getName(), principal.getClass().getName(), role, object.getId(), object.getClass().getName() };
    ObjectRole toDelete = _datastore.firstByAttributes(ObjectRole.class, HAS_ROLE_ATTRIBUTES, attributesValues);
    _datastore.delete(toDelete);
  }

  @Override
  public void insert(ObjectRole objectRole) {
    _datastore.insert(objectRole);
    this.postInsert(objectRole);
  }

  @Override
  public void update(ObjectRole objectRole) {
    _datastore.update(objectRole);
    this.postUpdate(objectRole);
  }

  @Override
  public void delete(ObjectRole objectRole) {
    _datastore.delete(objectRole);
    this.postDelete(objectRole);
  }
}
