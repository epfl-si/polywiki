/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.service;

import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.test.*;
import ch.epfl.kis.polywiki.system.*;
import org.junit.*;

import java.util.*;

/**
 * UserServiceTestCase.
 * 
 * Note: Tests now use EntraIdUser and EntraIdGroup from OIDC claims.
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
   * Note: This test requires EntraID authentication context.
   * In a real test environment, user would be authenticated via OIDC.
   *
   * @throws Exception on error.
   */
  @Test
  @Ignore("Test requires EntraID authentication context with OIDC")
  public void get() throws Exception
  {
    User user = Factory.get(UserService.class).get(Config.get("test.user.valid.1.id"), EntraIdUser.class);

    Collection<Group> groups = user.getGroups();

    for (Group group : groups)
    {
      EntraIdGroup entraIdGroup = (EntraIdGroup) group;

      System.out.println(entraIdGroup.getGroupId());
    }
  }
}