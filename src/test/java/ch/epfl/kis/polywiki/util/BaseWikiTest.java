/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.util;

import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.service.*;
import ch.epfl.kis.polywiki.test.*;
import ch.epfl.kis.polywiki.security.*;
import ch.epfl.kis.polywiki.system.*;

/**
 * Base test case for all the polywiki application test cases, providing
 * some common methods.
 */
public abstract class BaseWikiTest extends BaseTest
{
  /**
   * Creates a valid ISecurityContext with the given User.
   */
  protected void setUserContext(User user)
  {
    setSecurityContext(user, user.getId());

    TestSecurityContext context = (TestSecurityContext) SecurityContextService.getISecurityContext();

    context.setPrincipal(user);
  }

  /**
   * Creates a valid ISecurityContext with a random user.
   *
   * @return a the user contained importer the ISecurityContext.
   */
  protected User setValidUserContext()
  {
    int userId = _random.nextInt(10000000);

    User user = new TestUser(String.valueOf(userId));
    setSecurityContext("", userId, "", "");
    TestSecurityContext context = (TestSecurityContext) SecurityContextService.getISecurityContext();
    context.setPrincipal(user);

    return user;
  }

  /**
   * Returns an existing User.
   * 
   * Note: This method tries to get a user from any registered IUserService.
   * For EntraID-specific tests, create EntraIdUser instances directly.
   * For EduID-specific tests, create EduIdUser instances directly.
   *
   * @return an existing User.
   */
  protected User getUser() throws Exception
  {
    // Use the generic get() method that tries all registered IUserServices
    // This allows tests to work regardless of the authentication backend (LDAP, EntraID, etc.)
    return Factory.get(UserService.class).get(Config.get("test.user.valid.1.id"));
  }
}