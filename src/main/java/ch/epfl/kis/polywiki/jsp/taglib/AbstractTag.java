/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.jsp.taglib;

import java.io.IOException;

import jakarta.servlet.jsp.JspException;
import jakarta.servlet.jsp.JspWriter;
import jakarta.servlet.jsp.tagext.TagSupport;

/**
 * Base class of the simple output tags: wraps {@link #doStartTag(JspWriter)}
 * so that implementations never see the IOException directly. Phase 5 of the
 * Appilis ejection: faithful port of com.appilis.core.jsp.taglib.AbstractTag.
 */
public class AbstractTag extends TagSupport {

  @Override
  public int doStartTag() throws JspException {
    try {
      return doStartTag(pageContext.getOut());
    }
    catch (IOException e) {
      throw new JspException(e.getMessage(), e);
    }
  }

  public int doStartTag(JspWriter out) throws IOException, JspException {
    return 0;
  }
}
