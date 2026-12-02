/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.service;

import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.system.*;
import ch.epfl.kis.polywiki.test.*;
import ch.epfl.kis.polywiki.util.*;
import com.novell.ldap.*;
import org.junit.*;

/**
 * LdapGroupServiceTestCase.
 */
public class LdapGroupServiceTest extends BaseTest
{
  public static LdapGroupService _ldapGroupService;

  @Before
  public void setUp() throws Exception
  {
    super.setUp();

    _ldapGroupService = LdapGroupService.instance();
  }

  @Test
  public void byUniqueIdentifierComplete() throws Exception
  {
    LdapGroup group = (LdapGroup) _ldapGroupService.byUniqueIdentifierFull("U10700");

    System.out.println("group.getName() = " + group.getName());
    System.out.println("group.getLabel() = " + group.getLabel());

    LDAPEntry entry = group.getLdapEntry();

    System.out.println("entry = " + entry);
  }

  @Test
  public void byUniqueIdentifier() throws Exception
  {
    LdapGroup group = (LdapGroup) _ldapGroupService.byUniqueIdentifier(Config.get("test.group.valid.1.uniqueIdentifier"));

    assertEquals(Config.get("test.group.valid.1.dn"), group.getDn());
    assertEquals(Config.get("test.group.valid.1.name"), group.getGroupname());
  }

  @Test
  public void byQueryString() throws Exception
  {
    SimpleTimer timer = new SimpleTimer();

    Group group1 = _ldapGroupService.byUniqueIdentifier(Config.get("test.group.valid.1.uniqueIdentifier"));
    String name1 = Config.get("test.group.valid.1.name");
    String description1 = Config.get("test.group.valid.1.description");

    Group group2 = _ldapGroupService.byUniqueIdentifier(Config.get("test.group.valid.2.uniqueIdentifier"));
    String name2 = Config.get("test.group.valid.2.name");
    String description2 = Config.get("test.group.valid.2.description");

    // try to get the group directly by name
    Group found1 = _ldapGroupService.byQueryString(name1).iterator().next();
    assertEquals(group1, found1);

    // a partial name should also work, we use wildcards
    assertEquals(group1, _ldapGroupService.byQueryString(name1.substring(0, name1.length() - 1)).iterator().next());

    // an inexistant group
    assertTrue(_ldapGroupService.byQueryString(StringUtil.randomString(32)).isEmpty());

    timer.stop();

    System.out.println(timer.elapsedMillis());
  }
}