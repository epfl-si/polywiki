/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.core.ldap;

import com.unboundid.ldap.sdk.*;

import java.util.*;

/**
 * LdapConnector.
 */
public class LdapConnector
{
  public static final int SCOPE_BASE = SearchScope.BASE_INT_VALUE;
  public static final int SCOPE_ONE = SearchScope.ONE_INT_VALUE;
  public static final int SCOPE_SUB = SearchScope.SUB_INT_VALUE;

  private static int _ldapPort = 389;
  // kept for caller compatibility: the SDK speaks LDAPv3 only
  private static int _ldapVersion = 3;
  private static String _ldapHost;
  private static String _username;
  private static String _password;
  private static String[] _organizations;

  /**
   * Constructs a new LdapConnector.
   *
   * @param host the ldap server host.
   * @param username the ldap server username.
   * @param password the ldap server password.
   * @param organizations the organizations used importer the ldap server, e.g.
   * "o=epfl,c=ch".
   */
  public LdapConnector(String host, String username, String password, String[] organizations)
  {
    _ldapHost = host;
    _username = username;
    _password = password;
    _organizations = organizations;
  }

  /**
   * Constructs a new LdapConnector.
   *
   * @param host the ldap server host.
   * @param port the ldap server port.
   * @param version the ldap server version.
   * @param username the ldap server username.
   * @param password the ldap server password.
   * @param organizations the organizations used importer the ldap server, e.g.
   * "o=epfl,c=ch".
   */
  public LdapConnector(String host, int port, int version, String username, String password, String[] organizations)
  {
    _ldapPort = port;
    _ldapVersion = version;
    _ldapHost = host;
    _username = username;
    _password = password;
    _organizations = organizations;
  }

  /**
   * Returns a connection to the LDAP server.
   *
   * @return a connection to the LDAP server.
   * @throws LDAPException on ldap error.
   */
  private static LDAPConnection getConnection() throws LDAPException
  {
    LDAPConnection connection = new LDAPConnection();

    try
    {
      connection.connect(_ldapHost, _ldapPort);

      // empty credentials mean anonymous access
      if (_username != null && !_username.isEmpty())
      {
        connection.bind(_username, _password);
      }

      return connection;
    }
    catch (LDAPException e)
    {
      connection.close();

      throw e;
    }
  }

  /**
   * Find an LDAP entry given the search filter (e.g. "(uid=foo)").
   *
   * @param scope the scope of the search, use LdapConnector.SCOPE_*.
   * @param searchFilter the search filter (e.g. "(uid=foo)").
   * @param attributes the attributes to retrieve, null to retrieve them all.
   * @return the LDAP entry corresponding to the search filter.
   * @throws LDAPException on ldap error.
   */
  public SearchResultEntry findFirstBySearchFilter(int scope, String searchFilter, String[] attributes) throws LDAPException
  {
    LDAPConnection connection = null;

    try
    {
      connection = getConnection();

      // we search in various ldap trees, the most probale first
      for (String organization : _organizations)
      {
        List<SearchResultEntry> results =
            connection.search(organization,
                SearchScope.valueOf(scope),
                searchFilter,
                attributes).getSearchEntries();

        if (!results.isEmpty())
        {
          return results.get(0);
        }
      }
    }
    finally
    {
      // disconnect with the server
      if (connection != null)
      {
        connection.close();
      }
    }

    return null;
  }

  /**
   * Returns the LDAP entry having the given dn.
   *
   * @param dn the LDAP entry dn.
   * @param attributes the attributes to retrieve, null to retrieve them all.
   * @return the LDAP entry having the given dn.
   * @throws LDAPException on ldap error.
   */
  public SearchResultEntry findByDn(String dn, String[] attributes) throws LDAPException
  {
    LDAPConnection connection = null;

    try
    {
      connection = getConnection();

      return connection.getEntry(dn, attributes);
    }
    finally
    {
      // disconnect with the server
      if (connection != null)
      {
        connection.close();
      }
    }
  }

