/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.role;

import java.security.Principal;
import java.util.List;

import ch.epfl.kis.polywiki.datastore.Sort;
import ch.epfl.kis.polywiki.model.BusinessObject;

/**
 * The object-level ACL service API. Phase 2 of the Appilis ejection: faithful
 * port of com.appilis.core.role.IObjectRoleService, retyped onto the polywiki
 * model base (the jar interface had no consumers left outside the role layer).
 */
public interface IObjectRoleService {

  boolean isDeletePossible(BusinessObject businessObject, long[] ids);

  boolean isUpdatePossible(ObjectRole objectRole, String newRole, BusinessObject businessObject);

  List<ObjectRole> byPrincipal(Principal principal);

  List<ObjectRole> byPrincipal(Principal principal, Class businessObjectClass);

  List<ObjectRole> byBusinessObject(BusinessObject object);

  List<ObjectRole> byBusinessObjectClass(Class klass);

  ObjectRole firstByBusinessObjectAndRole(BusinessObject businessObject, String role);

  List<ObjectRole> byBusinessObjectAndRole(BusinessObject businessObject, String role);

  long byBusinessObjectAndRoleCount(BusinessObject object, String role);

  List<ObjectRole> all();

  List<ObjectRole> byBusinessObject(BusinessObject object, Sort sort, int offset, int limit);

  long countByBusinessObject(BusinessObject object);

  ObjectRole firstByPrincipalAndBusinessObject(Principal principal, BusinessObject object);

  List<ObjectRole> byPrincipalAndBusinessObject(Principal principal, BusinessObject object);

  ObjectRole get(long id);

  boolean hasRole(Principal principal, String role, BusinessObject object);

  ObjectRole addRole(String role, Principal principal, String principalLabel, BusinessObject object);

  void removeRole(String role, Principal principal, BusinessObject object);

  void insert(ObjectRole objectRole);

  void update(ObjectRole objectRole);

  void delete(ObjectRole objectRole);
}
