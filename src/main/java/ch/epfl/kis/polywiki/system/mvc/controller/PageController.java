/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.system.mvc.controller;

import ch.epfl.kis.polywiki.util.StringUtil;

/**
 * Serves the flat <code>/page/&lt;name&gt;</code> views (phase 1 of the Appilis
 * ejection: faithful port of com.appilis.core.mvc.controller.PageController;
 * metadata comes from the routes.tsv row + MetaWeaver, not from a source
 * annotation).
 */
public class PageController extends PublicController {

  @Override
  public String getView() throws Exception {
    String page = this._request.getRequestURI();
    page = page.substring(6);
    page = StringUtil.alphanumeric(page, "-").toLowerCase();
    return page;
  }
}
