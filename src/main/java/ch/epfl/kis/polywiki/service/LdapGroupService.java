/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.service;

import ch.epfl.kis.core.ldap.*;
import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.util.*;
import com.novell.ldap.*;
import org.slf4j.*;

import java.util.*;

/**
 * LdapGroupService.
 */
public class LdapGroupService implements IUserService
{
  /**
   * The log.
   */
  private static final Logger _log = LoggerFactory.getLogger(LdapUserService.class);

  private static final LdapConnector _connector = LdapConnectorFactory.getLdapConnector();

  private static final LdapGroupService _instance = new LdapGroupService();

  /**
   * Local infinite, forever cache of Groups by uniqueIdentifier
   */
  private Map<String, Group> _cacheGroup = new HashMap<String, Group>();

  /**
   * Returns the instance of the LdapGroupService (singleton).
   *
   * @return the instance of the LdapGroupService (singleton).
   */
  public static LdapGroupService instance()
  {
    return _instance;
  }

  /**
   * Returns the group having the given uniqueIdentifier, and returns the group with all the LDAP attributes
   * set, for performance reasons use this only for test cases.
   *
   * @param uniqueIdentifier the group uniqueIdentifier.
   * @return the group having the given uniqueIdentifier.
   */
  public Group byUniqueIdentifierFull(String uniqueIdentifier)
  {
    try
    {
      Group group = _cacheGroup.get(uniqueIdentifier);

      if (group != null)
      {
        return group;
      }

      LDAPEntry entry = _connector.findFirstBySearchFilter(LDAPConnection.SCOPE_SUB, "(uniqueIdentifier=" + uniqueIdentifier + ")", null, "ou=groups,o=epfl,c=ch");

      if (entry == null)
      {
        return null;
      }

      group = entryToGroup(entry);

      _cacheGroup.put(uniqueIdentifier, group);

      return group;
    }
    catch (LDAPException e)
    {
      _log.error(e.getMessage(), e);

      throw new RuntimeException(e);
    }
  }

  /**
   * Returns the Group having the given uniqueIdentifier.
   *
   * @param uniqueIdentifier the Group uniqueIdentifier.
   * @return the Group having the given uniqueIdentifier.
   */
  public Group byUniqueIdentifier(String uniqueIdentifier)
  {
    try
    {
      Group group = _cacheGroup.get(uniqueIdentifier);

      if (group != null)
      {
        return group;
      }

      LDAPEntry entry = _connector.findFirstBySearchFilter(LDAPConnection.SCOPE_SUB, "(uniqueIdentifier=" + uniqueIdentifier + ")", LdapGroup.ATTRIBUTES, "ou=groups,o=epfl,c=ch");

      if (entry == null)
      {
        return null;
      }

      group = entryToGroup(entry);

      _cacheGroup.put(uniqueIdentifier, group);

      return group;
    }
    catch (LDAPException e)
    {
      _log.error(e.getMessage(), e);

      throw new RuntimeException(e);
    }
  }

  @Override
  public User get(String id)
  {
    return byUniqueIdentifier(id);
  }

  @Override
  public User authenticate(String username, String password)
  {
    throw new UnsupportedOperationException("not yet implemented");
  }

  @Override
  public String getName()
  {
    return "ldapGroup";
  }

  @Override
  public Class<LdapGroup> getUserClass()
  {
    return LdapGroup.class;
  }

  /**
   * Transforms an ldap entry to a Group.
   *
   * @param entry the entry to transform.
   * @return SubscriptionService Group from the given entry.
   */
  private Group entryToGroup(LDAPEntry entry)
  {
    if (entry == null)
    {
      return null;
    }

    // The group id
    String id;

    LDAPAttribute uniqueIdentifierAttribute = entry.getAttribute("uniqueIdentifier");

    if (uniqueIdentifierAttribute != null)
    {
      id = uniqueIdentifierAttribute.getStringValue();
    }
    else
    {
      id = entry.getDN();
    }

    LdapGroup group = new LdapGroup(id);

    group.setLdapEntry(entry);

    LDAPAttribute nameAttribute = entry.getAttribute("cn");

    if (nameAttribute != null)
    {
      group.setGroupname(nameAttribute.getStringValue());
    }

    LDAPAttribute descriptionAttribute = entry.getAttribute("description");

    if (descriptionAttribute != null)
    {
      group.setLabel(descriptionAttribute.getStringValue());
    }
    else
    {
      group.setLabel(group.getGroupname());
    }

    group.setDn(entry.getDN());

    return group;
  }

  /**
   * Returns the groups having the given query string in their common name or description.
   *
   * @param queryString the query String.
   * @return the groups having the given query string in their common name or description.
   */
  public Collection<Group> byQueryString(String queryString)
  {
    try
    {
      queryString = queryString.trim();

      if (Check.isEmpty(queryString) || queryString.length() < 2)
      {
        return Collections.EMPTY_LIST;
      }

      Collection<LDAPEntry> entries = _connector.bySearchFilter(LDAPConnection.SCOPE_SUB, "(|(cn=" + queryString + "*)(description=*" + queryString + "*))", LdapGroup.ATTRIBUTES, "ou=groups,o=epfl,c=ch");

      Map<String, Group> results = new TreeMap<String, Group>();

      for (LDAPEntry entry : entries)
      {
        Group group = entryToGroup(entry);

        if (group == null || group.getGroupname() == null)
        {
          continue;
        }

        results.put(group.getGroupname().toLowerCase(), group);
      }

      return results.values();
    }
    catch (LDAPException e)
    {
      _log.error(e.getMessage(), e);

      throw new RuntimeException(e);
    }
  }
}