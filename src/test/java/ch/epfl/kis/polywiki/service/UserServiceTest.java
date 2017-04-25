/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.service;

import ch.epfl.kis.polywiki.model.*;
import com.appilis.core.test.*;
import com.appilis.core.system.*;
import org.junit.*;

import java.util.*;

/**
 * UserServiceTestCase.
 */
public class UserServiceTest extends BaseTest
{
  @Before
  public void setUp() throws Exception
  {
    super.setUp();
  }

  /**
   * testGet
   *
   * @throws Exception on error.
   */
  @Test
  public void get() throws Exception
  {
    User user = Factory.get(UserService.class).get(Config.get("test.user.valid.1.id"), LdapUser.class);

    Collection<Group> groups = user.getGroups();

    for (Group group : groups)
    {
      LdapGroup ldapGroup = (LdapGroup) group;

      System.out.println(ldapGroup.getDn());
    }
  }
}