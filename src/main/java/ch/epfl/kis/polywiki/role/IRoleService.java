/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.role;

import java.util.List;

/**
 * The global role service API. Phase 5 of the Appilis ejection: faithful
 * port of com.appilis.core.role.IRoleService (implemented by
 * {@link ch.epfl.kis.polywiki.role.impl.datastore.DatastoreRoleService},
 * resolved by Factory.roleService()).
 */
public interface IRoleService {

  boolean isUserInRole(long userId, String roleName);

  boolean isUserInRoles(long userId, String[] roles);

  List<RoleEntry> byUserId(long userId);

  void insert(RoleEntry roleEntry);

  void delete(RoleEntry roleEntry);
}
