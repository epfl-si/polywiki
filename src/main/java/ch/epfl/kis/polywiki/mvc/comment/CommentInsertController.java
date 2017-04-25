/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.mvc.comment;

import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.service.*;
import com.appilis.core.mvc.controller.*;
import com.appilis.core.system.*;

/**
 * CommentInsertController
 */
@ControllerMeta
    (
        service = CommentService.class,
        navigation = {
            "${wiki.label}:${wiki.absoluteUrl}",
            "${page.title}:${page.absoluteUrl}",
            "comment.plural"},
        success = "/public/comment/list.go?pageId=${page.id}",
        menu = "wikiSidebar",
        title = "comment.insert.new"
    )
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