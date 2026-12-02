/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.jsp.taglib;

import java.io.IOException;

import ch.epfl.kis.polywiki.system.Message;

import ch.epfl.kis.polywiki.system.mvc.controller.Controller;
import ch.epfl.kis.polywiki.util.Check;
import ch.epfl.kis.polywiki.util.HttpUtil;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.jsp.JspException;
import jakarta.servlet.jsp.JspWriter;

/**
 * Prints a lister column header, with a sort link when the column is
 * sortable and more than one row exists. The jar {@link Message} class stays
 * on the jar until Phase 6. Phase 5 of the Appilis ejection: faithful port
 * of com.appilis.core.jsp.taglib.ListerHeaderTag, including the jar's
 * mutation of the pooled tag's _align and _label fields.
 */
public class ListerHeaderTag extends AbstractTag {

  private String _name;
  private String _label;
  private boolean _sortable = true;
  private String _align;
  private String _width;

  @Override
  public int doStartTag(JspWriter out) throws IOException, JspException {
    HttpServletRequest request = (HttpServletRequest) pageContext.getRequest();
    ListerTag parent = (ListerTag) getParent();
    if (parent == null) {
      throw new JspException("The <listerHeader> tag must be used inside a <lister> tag");
    }
    parent.increaseHeaders();
    String anchor = null;
    if (parent.getUseAnchor()) {
      anchor = "lister";
    }
    long count = parent.getCount();
    String sortDefault = parent.getSortDefault();
    String sort = request.getParameter(parent.getSortParameter());
    String path = parent.getPath();
    path = path == null ? HttpUtil.getForwardedRequestUri(request, true) : request.getContextPath() + path;
    out.print("<th");
    String thStyle = "white-space:nowrap;width:" + _width;
    if (_align == null) {
      _align = "left";
    }
    thStyle = thStyle + ";text-align:" + _align;
    out.print(" style=\"" + thStyle + "\"");
    _label = Message.get(_label, Controller.getLocale(request));
    out.print(">");
    if (Check.isEmpty(_label)) {
      _sortable = false;
    }
    if (_sortable && count > 1L) {
      if (isSortSelected(sort, sortDefault, "")) {
        printSortLink(out, path, "-", anchor);
      } else {
        printSortLink(out, path, "", anchor);
      }
      out.print(_label);
      out.print("</a>");
    } else {
      out.print(_label);
    }
    out.print("</th>");
    return 0;
  }

  private void printSortLink(JspWriter out, String url, String sortType, String anchor) throws IOException {
    String link = HttpUtil.addParameterToUrl(url, "sort", sortType + _name, anchor, true);
    out.print("<a href=\"" + link + "\">");
  }

  private boolean isSortSelected(String sort, String sortDefault, String sortType) {
    return sort != null && sort.equals(sortType + _name) || sort == null && sortDefault.equals(sortType + _name);
  }

  public String getName() {
    return _name;
  }

  public void setName(String name) {
    _name = name;
  }

  public String getLabel() {
    return _label;
  }

  public void setLabel(String label) {
    _label = label;
  }

  public boolean isSortable() {
    return _sortable;
  }

  public void setSortable(boolean sortable) {
    _sortable = sortable;
  }

  public String getAlign() {
    return _align;
  }

  public void setAlign(String align) {
    _align = align;
  }

  public String getWidth() {
    return _width;
  }

  public void setWidth(String width) {
    _width = width;
  }
}
