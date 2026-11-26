/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.form;

import ch.epfl.kis.polywiki.model.Group;
import ch.epfl.kis.polywiki.service.SecurityService;
import com.appilis.core.form.*;
import com.appilis.core.form.field.*;
import ch.epfl.kis.polywiki.system.mvc.controller.*;
import ch.epfl.kis.polywiki.role.ObjectRole;

import jakarta.servlet.jsp.*;

/**
 * ObjectRoleForm
 */
public class ObjectRoleForm extends Form
{
  public ObjectRoleForm(PageContext context, int mode)
  {
    super(context, mode);

    // objectId
    hidden("objectId");

    // principalName
    if (isInsertMode())
    {
      Group group = (Group) context.findAttribute("group");

      // user
      if (group == null)
      {
        text("principalName", "user.ldap.principalName.label", true, 20, 128);
      }
      // group is loaded by the controller
      else
      {
        hidden("principalName")
            .setValue(group.getName());

        hidden("isGroup")
            .setValue("true");

        label(null, null)
            .setValue("<strong>" + group.getLabel() + "</strong>");
      }
    }
    else
    {
      ObjectRole objectRole = (ObjectRole) context.findAttribute(Controller.ATTRIBUTE_OBJECT);

      label("principalName", null)
          .setValue("<strong>" + objectRole.getPrincipalLabel() + "</strong>");
    }

    // role
    radio("role", "user.role.label", true)
        .addOption(SecurityService.ROLE_READER, "user.role." + SecurityService.ROLE_READER + ".label")
        .addOption(SecurityService.ROLE_EDITOR, "user.role." + SecurityService.ROLE_EDITOR + ".label")
        .addOption(SecurityService.ROLE_ADMINISTRATOR, "user.role." + SecurityService.ROLE_ADMINISTRATOR + ".label")
        .setLayoutStyle(RadioField.LAYOUT_MULTIPLE_LINES);
  }
}