  /**
   * Finds the ldap entries using the given parameters.
   *
   * @param searchBase the search base, e.g. "o=epfl,c=ch".
   * @param scope the scope of the search, use LdapConnector.SCOPE_*.
   * @param searchFilter the search filter (e.g. "(uid=foo)").
   * @param attributes the attributes to retrieve, null to retrieve them all.
   * @return the ldap entries using the given parameters.
   * @throws LDAPException on ldap error.
   */
  public Collection<SearchResultEntry> find(String searchBase, int scope, String searchFilter, String[] attributes) throws LDAPException
  {
    LDAPConnection connection = null;

    try
    {
      connection = getConnection();

      return connection.search(searchBase,
          SearchScope.valueOf(scope),
          searchFilter,
          attributes).getSearchEntries();
    }
    finally
    {
      // disconnect with the server
      if (connection != null)
      {
        connection.close();
      }
    }
  }

  /**
   * Find an LDAP entry given scope and the search filter (e.g. "(uid=foo)").
   *
   * @param scope the scope of the search, use LdapConnector.SCOPE_*.
   * @param searchFilter the search filter (e.g. "(uid=foo)").
   * @param attributes the attributes to retrieve, null to retrieve them all.
   * @param searchBase the search base, e.g. "o=epfl,c=ch".
   * @return the LDAP entry corresponding to the search filter.
   * @throws LDAPException on ldap error.
   */
  public SearchResultEntry findFirstBySearchFilter(int scope, String searchFilter, String[] attributes, String searchBase) throws LDAPException
  {
    LDAPConnection connection = null;

    try
    {
      connection = getConnection();

      List<SearchResultEntry> results =
          connection.search(searchBase,
              SearchScope.valueOf(scope),
              searchFilter,
              attributes).getSearchEntries();

      if (!results.isEmpty())
      {
        return results.get(0);
      }

      return null;
    }
    finally
    {
      // disconnect with the server
      if (connection != null)
      {
        connection.close();
      }
    }
  }

  /**
   * Find an LDAP entry given scope and the search filter (e.g. "(uid=foo)").
   *
   * @param scope the scope of the search, use LdapConnector.SCOPE_*.
   * @param searchFilter the search filter (e.g. "(uid=foo)").
   * @param attributes the attributes to retrieve, null to retrieve them all.
   * @param searchBase the search base, e.g. "o=epfl,c=ch".
   * @return the ldap entries matching the given parameters.
   * @throws LDAPException on ldap error.
   */
  public Collection<SearchResultEntry> bySearchFilter(int scope, String searchFilter, String[] attributes, String searchBase) throws LDAPException
  {
    LDAPConnection connection = null;

    try
    {
      connection = getConnection();

      return connection.search(searchBase,
          SearchScope.valueOf(scope),
          searchFilter,
          attributes).getSearchEntries();
    }
    finally
    {
      // disconnect with the server
      if (connection != null)
      {
        connection.close();
      }
    }
  }

  /**
   * Find an LDAP entry given scope and the search filter (e.g. "(uid=foo)").
   *
   * @param scope the scope of the search, use LdapConnector.SCOPE_*.
   * @param searchFilter the search filter (e.g. "(uid=foo)").
   * @param attributes the attributes to retrieve, null to retrieve them all.
   * @return the ldap entries matching the given parameters across all
   * organizations.
   * @throws LDAPException on ldap error.
   */
  public Collection<SearchResultEntry> findBySearchFilter(int scope, String searchFilter, String[] attributes) throws LDAPException
  {
    LDAPConnection connection = null;

    try
    {
      connection = getConnection();

      Collection<SearchResultEntry> results = new ArrayList<SearchResultEntry>();

      // We search importer various ldap trees, the most probale first
      for (String organization : _organizations)
      {
        results.addAll(connection.search(organization,
            SearchScope.valueOf(scope),
            searchFilter,
            attributes).getSearchEntries());
      }

      return results;
    }
    finally
    {
      // disconnect with the server
      if (connection != null)
      {
        connection.close();
      }
    }
  }
}
