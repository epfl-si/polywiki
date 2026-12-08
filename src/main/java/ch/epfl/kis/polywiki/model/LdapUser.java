/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.model;

import ch.epfl.kis.polywiki.service.*;
import com.unboundid.ldap.sdk.*;

import java.util.*;

/**
 * LdapUser.
 */
public class LdapUser extends User
{
  private static final LdapGroupService _ldapGroupService = LdapGroupService.instance();

  private String _dn;
  private SearchResultEntry _entry;

  /**
   * Local infinite, forever cache of User's Groups
   */
  private List<Group> _cacheGroups;

  /**
   * Constructs a new LdapUser with the given Principal name, which must be the uniqueIdentifier.
   *
   * @param name the name, which must be the uniqueIdentifier.
   * @param entry the LDAP entry.
   */
  public LdapUser(String name, SearchResultEntry entry)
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

      String[] memberOf = _entry.getAttributeValues("memberOf");

      Map<String, Group> results = new TreeMap<>();

      if (memberOf.length > 0)
      {
        for (String name : memberOf)
        {
          Group group = _ldapGroupService.byUniqueIdentifier(name);

          if (group != null)
          {
            results.put(group.getGroupname().toLowerCase(), group);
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