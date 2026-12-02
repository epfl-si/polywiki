/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.mvc.comment;

import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.service.*;
import ch.epfl.kis.polywiki.system.mvc.controller.*;
import ch.epfl.kis.polywiki.system.Factory;
import ch.epfl.kis.polywiki.system.*;
import org.springframework.stereotype.Controller;
import ch.epfl.kis.polywiki.service.CommentService;

/**
 * CommentInsertController
 */

@Controller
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

  @Override
  public Class<?> getDefaultService()
  {
    return CommentService.class;
  }

  @Override
  public String getDefaultMenu()
  {
    return "wikiSidebar";
  }

  @Override
  public String getDefaultTitle()
  {
    return "comment.insert.new";
  }

  @Override
  public String getDefaultSuccess()
  {
    return "/public/comment/list.go?pageId=${page.id}";
  }

  @Override
  public String[] getDefaultNavigation()
  {
    return new String[] { "${wiki.label}:${wiki.absoluteUrl}", "${page.title}:${page.absoluteUrl}", "comment.plural" };
  }
}
