/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2025
 * 
 * Replacement interface for java.security.acl.Group which was removed in Java 17.
 */

package ch.epfl.kis.polywiki.model;

import java.security.Principal;
import java.util.Enumeration;

/**
 * Interface replacement for java.security.acl.Group.
 * This interface provides the same contract as the removed java.security.acl.Group.
 */
public interface GroupInterface extends Principal
{
  /**
   * Adds the specified member to the group.
   *
   * @param user the principal to add to this group.
   * @return true if the member was successfully added, false if the principal was already a member.
   */
  boolean addMember(Principal user);

  /**
   * Removes the specified member from the group.
   *
   * @param user the principal to remove from this group.
   * @return true if the principal was removed, or false if the principal was not a member.
   */
  boolean removeMember(Principal user);

  /**
   * Returns true if the passed principal is a member of the group.
   *
   * @param member the principal whose membership is to be checked.
   * @return true if the principal is a member of this group, false otherwise.
   */
  boolean isMember(Principal member);

  /**
   * Returns an enumeration of the members in the group.
   *
   * @return an enumeration of the group members.
   */
  Enumeration<? extends Principal> members();
}

