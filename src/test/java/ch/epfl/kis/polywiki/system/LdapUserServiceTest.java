/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.system;

import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.service.*;
import ch.epfl.kis.polywiki.test.*;
import ch.epfl.kis.polywiki.system.*;
import org.junit.*;

/**
 * LdapUserServiceTestCase.
 */
public class LdapUserServiceTest extends BaseTest
{
  private LdapUserService _ldapUserService;

  @Before
  public void setUp() throws Exception
  {
    super.setUp();

    _ldapUserService = new LdapUserService();
  }

  /**
   * testGet
   *
   * @throws Exception on error.
   */
  @Test
  public void get() throws Exception
  {
    String id = Config.get("test.user.valid.1.id");
    String email = Config.get("test.user.valid.1.email");
    String username = Config.get("test.user.valid.1.username");

    LdapUser byId = (LdapUser) _ldapUserService.get(id);
    checkUser(byId);

    LdapUser byMail = (LdapUser) _ldapUserService.get(email);
    checkUser(byMail);

    LdapUser byUsername = (LdapUser) _ldapUserService.get(username);
    checkUser(byUsername);
  }

  /**
   * Checks the given user.
   *
   * @param user the user to check.
   */
  private void checkUser(LdapUser user)
  {
    assertEquals("Kermit", user.getFirstName());
    assertEquals("La Grenouille", user.getLastName());
    assertEquals(Config.get("test.user.valid.1.id"), user.getName());
    assertEquals("kermit.lagrenouille@epfl.ch", user.getEmail());
    assertEquals("kermit", user.getUsername());
    assertEquals("uid=kermit,ou=users,o=epfl,c=ch", user.getDn());
    assertFalse(user.isGuest());
  }
}