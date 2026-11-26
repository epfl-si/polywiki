/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.service;

import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.system.*;
import ch.epfl.kis.polywiki.util.*;

/**
 * UrlService.
 */
public class UrlService
{
  /**
   * Private constructor, use static methods instead.
   */
  private UrlService()
  {
  }

  /**
   * The level specifying no context path, e.g. "/privacy.do".
   */
  public static final int NO_CONTEXT_PATH = 0;

  /**
   * The level specifying a relative context path, e.g.
   * "/application/privacy.do".
   */
  public static final int RELATIVE_CONTEXT_PATH = 1;

  /**
   * The level specifying an absolute context path, e.g.
   * "https://www.application.com/application/privacy.do".
   */
  public static final int ABSOLUTE_CONTEXT_PATH = 2;

  public static String getWikiUpdatesRssUrl(Wiki wiki, int level)
  {
    return prefix("/public/export/rss/wiki/updates/" + wiki.getId(), level);
  }

  public static String getWikiCommentsRssUrl(Wiki wiki, int level)
  {
    return prefix("/public/export/rss/wiki/comments/" + wiki.getId(), level);
  }

  public static String getPageUpdatesRssUrl(Wiki wiki, int level)
  {
    return prefix("/public/export/rss/page/updates/" + wiki.getId(), level);
  }

  public static String getPageCommentsRssUrl(Wiki wiki, int level)
  {
    return prefix("/public/export/rss/page/comments/" + wiki.getId(), level);
  }

  /**
   * Returns the Subscription confirm URL.
   */
  public static String getSubscriptionConfirmUrl(Subscription subscription, int level)
  {
    return prefix("/public/subscription/confirm.go?id=" + subscription.getId() + "&code=" + subscription.getCode(), level);
  }

  /**
   * Returns the Subscription unsubscribe URL.
   */
  public static String getSubscriptionUnsubscribeUrl(Subscription subscription, int level)
  {
    return prefix("/public/subscription/unsubscribe.go?id=" + subscription.getId() + "&code=" + subscription.getCode(), level);
  }

  /**
   * Returns the wiki list url.
   *
   * @param level the context path level.
   * @return the wiki list url.
   */
  public static String getWikiListUrl(int level)
  {
    return prefix("/private/wiki/my.go", level);
  }

  /**
   * Returns the login url.
   *
   * @param level the context path level.
   * @return the login url.
   */
  public static String getLoginUrl(int level)
  {
    return prefix("/private/wiki/my.go", level);
  }

  /**
   * Returns the logout url.
   *
   * @param level the context path level.
   * @return the logout url.
   */
  public static String getLogoutUrl(int level)
  {
    return prefix("/noindex/logout.go", level);
  }

  /**
   * Returns a private url, see PrivateUrlAction for more informations.
   *
   * @param wiki the wiki.
   * @param url the url.
   * @return a private url, see PrivateUrlAction for more informations.
   * @see ch.epfl.kis.polywiki.mvc.PrivateUrlController
   */
  public static String privateUrl(Wiki wiki, String url)
  {
    url = HttpUtil.encode(url);

    // if the wiki has a base url we must use it because of cookies
    if (Check.isEmpty(wiki.getBaseUrl()))
    {
      return prefix("/private/url.go?url=" + url, UrlService.ABSOLUTE_CONTEXT_PATH);
    }
    else
    {
      return wiki.getAbsoluteUrl() + "/private/url.go?url=" + url;
    }
  }

  /**
   * Returns the given url prefixed for the given level.
   *
   * @param url the url.
   * @param level the context path level.
   * @return the given url prefixed for the given level.
   */
  public static String getUrl(String url, int level)
  {
    return prefix(url, level);
  }

  /**
   * Returns the page update url.
   *
   * @param page the page.
   * @param level the context path level.
   * @return the page update url.
   */
  public static String getPageUpdateUrl(Page page, int level)
  {
    return prefix("/private/page/update.go?id=" + page.getId(), level);
  }

  /**
   * Returns the comment list url for the given page.
   *
   * @param pageId the page id.
   * @param level the context path level.
   * @return the comment list url.
   */
  public static String getCommentListUrl(long pageId, int level)
  {
    return prefix("/public/comment/list.go?pageId=" + pageId, level);
  }

  /**
   * Returns the comment delete url for the given comment.
   *
   * @param comment the comment.
   * @param level the context path level.
   * @return the comment delete url.
   */
  public static String getCommentDeleteUrl(Comment comment, int level)
  {
    return prefix("/private/comment/delete.go?id=" + comment.getId(), level);
  }

  /**
   * Returns the page print url.
   *
   * @param page the page.
   * @param level the context path level.
   * @return the page print url.
   */
  public static String getPagePrintUrl(Page page, int level)
  {
    return prefix("/public/page/print.go?id=" + page.getId(), level);
  }

  /**
   * Returns the view diff URL for the given PageArchive.
   *
   * @param pageArchive the PageArchive.
   * @param level
   * @return
   */
  public static String getViewDiffUrl(PageArchive pageArchive, int level)
  {
    PageArchive.ACTION action = PageArchive.ACTION.valueOf(pageArchive.getAction());

    switch (action)
    {
    case insert:
    {
      return pageArchive.getAbsoluteUrl();
    }
    case delete:
    {
      Wiki wiki = pageArchive.getWiki();

      return wiki.getSitemapUrl();
    }
    // update & revert
    default:
    {
      return prefix("/private/pageArchive/diff.go?ids=" + pageArchive.getId() + "&ids=" + pageArchive.getPreviousId(), level);
    }
    }
  }

  /**
   * Prefix the given url with the full site url (e.g. https://www.site.fr)
   * or the context path depending on the full parameter.
   *
   * @param level the context path level, see the class static fields.
   * @param url the url to prefix.
   * @return the given url prefixed.
   */
  private static String prefix(String url, int level)
  {
    switch (level)
    {
    case RELATIVE_CONTEXT_PATH:
    {
      return Constants.SITE_CONTEXT_PATH + url;
    }
    case ABSOLUTE_CONTEXT_PATH:
    {
      return Constants.SITE_BASE_URL_SECURE + url;
    }
    default:
    {
      return url;
    }
    }
  }
}