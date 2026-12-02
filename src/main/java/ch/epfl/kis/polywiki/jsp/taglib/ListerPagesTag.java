/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.jsp.taglib;

import java.io.IOException;
import java.util.Locale;

import ch.epfl.kis.polywiki.system.Message;

import ch.epfl.kis.polywiki.system.mvc.controller.Controller;
import ch.epfl.kis.polywiki.util.HttpUtil;
import ch.epfl.kis.polywiki.util.NumberUtil;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.jsp.JspException;
import jakarta.servlet.jsp.JspWriter;

/**
 * Prints the table footer with the previous / page number / next links of
 * the enclosing {@link ListerTag}. The message keys keep their original
 * "com.appilis.core.jsp.taglib" prefix: they address entries in the message
 * bundle, not classes. The jar {@link Message} class stays on the jar until
 * Phase 6. Phase 5 of the Appilis ejection: faithful port of
 * com.appilis.core.jsp.taglib.ListerPagesTag, including the jar's float
 * arithmetic and its missing anchor on the previous and page-number links.
 */
public class ListerPagesTag extends AbstractTag {

  @Override
  public int doStartTag(JspWriter out) throws IOException, JspException {
    HttpServletRequest request = (HttpServletRequest) pageContext.getRequest();
    Locale locale = Controller.getLocale(request);
    ListerTag parent = (ListerTag) getParent();
    long count = parent.getCount();
    int limit = parent.getLimit();
    String pageParameter = parent.getPageParameter();
    String path = parent.getPath();
    path = path == null ? HttpUtil.getForwardedRequestUri(request, true) : request.getContextPath() + path;
    if (count == 0L) {
      return 0;
    }
    int numPage = (int) Math.ceil((float) count / (float) limit);
    if (numPage == 1) {
      return 0;
    }
    String anchor = null;
    if (parent.getUseAnchor()) {
      anchor = "lister";
    }
    int currentPage = NumberUtil.parseInt(request.getParameter(pageParameter), 1);
    if (currentPage > numPage) {
      return 0;
    }
    out.print("<tfoot>\n");
    out.print("<tr><td colspan=\"" + parent.getHeaders() + "\">");
    String pageLabel = Message.get("com.appilis.core.jsp.taglib.ListerPagesTag.page", locale);
    out.print(pageLabel + " : ");
    if (currentPage > 1) {
      String link = currentPage == 2 ? HttpUtil.removeParameterFromUrl(path, pageParameter, null, true) : HttpUtil.addParameterToUrl(path, pageParameter, String.valueOf(currentPage - 1), null, true);
      String previousLabel = Message.get("com.appilis.core.jsp.taglib.ListerPagesTag.previous", locale);
      out.print("<a id=\"linkPreviousPage\" href=\"" + link + "\">" + previousLabel + "</a> ");
    }
    int startPage = currentPage - 9;
    int diffToEnd = numPage - currentPage;
    int endPage;
    if (startPage < 2) {
      startPage = 1;
    }
    endPage = diffToEnd == 0 ? currentPage : (diffToEnd > 9 ? currentPage + 9 : currentPage + diffToEnd);
    for (int i = startPage; i <= endPage; i++) {
      if (i == currentPage) {
        out.print("<strong>" + i + "</strong> ");
        continue;
      }
      String link = i == 1 ? HttpUtil.removeParameterFromUrl(path, pageParameter, null, true) : HttpUtil.addParameterToUrl(path, pageParameter, String.valueOf(i), null, true);
      out.print("<a href=\"" + link + "\">" + i + "</a> ");
    }
    if (currentPage != numPage) {
      String link = HttpUtil.addParameterToUrl(path, pageParameter, String.valueOf(currentPage + 1), anchor, true);
      String nextLabel = Message.get("com.appilis.core.jsp.taglib.ListerPagesTag.next", locale);
      out.print("<a id=\"linkNextPage\" href=\"" + link + "\">" + nextLabel + "</a> ");
    }
    out.print("</td></tr>\n");
    out.print("</tfoot>\n");
    return 0;
  }
}
