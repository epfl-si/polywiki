/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.listener;

import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.service.*;
import com.appilis.core.service.*;
import com.appilis.core.service.app.*;
import com.appilis.core.system.*;

/**
 * Listeners for the CommentService regarding linked objects.
 */
public class LinkCommentServiceListener extends BaseBusinessObjectServiceListener
{
  private static final PageService _pageService = Factory.get(PageService.class);

  public void postInsert(BusinessObjectServiceEvent event)
  {
    Comment comment = (Comment) event.getSource();

    // we increment the number of comments for the corresponding page
    _pageService.incrementNumComment(comment.getPage());

    // we send the email to the subscribers
    EmailService.sendCommentNotification(comment);
  }

  public void postDelete(BusinessObjectServiceEvent event)
  {
    Comment comment = (Comment) event.getSource();

    // we decrement the number of comments for the corresponding page
    _pageService.decrementNumComment(comment.getPage());
  }
}