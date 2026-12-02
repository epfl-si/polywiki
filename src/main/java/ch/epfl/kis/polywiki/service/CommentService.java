/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.service;

import ch.epfl.kis.polywiki.datastore.Sort;
import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.util.*;
import ch.epfl.kis.polywiki.validator.*;

import java.util.*;

/**
 * CommentService lets you insert, update, delete and find comments.
 */
@ServiceMeta
    (
        objectType = "comment",
        objectClass = Comment.class,
        validator = CommentValidator.class
    )
public class CommentService extends BusinessObjectService
{
  /**
   * Inserts the given comment into the system.
   *
   * @param comment the comment to insert.
   * @return the inserted Comment.
   */
  public Comment insert(Comment comment)
  {
    if (comment.getCreated() == null)
    {
      comment.setCreated(new Date());
    }

    User user = SecurityService.getUser();

    format(comment);

    comment.setUserId(user.getName());
    comment.setUserLabel(user.getLabel());
    comment.setFootprint(SecurityService.getISecurityContext().getFootprint());

    _datastore.insert(comment);

    postInsert(comment);

    return comment;
  }

  /**
   * Formats the given comment before updating or inserting it.
   *
   * @param comment the comment.
   */
  private void format(Comment comment)
  {
    String content = Util.removeXss(comment.getContent());

    comment.setContent(content);
  }

  /**
   * Deletes the given comment from the system.
   *
   * @param comment the comment to delete.
   */
  public void delete(Comment comment)
  {
    _datastore.delete(comment);

    postDelete(comment);
  }

  /**
   * Returns the comment having the given id or null if it doesn't exist.
   *
   * @param id the comment id.
   * @return the comment having the given id or null if it doesn't exist.
   */
  public Comment get(long id)
  {
    return _datastore.get(Comment.class, id);
  }

  /**
   * Returns the comments of the given Page id.
   *
   * @param pageId the Page id.
   * @return the comments of the given Page id.
   */
  public List<Comment> byPageId(long pageId)
  {
    return _datastore.byAttribute(Comment.class, "pageId", pageId, "id ASC", 0, 5000);
  }

  /**
   * Returns the last comment of the system. This is most useful importer
   * test cases, to retrieve the last inserted comment.
   *
   * @return the last comment of the system.
   */
  public Comment last()
  {
    return _datastore.last(Comment.class);
  }

  /**
   * Returns the last Comments of the given page id.
   *
   * @param pageId the page id.
   * @param num the number of Comments to return.
   * @return the last Comments of the given wiki id.
   */
  public Collection<Comment> lastByPageId(long pageId, int num)
  {
    return _datastore.byAttribute(Comment.class, "pageId", pageId, Sort.desc("id").toWire(), 0, num);
  }

  /**
   * Returns the last Comments of the given wiki id. Comments are attached
   * to pages, so the wiki's pages are resolved first.
   *
   * @param wikiId the wiki id.
   * @param num the number of Comments to return.
   * @return the last Comments of the given wiki id.
   */
  public Collection<Comment> lastByWikiId(long wikiId, int num)
  {
    List<Page> pages = _datastore.byAttribute(Page.class, "wikiId", wikiId);
    if (pages.isEmpty())
    {
      return new ArrayList<Comment>();
    }
    Object[] pageIds = new Object[pages.size()];
    for (int i = 0; i < pages.size(); i++)
    {
      pageIds[i] = pages.get(i).getId();
    }
    return _datastore.byAttributeOr(Comment.class, "pageId", pageIds, Sort.desc("id").toWire(), 0, num);
  }
}