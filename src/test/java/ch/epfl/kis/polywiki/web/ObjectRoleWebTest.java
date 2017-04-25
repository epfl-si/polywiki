/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.web;

import org.junit.*;
import org.openqa.selenium.*;

/**
 * ObjectRoleTest
 */
public class ObjectRoleWebTest extends BaseWebTest
{
  private static final String USER_ID = "164486";
  private static final String USER_USERNAME = "mellier";
  private static final String USER_LABEL = "Mellier Pierre";
  private static final String GROUP = "U10000";
  private static final String GROUP_LABEL = "Ecole polytechnique fédérale de Lausanne";

  @Test
  public void searchGroup()
  {
    objectRolePage();

    click("Add a group");

    set("q", "EPFL");

    click("objectRoleSearchGroup");

    assertTextPresent("results :");
  }

  @Test
  public void selectGroup()
  {
    objectRolePage();

    // pre-check
    assertTextAbsent(GROUP_LABEL);

    click("Add a group");

    click("objectRoleAddGroup" + GROUP);

    click("objectRoleFormSubmitButton");

    assertTextPresent(GROUP_LABEL);

    assertTextPresent("objectRole.insert.success");

    deleteRoleOf(GROUP);
  }

  @Test
  public void deleteUser()
  {
    objectRolePage();

    // pre-check
    assertTextAbsent(USER_LABEL);

    // insert
    insertUser(USER_USERNAME);
    assertTextPresent(USER_LABEL);

    // delete
    deleteRoleOf(USER_ID);
    assertTextPresent("objectRole.delete.singular.success");
    assertTextAbsent(USER_LABEL);
  }

  @Test
  public void deleteGroup()
  {
    objectRolePage();

    // pre-check
    assertTextAbsent(GROUP_LABEL);

    // insert
    insertGroup(GROUP);
    assertTextPresent(GROUP_LABEL);

    // delete
    deleteRoleOf(GROUP);
    assertTextAbsent(GROUP_LABEL);
    assertTextPresent("objectRole.delete.singular.success");
  }

  @Test
  public void deleteError()
  {
    objectRolePage();

    // nothing selected
    click("objectRoleDeleteSubmitButton");

    // everything selected - invalid because there should by one
    // administrator left
    click("selectAllCheckbox");

    click("objectRoleDeleteSubmitButton");

    assertTextPresent("objectRole.error.principalName.notEnoughAdministrators");
  }

  @Test
  public void insertUser()
  {
    objectRolePage();

    // pre-check
    assertTextAbsent(USER_LABEL);

    insertUser(USER_USERNAME);

    assertTextPresent(USER_LABEL);
    assertTextPresent("objectRole.insert.success");

    // delete
    deleteRoleOf(USER_ID);
  }

  @Test
  public void insertUserError()
  {
    objectRolePage();

    String existing = "kermit";

    // empty
    insertUser("");
    assertTextPresent("error.common.mandatory");

    // existing
    set("objectRoleFormPrincipalName", existing);
    click("objectRoleFormSubmitButton");

    assertTextPresent("objectRole.error.principalName.existant");
  }

  @Test
  public void insertGroup()
  {
    objectRolePage();

    // pre-check
    assertTextAbsent(GROUP_LABEL);

    insertGroup(GROUP);

    assertTextPresent(GROUP_LABEL);
    assertTextPresent("objectRole.insert.success");

    // cleanup
    deleteRoleOf(GROUP);
  }

  @Test
  public void list()
  {
    wikiManage();

    // we test the link directly
    click("Manage permissions (users and groups)");

    assertTextPresent("Manage permissions");
  }

  @Test
  public void update()
  {
    objectRolePage();

    insertUser(USER_USERNAME);

    // update
    click("updateRoleOf" + USER_ID);

    click("roleadministrator");

    click("objectRoleFormSubmitButton");

    assertTextPresent("objectRole.update.success");

    String role = _d.findElement(By.id("updateRoleOf" + USER_ID)).getText();

    assertEquals("Administrator", role);

    // delete
    deleteRoleOf(USER_ID);
  }

  /**
   * Adds the given user.
   *
   * @param user the user.
   */
  private void insertUser(String user)
  {
    click("Add a user");

    set("objectRoleFormPrincipalName", user);

    click("objectRoleFormSubmitButton");
  }

  /**
   * Adds the given user.
   *
   * @param group the user.
   */
  private void insertGroup(String group)
  {
    click("Add a group");

    assertTextPresent("You belong to");

    click("objectRoleAddGroup" + group);

    click("objectRoleFormSubmitButton");

    assertTextPresent("objectRole.insert.success");
  }

  /**
   * Deletes the role of the given user or group.
   *
   * @param id the user or group id.
   */
  private void deleteRoleOf(String id)
  {
    click("deleteRoleOf" + id);

    click("objectRoleDeleteSubmitButton");

    assertTextPresent("objectRole.delete.singular.success");
  }
}