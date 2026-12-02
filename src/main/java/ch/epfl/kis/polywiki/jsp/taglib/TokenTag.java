/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.jsp.taglib;

import java.io.IOException;

import ch.epfl.kis.polywiki.util.StringUtil;

import jakarta.servlet.http.HttpSession;
import jakarta.servlet.jsp.JspWriter;

/**
 * Prints the hidden transaction-token input, creating the session token on
 * first use. Phase 5 of the Appilis ejection: faithful port of
 * com.appilis.core.jsp.taglib.TokenTag.
 */
public class TokenTag extends AbstractTag {

  @Override
  public int doStartTag(JspWriter out) throws IOException {
    HttpSession session = pageContext.getSession();
    String token = (String) session.getAttribute("a6Token");
    if (token == null) {
      token = StringUtil.randomString(32);
      session.setAttribute("a6Token", token);
    }
    out.print("<input type=\"hidden\" name=\"a6Token\" value=\"" + token + "\">\n");
    return 0;
  }
}
