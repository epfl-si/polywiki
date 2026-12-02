/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.jsp.taglib;

import java.io.IOException;
import java.util.Locale;

import ch.epfl.kis.polywiki.system.Message;

import ch.epfl.kis.polywiki.system.mvc.controller.Controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.jsp.JspException;
import jakarta.servlet.jsp.JspWriter;

/**
 * Prints the localized message for the given key, optionally formatted with
 * up to three arguments. The jar {@link Message} class stays on the jar until
 * Phase 6. Phase 5 of the Appilis ejection: faithful port of
 * com.appilis.core.jsp.taglib.MessageTag.
 */
public class MessageTag extends AbstractTag {

  private String _key;
  private Object _arg0;
  private Object _arg1;
  private Object _arg2;

  public String getKey() {
    return _key;
  }

  public void setKey(String key) {
    _key = key;
  }

  public Object getArg0() {
    return _arg0;
  }

  public void setArg0(Object arg0) {
    _arg0 = arg0;
  }

  public Object getArg1() {
    return _arg1;
  }

  public void setArg1(Object arg1) {
    _arg1 = arg1;
  }

  public Object getArg2() {
    return _arg2;
  }

  public void setArg2(Object arg2) {
    _arg2 = arg2;
  }

  @Override
  public int doStartTag(JspWriter out) throws IOException, JspException {
    Locale locale = Controller.getLocale((HttpServletRequest) pageContext.getRequest());
    if (_arg0 == null) {
      out.print(Message.get(_key, locale));
      return 0;
    }
    Object[] arguments = new Object[] { _arg0, _arg1, _arg2 };
    out.print(Message.format(_key, locale, arguments));
    return 0;
  }
}
