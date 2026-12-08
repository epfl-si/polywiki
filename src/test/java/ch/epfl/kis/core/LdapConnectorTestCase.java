/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.core;

import ch.epfl.kis.core.ldap.*;
import ch.epfl.kis.polywiki.service.*;
import ch.epfl.kis.polywiki.test.*;
import com.unboundid.ldap.sdk.*;
import org.junit.*;

import java.util.*;

/**
 * LdapConnectorTestCase.
 */
public class LdapConnectorTestCase extends BaseTest
{
  @Before
  public void setUp() throws Exception
  {
    super.setUp();
  }

  /**
   * testFind.
   *
   * @throws Exception on error.
   */
  @Test
  public void find() throws Exception
  {
    Collection results = LdapConnectorFactory.getLdapConnector().find("o=EPFL,c=CH", LdapConnector.SCOPE_ONE, "(objectclass=posixGroup)", null);

    for (Iterator iterator = results.iterator(); iterator.hasNext(); )
    {
      SearchResultEntry entry = (SearchResultEntry) iterator.next();
    }

    results = LdapConnectorFactory.getLdapConnector().find("o=EPFL,c=CH", LdapConnector.SCOPE_SUB, "(&(ou=P)(objectClass=posixGroup))", null);

    for (Iterator iterator = results.iterator(); iterator.hasNext(); )
    {
      SearchResultEntry entry = (SearchResultEntry) iterator.next();
      debug("entry = " + entry);
    }
  }
}