/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2025
 */

package ch.epfl.kis.polywiki.model;

import java.security.*;
import java.util.*;

/**
 * Group from edu-ID (Switch).
 * Groups are identified by their identifier from edu-ID.
 */
public class EduIdGroup extends Group
{
  /**
   * The edu-ID group identifier.
   */
  private String _groupId;

  /**
   * Constructs a new EduIdGroup with the given group ID.
   *
   * @param groupId the edu-ID group identifier.
   */
  public EduIdGroup(String groupId)
  {
    super(groupId);
    _groupId = groupId;
    setGroupname(groupId);
  }

  /**
   * Returns the edu-ID group identifier.
   *
   * @return the edu-ID group identifier.
   */
  public String getGroupId()
  {
    return _groupId;
  }

  @Override
  public boolean addMember(Principal user)
  {
    throw new UnsupportedOperationException("EduIdGroup is read-only");
  }

  @Override
  public boolean removeMember(Principal user)
  {
    throw new UnsupportedOperationException("EduIdGroup is read-only");
  }

  @Override
  public boolean isMember(Principal member)
  {
    throw new UnsupportedOperationException("EduIdGroup is read-only");
  }

  @Override
  public Enumeration<? extends Principal> members()
  {
    throw new UnsupportedOperationException("EduIdGroup is read-only");
  }

  @Override
  public boolean isGuest()
  {
    // All edu-ID groups are considered guest groups
    return true;
  }

  @Override
  public List<Group> getGroups()
  {
    return new ArrayList<>();
  }
}

