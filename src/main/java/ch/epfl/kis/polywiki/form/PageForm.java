/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.form;

import ch.epfl.kis.polywiki.model.*;
import com.appilis.core.form.*;
import ch.epfl.kis.polywiki.system.*;

import jakarta.servlet.jsp.*;
import java.io.*;

/**
 * PageForm
 */
public class PageForm extends Form
{
  public PageForm(PageContext context, int mode)
  {
    super(context, mode);

    Wiki wiki = (Wiki) _pageContext.findAttribute("wiki");

    if (isInsertMode())
    {
      hidden("wikiId");
    }

    // sets the name and title if they have been
    // specified in the url
    if (isInsertMode() && !hasErrors())
    {
      setValue("name", _request.getParameter("name"));
      setValue("title", _request.getParameter("title"));
    }

    text("title");

    if (isUpdateMode())
    {
      Page page = (Page) getAttribute("page");

      if (!page.isHomepage())
      {
        text("name")
            .setPrefix(wiki.getAbsoluteUrl() + "/");
      }
      else
      {
        hidden("name");
      }
    }
    else
    {
      text("name")
          .setPrefix(wiki.getAbsoluteUrl() + "/");
    }

    textArea("content")
        .setSpellCheck(true);
  }

  /**
   * Override to add buttons.
   */
  @Override
  protected void printSubmitLine() throws IOException
  {
    _out.print("<tr><td width=\"5%\">&nbsp;</td><td width=\"95%\">&nbsp;</td>");

    _out.print("<tr>");

    _out.print("<td align=\"right\"");

    _out.print(" class=\"" + CSS_SUBMIT + "\"");

    _out.print(">");

    _out.print("</td>");

    _out.print("<td");

    if (getShowHelpText())
    {
      _out.print(" colspan=\"2\"");
    }

    _out.print(" class=\"" + CSS_SUBMIT + "\"");

    _out.print(">");
    _out.print("<input id=\"pageFormSaveSubmitButton\" type=\"submit\" style=\"font-weight:bold\" value=\"" + Message.get("common.save", _locale) + "\" onclick=\"needToConfirm=false;\"> ");
    _out.print("<input id=\"pageFormSaveAndCloseSubmitButton\" name=\"saveAndClose\" type=\"submit\" value=\"" + Message.get("common.saveAndClose", _locale) + "\" onclick=\"needToConfirm=false;\"> ");

    // cancel button
    if (isUpdateMode())
    {
      _out.print(" &nbsp; &nbsp; &nbsp; <input type=\"submit\" name=\"cancel\" value=\"" + Message.get("common.cancel", _locale) + "\" onclick=\"return handleCancel()\">");
    }

    _out.print("</td>");
    _out.print("</tr>");
  }
}