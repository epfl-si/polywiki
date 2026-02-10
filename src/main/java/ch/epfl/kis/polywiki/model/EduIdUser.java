/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2025
 */

package ch.epfl.kis.polywiki.model;

import java.util.*;

/**
 * User authenticated via edu-ID (Switch) using OpenID Connect.
 * This implementation represents guest users and builds user information
 * directly from OIDC claims.
 */
public class EduIdUser extends User
{
  /**
   * List of groups the user is member of (cached from OIDC token).
   */
  private List<Group> _groups;

  /**
   * Constructs a new EduIdUser with the given Principal name.
   * The name should be the uniqueIdentifier (sub claim from edu-ID).
   *
   * @param name the Principal name (uniqueIdentifier).
   */
  public EduIdUser(String name)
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
    // All edu-ID users are considered guests
    return true;
  }
}

