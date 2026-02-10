/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2025
 */

package ch.epfl.kis.polywiki.model;

import java.util.*;

/**
 * User authenticated via Microsoft Entra ID (Azure AD) using OpenID Connect.
 * This implementation does not depend on LDAP and builds user information
 * directly from OIDC claims.
 */
public class EntraIdUser extends User
{
  /**
   * List of groups the user is member of (cached from OIDC token).
   */
  private List<Group> _groups;

  /**
   * Constructs a new EntraIdUser with the given Principal name.
   * The name should be the uniqueIdentifier (uniqueid claim from Entra ID).
   *
   * @param name the Principal name (uniqueIdentifier).
   */
  public EntraIdUser(String name)
  {
    super(name);
    _groups = new ArrayList<>();
  }

  /**
   * Sets the list of groups this user is member of.
   *
   * @param groups the list of groups.
   */
  public void setGroups(List<Group> groups)
  {
    _groups = groups != null ? groups : new ArrayList<>();
  }

  @Override
  public List<Group> getGroups()
  {
    return _groups;
  }

  @Override
  public boolean isGuest()
  {
    // Guest handling is deferred to a future implementation.
    // For now, all Entra ID users are considered non-guests.
    return false;
  }
}

