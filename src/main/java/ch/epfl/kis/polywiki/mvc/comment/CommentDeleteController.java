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
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * CommentDeleteController
 */

@Controller
@RequestMapping("/private/comment/delete.go")
public class CommentDeleteController extends PrivateNoTokenController
{
  private static final CommentService _commentService = Factory.get(CommentService.class);

  @Override
  public String securityCheck(Object object) throws Exception
  {
    Comment comment = _commentService.get(getIdParameter());

    if (comment == null)
    {
      return page404();
    }

    Wiki wiki = comment.getWiki();

    setAttribute("wiki", wiki);

    // security check
    if (!SecurityService.canDeleteComment(wiki))
    {
      return page403();
    }

    setAttribute("comment", comment);

    return null;
  }

  @Override
  public String afterSecurityCheck() throws Exception
  {
    Comment comment = (Comment) getAttribute("comment");

    _commentService.delete(comment);

    successMessageSession("comment.delete.success");

    String url = UrlService.getCommentListUrl(comment.getPageId(), UrlService.RELATIVE_CONTEXT_PATH);

    return redirect(url);
  }
}
