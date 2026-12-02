/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.jsp.taglib;

import java.io.IOException;

import jakarta.servlet.jsp.JspException;
import jakarta.servlet.jsp.JspWriter;

/**
 * Prints the script that puts the focus on the given form input and sets the
 * caret at the end. Phase 5 of the Appilis ejection: faithful port of
 * com.appilis.core.jsp.taglib.FocusTag.
 */
public class FocusTag extends AbstractTag {

  private String _input;

  @Override
  public int doStartTag(JspWriter out) throws IOException, JspException {
    out.print("<script>var i=document." + _input + ";var t=i.value;i.focus();i.value=String.fromCharCode(35);i.value=t;</script>");
    return 0;
  }

  public String getInput() {
    return _input;
  }

  public void setInput(String input) {
    _input = input;
  }
}
