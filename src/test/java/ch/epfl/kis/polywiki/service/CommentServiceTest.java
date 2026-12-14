/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.service;

import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.util.*;
import ch.epfl.kis.polywiki.system.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.*;

/**
 * CommentServiceTestCase
 */
public class CommentServiceTest extends BaseWikiTest
{
  private CommentService _commentService;
  private WikiService _wikiService;

  @BeforeEach
  public void setUp() throws Exception
  {
    super.setUp();

    _commentService = Factory.get(CommentService.class);
    _wikiService = Factory.get(WikiService.class);
  }

  /**
   * testInsert
   *
   * @throws Exception on error.
   */
  @Test
  public void insert() throws Exception
  {
    setValidUserContext();

    Wiki wiki = DataGenerator.insertWiki();
    Page page = DataGenerator.insertPage(wiki);

    Comment comment = DataGenerator.comment(page);

    comment.setContent("<script>alert('hello')</script><b>bonjour</b>");

    _commentService.insert(comment);

    Comment last = _commentService.last();

    // script should be striped
    assertEquals("<b>bonjour</b>", last.getContent());

    _wikiService.delete(wiki);
  }

  @Test
  public void lastByWikiId() throws Exception
  {
    setValidUserContext();

    Wiki wiki = DataGenerator.insertWiki();
    Page page = DataGenerator.insertPage(wiki);

    Comment comment1 = DataGenerator.insertComment(page);
    Comment comment2 = DataGenerator.insertComment(page);
    Comment comment3 = DataGenerator.insertComment(page);

    Collection<Comment> comments = _commentService.lastByWikiId(wiki.getId(), 10);

    assertEquals(3, comments.size());

    int index = 0;

    for (Comment comment : comments)
    {
      if (index == 0)
      {
        assertEquals(comment3, comment);
      }

      if (index == 1)
      {
        assertEquals(comment2, comment);
      }

      if (index == 2)
      {
        assertEquals(comment1, comment);
      }

      index++;
    }

    _wikiService.delete(wiki);
  }

  @Test
  public void lastByPageId() throws Exception
  {
    setValidUserContext();

    Wiki wiki = DataGenerator.insertWiki();
    Page page1 = DataGenerator.insertPage(wiki);
    Page page2 = DataGenerator.insertPage(wiki);

    Comment comment1 = DataGenerator.insertComment(page1);
    Comment comment2 = DataGenerator.insertComment(page1);
    Comment comment3 = DataGenerator.insertComment(page1);
    Comment comment4 = DataGenerator.insertComment(page2);
    Comment comment5 = DataGenerator.insertComment(page2);

    Collection<Comment> comments = _commentService.lastByPageId(page1.getId(), 10);

    assertEquals(3, comments.size());

    assertFalse(comments.contains(comment4));
    assertFalse(comments.contains(comment5));

    int index = 0;

    for (Comment comment : comments)
    {
      if (index == 0)
      {
        assertEquals(comment3, comment);
      }

      if (index == 1)
      {
        assertEquals(comment2, comment);
      }

      if (index == 2)
      {
        assertEquals(comment1, comment);
      }

      index++;
    }

    _wikiService.delete(wiki);
  }
}