/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.jsp.taglib;

import java.io.IOException;

import ch.epfl.kis.polywiki.service.PermService;
import ch.epfl.kis.polywiki.system.Factory;
import ch.epfl.kis.polywiki.system.Message;
import ch.epfl.kis.polywiki.system.mvc.controller.Controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.jsp.JspException;
import jakarta.servlet.jsp.JspWriter;

/**
 * Prints an HTML anchor, optionally wrapped in a list item, hidden when the
 * session user lacks the given permission, with a message-key body and an
 * href prefixed by the context path when absolute. Tag omitted from the
 * Phase 5 port and restored after the portal pages surfaced its absence:
 * faithful port of com.appilis.core.jsp.taglib.LinkTag.
 */
public class LinkTag extends AbstractBodyTag {

  private String _perm;
  private boolean _li;
  private String _message;
  private String _href;
  private String _css;
  private String _id;
  private static final PermService _permService = Factory.get(PermService.class);

  @Override
  public int doStartTag(JspWriter out) throws JspException, IOException {
    if (_perm != null && !_permService.hasPerm(_perm)) {
      return 0;
    }
    if (_li) {
      out.print("<li>");
    }
    out.print("<a");
    if (_id != null) {
      out.print(" id=\"" + _id + "\"");
    }
    if (_css != null) {
      out.print(" class=\"" + _css + "\"");
    }
    if (_href.startsWith("/")) {
      out.print(" href=\"" + ((HttpServletRequest) pageContext.getRequest()).getContextPath() + _href + "\">");
    }
    else {
      out.print(" href=\"" + _href + "\">");
    }
    if (_message != null) {
      out.print(Message.get(_message, Controller.getLocale(pageContext)));
    }
    return 2;
  }

  @Override
  public int doEndTag(JspWriter out) throws JspException, IOException {
    if (_perm != null && !_permService.hasPerm(_perm)) {
      return 0;
    }
    out.print("</a>");
    if (_li) {
      out.print("</li>");
    }
    return 6;
  }

  public String getId() {
    return _id;
  }

  public void setId(String id) {
    _id = id;
  }

  public String getPerm() {
    return _perm;
  }

  public void setPerm(String perm) {
    _perm = perm;
  }

  public boolean getLi() {
    return _li;
  }

  public void setLi(boolean li) {
    _li = li;
  }

  public String getMessage() {
    return _message;
  }

  public void setMessage(String message) {
    _message = message;
  }

  public String getHref() {
    return _href;
  }

  public void setHref(String href) {
    _href = href;
  }

  public String getCss() {
    return _css;
  }

  public void setCss(String css) {
    _css = css;
  }
}
