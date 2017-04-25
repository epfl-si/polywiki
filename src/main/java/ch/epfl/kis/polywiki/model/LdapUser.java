/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.model;

import ch.epfl.kis.polywiki.service.*;
import com.novell.ldap.*;

import java.util.*;

/**
 * LdapUser.
 */
public class LdapUser extends User
{
  private static final LdapGroupService _ldapGroupService = LdapGroupService.instance();

  private String _dn;
  private LDAPEntry _entry;

  /**
   * Local infinite, forever cache of User's Groups
   */
  private List<Group> _cacheGroups;

  /**
   * Constructs a new LdapUser with the given Principal name, which must be the uniqueIdentifier.
   *
   * @param name the name, which must be the uniqueIdentifier.
   * @param entry the LDAPEntry.
   */
  public LdapUser(String name, LDAPEntry entry)
  {
    super(name);

    _entry = entry;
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
  public List<Group> getGroups()
  {
    // we check the cache first
    if (_cacheGroups != null)
    {
      return _cacheGroups;
    }

    try
    {
      if (_entry == null)
      {
        return null;
      }

      LDAPAttribute memberOf = _entry.getAttribute("memberOf");

      Map<String, Group> results = new TreeMap<>();

      if (memberOf != null)
      {
        String[] names = memberOf.getStringValueArray();

        if (names != null)
        {
          for (String name : names)
          {
            Group group = _ldapGroupService.byUniqueIdentifier(name);

            if (group != null)
            {
              results.put(group.getGroupname().toLowerCase(), group);
            }
          }
        }
      }

      _cacheGroups = new ArrayList<>(results.values());

      return _cacheGroups;
    }
    catch (Exception e)
    {
      throw new RuntimeException(e);
    }
  }

  @Override
  public boolean isGuest()
  {
    return _dn.contains("ou=guests,o=epfl,c=ch");
  }
}