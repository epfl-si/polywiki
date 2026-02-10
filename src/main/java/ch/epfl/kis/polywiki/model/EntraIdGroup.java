/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2025
 */

package ch.epfl.kis.polywiki.model;

import java.security.*;
import java.util.*;

/**
 * Group from Microsoft Entra ID (Azure AD).
 * Groups are identified by their UUID from Entra ID.
 */
public class EntraIdGroup extends Group
{
  /**
   * The Entra ID group UUID.
   */
  private String _groupId;

  /**
   * Constructs a new EntraIdGroup with the given group ID (UUID).
   *
   * @param groupId the Entra ID group UUID.
   */
  public EntraIdGroup(String groupId)
  {
    super(groupId);
    _groupId = groupId;
    setGroupname(groupId);
  }

  /**
   * Returns the Entra ID group UUID.
   *
   * @return the Entra ID group UUID.
   */
  public String getGroupId()
  {
    return _groupId;
  }

  @Override
  public boolean addMember(Principal user)
  {
    throw new UnsupportedOperationException("EntraIdGroup is read-only");
  }

  @Override
  public boolean removeMember(Principal user)
  {
    throw new UnsupportedOperationException("EntraIdGroup is read-only");
  }

  @Override
  public boolean isMember(Principal member)
  {
    throw new UnsupportedOperationException("EntraIdGroup is read-only");
  }

  @Override
  public Enumeration<? extends Principal> members()
  {
    throw new UnsupportedOperationException("EntraIdGroup is read-only");
  }

  @Override
  public boolean isGuest()
  {
    return false;
  }

  @Override
  public List<Group> getGroups()
  {
    return new ArrayList<>();
  }
}

