/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.service;

import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.system.*;
import com.novell.ldap.*;
import org.slf4j.*;

/**
 * LdapUserService.
 */
public class LdapUserService implements IUserService
{
  /**
   * The LDAP attributes that can be used to distinctively identify a user.
   */
  private static final String[] USER_UNIQUE_ATTRIBUTES = Config.getStringArray("ldap.userUniqueAttribute");

  /**
   * The LDAP attribute used as the Principal name.
   */
  private static final String PRINCIPAL_NAME_ATTRIBUTE = Config.get("ldap.principalNameAttribute");

  /**
   * The organizations used in the LDAP server.
   */
  private static final String[] ORGANIZATIONS = Config.getStringArray("ldap.organizations");

  /**
   * The log.
   */
  private static final Logger _log = LoggerFactory.getLogger(LdapUserService.class);

  @Override
  public User get(String id)
  {
    try
    {
      LDAPEntry entry = null;

      StringBuilder searchFilter = new StringBuilder("(|");

      for (String attribute : USER_UNIQUE_ATTRIBUTES)
      {
        searchFilter.append("(").append(attribute).append("=").append(id).append(")");
      }

      searchFilter.append(")");

      for (String organization : ORGANIZATIONS)
      {
        entry = LdapConnectorFactory.getLdapConnector().findFirstBySearchFilter(LDAPConnection.SCOPE_SUB, searchFilter.toString(), null, organization);

        if (entry != null)
        {
          break;
        }
      }

      if (entry == null)
      {
        return null;
      }

      String uniqueIdentifier = entry.getAttribute(PRINCIPAL_NAME_ATTRIBUTE).getStringValue();

      LdapUser user = new LdapUser(uniqueIdentifier, entry);

      // sets the user attributes
      try
      {
        user.setId(Integer.parseInt(uniqueIdentifier));
      }
      catch (NumberFormatException e)
      {
        // the uniqueIdentifier is not numeric, not a problem
      }

      LDAPAttribute email = entry.getAttribute("mail");

      if (email != null)
      {
        user.setEmail(email.getStringValue());
      }

      LDAPAttribute firstName = entry.getAttribute("givenName");

      if (firstName != null)
      {
        user.setFirstName(firstName.getStringValue());
      }

      LDAPAttribute lastName = entry.getAttribute("sn");

      if (lastName != null)
      {
        user.setLastName(lastName.getStringValue());
      }

      LDAPAttribute uid = entry.getAttribute("uid");

      if (uid != null)
      {
        user.setUsername(uid.getStringValue());
      }

      user.setDn(entry.getDN());

      return user;
    }
    catch (LDAPException e)
    {
      _log.error(e.getMessage(), e);

      throw new RuntimeException(e);
    }
  }

  @Override
  public User authenticate(String username, String password)
  {
    return LdapAuthenticator.authenticate(username, password);
  }

  @Override
  public String getName()
  {
    return "ldap";
  }

  @Override
  public Class<LdapUser> getUserClass()
  {
    return LdapUser.class;
  }
}