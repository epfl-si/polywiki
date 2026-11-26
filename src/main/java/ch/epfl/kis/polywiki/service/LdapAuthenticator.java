/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.service;

import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.system.Factory;
import com.novell.ldap.*;
import org.slf4j.*;

/**
 * Authenticator using LDAP.
 */
public class LdapAuthenticator
{
  /**
   * The log.
   */
  private static final Logger _log = LoggerFactory.getLogger(LdapAuthenticator.class);

  /**
   * Tries to authenticate a Principal using the given username and password.
   *
   * @param username the username.
   * @param password the password.
   * @return the authenticated Principal, or null if the authentification failed.
   */
  public static User authenticate(String username, String password)
  {
    try
    {
      // first we search a user with the given username
      LdapUser user = (LdapUser) Factory.get(UserService.class).get(username, LdapUser.class);

      if (user == null)
      {
        return null;
      }

      // ok the user exists, now we check the password
      try
      {
        // this check is important, because otherwise an anonymous connection
        // is always ok!!
        if (password == null || password.trim().equals(""))
        {
          return null;
        }

        // password check
        LdapConnectorFactory.getLdapConnector().checkPassword(user.getDn(), password);

        return user;
      }
      // Wrong creditentials
      catch (LDAPException e)
      {
        return null;
      }
    }
    catch (Exception e)
    {
      // There is nothing we can do, the thread should stop
      _log.error(e.getMessage(), e);

      throw new RuntimeException(e);
    }
  }
}