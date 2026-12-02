/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.jsp.taglib;

import java.io.IOException;

import jakarta.servlet.jsp.JspException;
import jakarta.servlet.jsp.JspWriter;
import jakarta.servlet.jsp.tagext.BodyContent;
import jakarta.servlet.jsp.tagext.BodyTagSupport;

/**
 * Base class of the body tags: wraps {@link #doStartTag(JspWriter)} and
 * {@link #doEndTag(JspWriter)} so that implementations never see the
 * IOException directly, and prints the evaluated body to the enclosing
 * writer exactly once. Phase 5 of the Appilis ejection: faithful port of
 * com.appilis.core.jsp.taglib.AbstractBodyTag (doAfterBody returns 0, i.e.
 * SKIP_BODY, like the jar).
 */
public abstract class AbstractBodyTag extends BodyTagSupport {

  @Override
  public int doStartTag() throws JspException {
    try {
      return doStartTag(pageContext.getOut());
    }
    catch (IOException e) {
      throw new JspException(e.getMessage(), e);
    }
  }

  @Override
  public int doEndTag() throws JspException {
    try {
      return doEndTag(pageContext.getOut());
    }
    catch (IOException e) {
      throw new JspException(e.getMessage(), e);
    }
  }

  @Override
  public int doAfterBody() throws JspException {
    BodyContent body = getBodyContent();
    if (body != null) {
      try {
        JspWriter out = body.getEnclosingWriter();
        out.print(body.getString());
      }
      catch (IOException e) {
        throw new JspException(e);
      }
    }
    return 0;
  }

  public int doStartTag(JspWriter out) throws IOException, JspException {
    return 2;
  }

  public int doEndTag(JspWriter out) throws IOException, JspException {
    return 6;
  }
}
