/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.mvc.comment;

import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.service.*;
import ch.epfl.kis.polywiki.system.mvc.controller.*;
import ch.epfl.kis.polywiki.system.Factory;
import com.appilis.core.system.*;

/**
 * CommentInsertController
 */

public class CommentInsertController extends InsertController
{
  private static final PageService _pageService = Factory.get(PageService.class);

  @Override
  public String securityCheck(Object object) throws Exception
  {
    Page page = _pageService.get(getIntParameter("pageId"));

    // security check
    if (!SecurityService.canInsertComment(page))
    {
      return page403();
    }

    setAttribute("page", page);
    setAttribute("wiki", page.getWiki());

    return null;
  }

  @Override
  public void beforeIndex() throws Exception
  {
    addIntValue("pageId", 0);
  }
}