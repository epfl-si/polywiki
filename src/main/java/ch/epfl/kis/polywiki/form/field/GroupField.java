/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.form.field;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * A group of subfields rendered as one row; the form recurses into its
 * children at add() time. Phase 8 of the Appilis ejection: faithful port
 * of com.appilis.core.form.field.GroupField.
 */
public class GroupField
  extends Field {

  private Map _fields = new LinkedHashMap();

  @Override
  protected void printBody() {
  }

  @Override
  public String getFocusFieldName() {
    if (_focusField != null) {
      return _focusField;
    }
    return ((Field)_fields.values().iterator().next()).getFocusFieldName();
  }

  public Field getField(String name) {
    return (Field)_fields.get(name);
  }

  public Collection getFields() {
    return _fields.values();
  }

  public void setFields(Map fields) {
    _fields = fields;
  }

  public void addField(Field field) {
    _fields.put(field.getName(), field);
  }

  public void removeField(Field field) {
    _fields.remove(field.getName());
  }
}
