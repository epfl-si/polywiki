/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.role;

import java.security.Principal;

import org.apache.commons.lang.StringEscapeUtils;

import ch.epfl.kis.polywiki.model.BusinessObject;

/**
 * An object-level role (ACL entry), Hibernate-mapped in
 * hibernate/objectRole.hbm.xml. Phase 2 of the Appilis ejection: faithful port
 * of com.appilis.core.role.ObjectRole, extending the polywiki model base.
 */
public class ObjectRole extends BusinessObject {

  private String _principalName;
  private String _principalClassName;
  private String _principalLabel;
  private long _businessObjectId;
  private String _businessObjectClassName;
  private String _role;

  public ObjectRole() {
  }

  public ObjectRole(Principal principal, String role, BusinessObject businessObject) {
    this._principalName = principal.getName();
    this._principalClassName = principal.getClass().getName();
    this._role = role;
    this._businessObjectId = businessObject.getId();
    this._businessObjectClassName = businessObject.getClass().getName();
  }

  public String getPrincipalName() {
    return this._principalName;
  }

  public void setPrincipalName(String principalName) {
    this._principalName = principalName;
  }

  public Class principalClass() {
    try {
      return Class.forName(this._principalClassName);
    }
    catch (ClassNotFoundException e) {
      throw new RuntimeException(e);
    }
  }

  public String getPrincipalClassName() {
    return this._principalClassName;
  }

  public void setPrincipalClassName(String principalClassName) {
    this._principalClassName = principalClassName;
  }

  public Long getBusinessObjectId() {
    return this._businessObjectId;
  }

  public void setBusinessObjectId(Long businessObjectId) {
    this._businessObjectId = businessObjectId;
  }

  public String getPrincipalLabel() {
    return this._principalLabel;
  }

  public String getPrincipalLabelEncoded() {
    return StringEscapeUtils.escapeHtml((String) this._principalLabel);
  }

  public void setPrincipalLabel(String principalLabel) {
    this._principalLabel = principalLabel;
  }

  public Object getBusinessObjectClass() {
    try {
      return Class.forName(this._businessObjectClassName);
    }
    catch (ClassNotFoundException e) {
      throw new RuntimeException(e);
    }
  }

  public String getBusinessObjectClassName() {
    return this._businessObjectClassName;
  }

  public void setBusinessObjectClassName(String businessObjectClassName) {
    this._businessObjectClassName = businessObjectClassName;
  }

  public String getRole() {
    return this._role;
  }

  public void setRole(String role) {
    this._role = role;
  }
}
