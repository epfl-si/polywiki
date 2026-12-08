/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.model;

import com.unboundid.ldap.sdk.*;

import java.security.*;
import java.util.*;

/**
 * LdapGroup.
 */
public class LdapGroup extends Group
{
  /**
   * The group attributes that are loaded from LDAP.
   */
  public static final String[] ATTRIBUTES = {"cn", "dn", "uniqueIdentifier", "description"};

  private String _dn;

  private SearchResultEntry _ldapEntry;

  /**
   * Constructs a new LdapGroup with the given Principal name.
   *
   * @param name the Principal name.
   */
  public LdapGroup(String name)
  {
    super(name);
  }

  public String getDn()
  {
    return _dn;
  }

  public void setDn(String dn)
  {
    _dn = dn;
  }

  @Override
  public boolean addMember(Principal user)
  {
    throw new UnsupportedOperationException("This implementation is read only");
  }

  @Override
  public boolean removeMember(Principal user)
  {
    throw new UnsupportedOperationException("This implementation is read only");
  }

  @Override
  public boolean isMember(Principal member)
  {
    throw new UnsupportedOperationException("This implementation is read only");
  }

  @Override
  public Enumeration<? extends Principal> members()
  {
    throw new UnsupportedOperationException("This implementation is read only");
  }

  public boolean isGuest()
  {
    throw new UnsupportedOperationException("This implementation is read only");
  }

  public List<Group> getGroups()
  {
    return null;
  }

  public SearchResultEntry getLdapEntry()
  {
    return _ldapEntry;
  }

  public void setLdapEntry(SearchResultEntry ldapEntry)
  {
    _ldapEntry = ldapEntry;
  }
}