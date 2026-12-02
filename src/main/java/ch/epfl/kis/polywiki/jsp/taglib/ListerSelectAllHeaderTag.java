/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.jsp.taglib;

import java.io.IOException;

import ch.epfl.kis.polywiki.system.Message;

import jakarta.servlet.jsp.JspException;
import jakarta.servlet.jsp.JspWriter;

/**
 * Prints the select-all checkbox column header. The jar {@link Message}
 * class stays on the jar until Phase 6. Phase 5 of the Appilis ejection:
 * faithful port of com.appilis.core.jsp.taglib.ListerSelectAllHeaderTag,
 * including the jar's use of the raw servlet request locale (not the
 * controller locale) for the help text.
 */
public class ListerSelectAllHeaderTag extends AbstractTag {

  public static final String SELECT_ALL_CHECKBOX_NAME = "selectAllCheckbox";
  public static final String JAVASCRIPT_FUNCTION = "selectAllCheckboxes";

  private String _width = "1%";
  private String _helpText;
  private String _formName;

  @Override
  public int doStartTag(JspWriter out) throws IOException, JspException {
    ListerTag parent = (ListerTag) getParent();
    if (parent == null) {
      throw new JspException("The <listerSelectAllHeaderTag> tag must be used inside a <lister> tag");
    }
    parent.increaseHeaders();
    out.print("<th style=\"width:" + _width + "\">");
    out.print("<input type=\"checkbox\" name=\"selectAllCheckbox\" onClick=\"selectAllCheckboxes(document." + _formName + ")\"");
    if (_helpText != null) {
      _helpText = Message.get(_helpText, pageContext.getRequest().getLocale());
      out.print(" title=\"" + _helpText + "\"");
    }
    out.print(">");
    out.print("</th>");
    return 0;
  }

  public String getWidth() {
    return _width;
  }

  public void setWidth(String width) {
    _width = width;
  }

  public String getHelpText() {
    return _helpText;
  }

  public void setHelpText(String helpText) {
    _helpText = helpText;
  }

  public String getFormName() {
    return _formName;
  }

  public void setFormName(String formName) {
    _formName = formName;
  }
}
