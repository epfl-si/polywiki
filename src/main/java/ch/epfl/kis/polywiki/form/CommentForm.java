/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.form;

import com.appilis.core.form.*;

import jakarta.servlet.jsp.*;

/**
 * CommentForm
 */
public class CommentForm extends Form
{
  public CommentForm(PageContext context, int mode)
  {
    super(context, mode);

    hidden("pageId");

    textArea("content");
  }
}