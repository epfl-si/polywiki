/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.service;

import ch.epfl.kis.core.ldap.*;
import ch.epfl.kis.polywiki.system.*;

/**
 * Factory for LdapConnector.
 */
public class LdapConnectorFactory
{
  private static final LdapConnector _ldapConnector = new LdapConnector(Constants.LDAP_HOST, Constants.LDAP_PORT, Constants.LDAP_VERSION, Constants.LDAP_USERNAME, Constants.LDAP_PASSWORD, Constants.LDAP_ORGANIZATIONS);

  /**
   * Private constructor.
   */
  private LdapConnectorFactory()
  {
  }

  /**
   * Returns the LdapConnector used by the application (singleton).
   *
   * @return the LdapConnector used by the application (singleton).
   */
  public static LdapConnector getLdapConnector()
  {
    return _ldapConnector;
  }
}