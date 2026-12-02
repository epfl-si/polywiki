/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.model;

import ch.epfl.kis.polywiki.service.*;
import ch.epfl.kis.polywiki.util.*;
import ch.epfl.kis.polywiki.system.*;
import ch.epfl.kis.polywiki.util.*;
import org.junit.*;

import java.util.*;

/**
 * LdapUserTestCase.
 */
public class LdapUserTest extends BaseWikiTest
{
  @Before
  public void setUp() throws Exception
  {
    super.setUp();
  }

  /**
   * testGetGroupsSingle
   *
   * @throws Exception on error.
   */
  @Test
  public void getGroupsSingle() throws Exception
  {
    SimpleTimer timer = new SimpleTimer();

    LdapUser user = (LdapUser) Factory.get(UserService.class).get(Config.get("test.user.valid.1.id"), LdapUser.class);

    Collection<Group> groups = user.getGroups();

    for (Group group : groups)
    {
      System.out.println(group.getName());
    }

    timer.stop();

    System.out.println("------------------------------------------------");

    System.out.println(timer.elapsedMillis());
  }
}