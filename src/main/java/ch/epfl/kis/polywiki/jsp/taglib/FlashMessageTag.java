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
 * Prints the flash message ("type:key" in the "a6FlashMessage" attribute) and
 * consumes it from the session. The jar {@link Message} class stays on the
 * jar until Phase 6. Phase 5 of the Appilis ejection: faithful port of
 * com.appilis.core.jsp.taglib.FlashMessageTag, including the raw (String)
 * cast of the flash object and the session attribute removal.
 */
public class FlashMessageTag extends AbstractTag {

  private boolean _showType;

  @Override
  public int doStartTag(JspWriter out) throws IOException, JspException {
    Object flashObject = pageContext.findAttribute("a6FlashMessage");
    if (flashObject == null) {
      return 0;
    }
    String flashMessage = (String) flashObject;
    int separator = flashMessage.indexOf(":");
    String type = flashMessage.substring(0, separator);
    String message = flashMessage.substring(separator + 1);
    Locale locale = Controller.getLocale(pageContext);
    String typeLabel = Message.get("common." + type, locale);
    String messageLabel = Message.get(message, locale);
    out.print("<div class=\"" + type + "\">");
    if (_showType) {
      out.print("<strong>" + typeLabel + "</strong> : ");
    }
    out.print(messageLabel + "</div>");
    pageContext.getSession().removeAttribute("a6FlashMessage");
    return 0;
  }

  public boolean getShowType() {
    return _showType;
  }

  public void setShowType(boolean showType) {
    _showType = showType;
  }
}
