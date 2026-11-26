/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.util;

import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.service.*;
import ch.epfl.kis.polywiki.system.*;
import ch.epfl.kis.polywiki.system.Factory;
import com.appilis.core.system.*;
import ch.epfl.kis.polywiki.util.*;

import java.io.*;
import java.security.*;

/**
 * DataGenerator
 */
public class DataGenerator
{
  private static final SecureRandom _random = new SecureRandom();
  private static final WikiService _wikiService = Factory.get(WikiService.class);
  private static final PageService _pageService = Factory.get(PageService.class);
  private static final CommentService _commentService = Factory.get(CommentService.class);
  private static final SubscriptionService _subscriptionService = Factory.get(SubscriptionService.class);

  /**
   * Returns a random Wiki.
   *
   * @return a random Wiki.
   */
  public static Wiki wiki()
  {
    Wiki wiki = new Wiki();

    wiki.setTemplateId(2);
    wiki.setDescription("C'est l'&eacute;t&eacute; " + StringUtil.randomString(16));
    wiki.setLabel("Test-" + StringUtil.randomString(8));
    wiki.setName("test-kis-" + StringUtil.randomString(32).toLowerCase());

    return wiki;
  }

  /**
   * Returns a random Page.
   *
   * @return a random Page.
   */
  public static Page page()
  {
    Page page = new Page();

    page.setId(_random.nextInt(1000000));

    page.setTitle(StringUtil.randomString(8));
    page.setName(StringUtil.randomString(32).toLowerCase());
    page.setContent(StringUtil.randomString(128));

    return page;
  }

  /**
   * Returns a random Subscription.
   *
   * @return a random Subscription.
   */
  public static Subscription subscription(Wiki wiki)
  {
    Subscription subscription = new Subscription();

    subscription.setEmail(Constants.MAIL_TEST_EMAIL);
    subscription.setWikiId(wiki.getId());
    subscription.setFootprint("123.45.67.89");
    subscription.setCode(StringUtil.randomString(8));
    subscription.setConfirmed(false);

    return subscription;
  }

  /**
   * Returns a random Subscription.
   *
   * @return a random Subscription.
   */
  public static Subscription subscription(Wiki wiki, Page page)
  {
    Subscription subscription = new Subscription();

    subscription.setEmail(Constants.MAIL_TEST_EMAIL);
    subscription.setWikiId(wiki.getId());
    subscription.setPageId(page.getId());
    subscription.setFootprint("123.45.67.89");
    subscription.setCode(StringUtil.randomString(8));
    subscription.setConfirmed(false);

    return subscription;
  }

  /**
   * Returns a random PageArchive.
   *
   * @return a random PageArchive.
   */
  public static PageArchive pageArchive()
  {
    PageArchive page = new PageArchive();

    page.setId(_random.nextInt(1000000));

    page.setTitle(StringUtil.randomString(8));
    page.setName(StringUtil.randomString(32).toLowerCase());
    page.setContent(StringUtil.randomString(128));

    return page;
  }

  /**
   * Returns a random page.
   *
   * @param wiki the wiki.
   * @return a random page.
   */
  public static Page page(Wiki wiki)
  {
    Page page = new Page();

    page.setTitle(StringUtil.randomString(8));
    page.setName(StringUtil.randomString(32).toLowerCase());
    page.setContent(StringUtil.randomString(128));

    page.setWikiId(wiki.getId());

    return page;
  }

  /**
   * Returns a random comment.
   *
   * @param page the page.
   * @return a random comment.
   */
  public static Comment comment(Page page)
  {
    Comment comment = new Comment();

    comment.setContent(StringUtil.randomString(16));

    comment.setPageId(page.getId());

    return comment;
  }

  /**
   * Inserts a Subscription for the given Wiki.
   *
   * @return the inserted Subscription.
   */
  public static Subscription insertSubscription(Wiki wiki)
  {
    Subscription subscription = subscription(wiki);

    return _subscriptionService.insert(subscription);
  }

  /**
   * Inserts a random Wiki.
   *
   * @return the inserted random Wiki.
   */
  public static Wiki insertWiki()
  {
    return _wikiService.insert(wiki());
  }

  /**
   * Inserts a random public Wiki.
   *
   * @return the inserted random public Wiki.
   */
  public static Wiki insertPublicWiki()
  {
    Wiki wiki = wiki();

    wiki.setIsPublic(true);

    return _wikiService.insert(wiki);
  }

  /**
   * Deletes the given Wiki.
   */
  public static void deleteWiki(Wiki wiki)
  {
    try
    {
      _wikiService.delete(wiki);
    }
    catch (IOException e)
    {
      throw new RuntimeException(e);
    }
  }

  /**
   * Inserts a random private Wiki.
   *
   * @return the inserted random private Wiki.
   */
  public static Wiki insertPrivateWiki()
  {
    Wiki wiki = wiki();

    wiki.setIsPublic(false);

    return _wikiService.insert(wiki);
  }

  /**
   * Inserts a random Page.
   *
   * @param wiki the wiki.
   * @return the inserted random Page.
   *         * @throws IOException on IO error.
   */
  public static Page insertPage(Wiki wiki)
  {
    return _pageService.insert(page(wiki));
  }

  /**
   * Inserts a random Comment.
   *
   * @param page the page.
   * @return the inserted random Comment.
   */
  public static Comment insertComment(Page page)
  {
    return _commentService.insert(comment(page));
  }

  /**
   * Returns a random User.
   *
   * @return a random User.
   */
  public static User user()
  {
    int userId = _random.nextInt(10000000);

    TestUser user = new TestUser(String.valueOf(userId));
    user.setFirstName(StringUtil.randomString(8));
    user.setLastName(StringUtil.randomString(8));
    user.setId(userId);

    return user;
  }
}