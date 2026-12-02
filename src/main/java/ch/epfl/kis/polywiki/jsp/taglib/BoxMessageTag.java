/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.jsp.taglib;

import java.io.IOException;
import java.util.Locale;

import ch.epfl.kis.polywiki.system.Message;

import ch.epfl.kis.polywiki.system.mvc.controller.Controller;

import jakarta.servlet.jsp.JspException;
import jakarta.servlet.jsp.JspWriter;

/**
 * Prints a message box of the given type ("info", "success", "warning" or
 * "error"). The jar {@link Message} class stays on the jar until Phase 6.
 * Phase 5 of the Appilis ejection: faithful port of
 * com.appilis.core.jsp.taglib.BoxMessageTag.
 */
public class BoxMessageTag extends AbstractTag {

  private String _type;
  private String _message;
  private boolean _showType;

  @Override
  public int doStartTag(JspWriter out) throws IOException, JspException {
    Locale locale = Controller.getLocale(pageContext);
    String typeLabel = Message.get("common." + _type, locale);
    String messageLabel = Message.get(_message, locale);
    out.print("<div class=\"" + _type + "\">");
    if (_showType) {
      out.print("<strong>" + typeLabel + "</strong> : ");
    }
    out.print(messageLabel + "</div>");
    return 0;
  }

  public String getType() {
    return _type;
  }

  public void setType(String type) {
    _type = type;
  }

  public String getMessage() {
    return _message;
  }

  public void setMessage(String message) {
    _message = message;
  }

  public boolean getShowType() {
    return _showType;
  }

  public void setShowType(boolean showType) {
    _showType = showType;
  }
}
