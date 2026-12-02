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
 * Prints the "N item(s)" message for the count attribute, or for the
 * "a6Count" / "count" request attribute when the attribute is not set. The
 * jar {@link Message} class stays on the jar until Phase 6. Phase 5 of the
 * Appilis ejection: faithful port of com.appilis.core.jsp.taglib.CountMessageTag,
 * including the jar's unguarded longValue() when no count attribute exists.
 */
public class CountMessageTag extends AbstractTag {

  private Integer _count;
  private String _singular;
  private String _plural;

  @Override
  public int doStartTag(JspWriter out) throws IOException, JspException {
    long count;
    HttpServletRequest request = (HttpServletRequest) pageContext.getRequest();
    Locale locale = Controller.getLocale(request);
    if (_count != null) {
      count = _count.intValue();
    } else {
      Number number = (Number) pageContext.findAttribute("a6Count");
      if (number == null) {
        number = (Number) pageContext.findAttribute("count");
      }
      count = number.longValue();
    }
    out.print("<p>");
    if (count == 1L) {
      out.print(Message.get(_singular, locale));
    } else {
      out.print(Message.format(_plural, locale, count));
    }
    out.print("</p>");
    return 0;
  }

  public String getSingular() {
    return _singular;
  }

  public void setSingular(String singular) {
    _singular = singular;
  }

  public String getPlural() {
    return _plural;
  }

  public void setPlural(String plural) {
    _plural = plural;
  }

  public Integer getCount() {
    return _count;
  }

  public void setCount(Integer count) {
    _count = count;
  }
}
