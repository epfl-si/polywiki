/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.mvc.comment;

import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.service.*;
import com.appilis.core.mvc.controller.*;
import com.appilis.core.system.*;

import java.util.*;

/**
 * CommentListController
 */
@ControllerMeta
    (
        objectType = "comment",
        path = "/public/comment/list.go",
        navigation = {
            "${wiki.label}:${wiki.absoluteUrl}",
            "${page.title}:${page.absoluteUrl}",
            "comment.plural"},
        menu = "wikiSidebar",
        sort = "created ASC"
    )
public class CommentListController extends ListController
{
  private static final PageService _pageService = Factory.get(PageService.class);
  private static final CommentService _commentService = Factory.get(CommentService.class);

  @Override
  public String securityCheck(Object object) throws Exception
  {
    Page page = _pageService.get(getIntParameter("pageId"));

    if (page == null)
    {
      return page404();
    }

    Wiki wiki = page.getWiki();

    // the wiki can be null if it was deleted
    if (wiki == null)
    {
      return page404();
    }

    setAttribute("wiki", wiki);

    // security check
    String security = SecurityService.controllerCanReadWiki(this, wiki, getRequestUrl());

    if (security != null)
    {
      return security;
    }

    setAttribute("page", page);

    return null;
  }

  @Override
  protected List find(String sort, int offset, int limit) throws Exception
  {
    return _commentService.byPageId(getIntParameter("pageId", 0));
  }

  @Override
  protected long count() throws Exception
  {
    Page page = (Page) getAttribute("page");

    return page.getNumComment();
  }
}