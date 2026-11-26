/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.service;

import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.validator.*;
import com.appilis.core.service.*;
import ch.epfl.kis.polywiki.util.*;

import jakarta.mail.*;
import java.util.*;

/**
 * SubscriptionService lets you insert, update, delete and find subscriptions.
 */
@ServiceMeta
    (
        objectType = "subscription",
        objectClass = Subscription.class,
        validator = SubscriptionValidator.class
    )
public class SubscriptionService extends BusinessObjectService
{
  private static final String QUERY_BY_PAGE_ARCHIVE = "SELECT * FROM subscription WHERE confirmed = 1 AND ((pageId = ?) OR (wikiId = ? AND pageId = 0))";
  private static final String QUERY_BY_PAGE_WITH_COMMENTS = "SELECT * FROM subscription WHERE confirmed = 1 AND comments = 1 AND ((pageId = ?) OR (wikiId = ? AND pageId = 0))";

  /**
   * Subscribes the given email to the given wiki. An email is sent with a
   * confirmation link. Until the user has clicked on the link, the user is
   * not fully subscribed.
   *
   * @param wiki the wiki the user wants to subscribe to.
   * @param locale the user's locale.
   * @return the newly created subscription.
   *         * @throws MessagingException if the email cannot be sent.
   */
  public Subscription subscribeForWiki(Wiki wiki, Subscription subscription, Locale locale) throws MessagingException
  {
    // we force the pageId to 0, the User is subscribed
    // to the whole wiki
    subscription.setPageId(0);

    subscription.setCreated(new Date());
    subscription.setFootprint(SecurityService.getISecurityContext().getFootprint());
    subscription.setConfirmed(false);
    subscription.setCode(StringUtil.randomString(8).toLowerCase());

    _datastore.insert(subscription);

    EmailService.sendSubscribeForWikiConfirmation(subscription, wiki, locale);

    return subscription;
  }

  /**
   * Subscribes the given email to the given page. An email is sent with a
   * confirmation link. Until the user has clicked on the link, the user is
   * not fully subscribed.
   *
   * @param page the page the user wants to subscribe to.
   * @param locale the user's locale.
   * @return the newly created subscription.
   * @throws MessagingException if the email cannot be sent.
   */
  public Subscription subscribeForPage(Page page, Subscription subscription, Locale locale) throws MessagingException
  {
    subscription.setCreated(new Date());
    subscription.setFootprint(SecurityService.getISecurityContext().getFootprint());
    subscription.setConfirmed(false);
    subscription.setCode(StringUtil.randomString(8).toLowerCase());

    _datastore.insert(subscription);

    EmailService.sendSubscribeForPageConfirmation(subscription, page, locale);

    return subscription;
  }

  /**
   * Returns true if the given email is subscribed to the given
   * wikiId and pageId.
   *
   * @param email the email.
   * @param wikiId the wiki id.
   * @param pageId the page id.
   * @return true if the given email is subscribed to the given
   * wikiId and pageId.
   */
  public boolean isSubscribed(String email, long wikiId, long pageId)
  {
    String[] attributes = {"wikiId", "pageId", "email"};
    Object[] values = {wikiId, pageId, email};

    Subscription subscription = _datastore.firstByAttributes(Subscription.class, attributes, values);

    if (subscription == null)
    {
      return false;
    }

    return subscription.getConfirmed();
  }

  /**
   * Returns all the subscriptions of the given Wiki.
   *
   * @param wiki the wiki.
   * @return all the subscriptions of the given Wiki.
   */
  public Collection<Subscription> byWiki(Wiki wiki)
  {
    return _datastore.byAttribute(Subscription.class, "wikiId", wiki.getId());
  }

  /**
   * Deletes all the subscriptions of the given wiki.
   *
   * @param wiki the wiki.
   */
  public void deleteByWiki(Wiki wiki)
  {
    Collection<Subscription> toDelete = byWiki(wiki);

    for (Subscription subscription : toDelete)
    {
      delete(subscription);
    }
  }

  /**
   * Returns the Subscriptions of the given page.
   *
   * @param pageArchive the PageArchive.
   * @return the subscriptions of the given page.
   */
  public List<Subscription> byPageArchive(PageArchive pageArchive)
  {
    return _datastore.byQuery(Subscription.class, QUERY_BY_PAGE_ARCHIVE, new Object[]{pageArchive.getPageId(), pageArchive.getWikiId()});
  }

  /**
   * Returns the Subscriptions of the given page with comments.
   *
   * @param page the page.
   * @return the subscriptions of the given page with comments.
   */
  public List<Subscription> byPageWithComments(Page page)
  {
    return _datastore.byQuery(Subscription.class, QUERY_BY_PAGE_WITH_COMMENTS, new Object[]{page.getId(), page.getWikiId()});
  }

  /**
   * Confirms the given subscription.
   *
   * @param subscription the subscription to confirm.
   */
  public void confirmSubscribe(Subscription subscription)
  {
    subscription.setConfirmed(true);

    _datastore.update(subscription);
  }

  /**
   * Confirms the given (un)subscription.
   *
   * @param subscription the subscription to unsusbcribe.
   */
  public void confirmUnsubscribe(Subscription subscription)
  {
    _datastore.delete(subscription);
  }

  /**
   * Inserts the given subscription into the system.
   *
   * @param subscription the subscription to insert.
   * @return the inserted subscription.
   */
  public Subscription insert(Subscription subscription)
  {
    _datastore.insert(subscription);

    return subscription;
  }

  /**
   * Updates the given subscription on the system.
   *
   * @param subscription the subscription to update.
   */
  public void update(Subscription subscription)
  {
    _datastore.update(subscription);
  }

  /**
   * Deletes the given subscription from the system.
   *
   * @param subscription the subscription to delete.
   */
  public void delete(Subscription subscription)
  {
    _datastore.delete(subscription);
  }

  /**
   * Returns the subscription having the given id or null if it doesn't exist.
   *
   * @param id the subscription id.
   * @return the subscription having the given id or null if it doesn't exist.
   */
  public Subscription get(int id)
  {
    return _datastore.get(Subscription.class, id);
  }

  /**
   * Returns the subscription having the given id or null if it doesn't exist.
   *
   * @param id the subscription id.
   * @return the subscription having the given id or null if it doesn't exist.
   */
  public Subscription get(long id)
  {
    return _datastore.get(Subscription.class, id);
  }

  /**
   * Returns the subscription having the given id or null if it doesn't exist.
   *
   * @param id the subscription id.
   * @return the subscription having the given id or null if it doesn't exist.
   */
  public Subscription get(String id)
  {
    try
    {
      return get(Integer.parseInt(id));
    }
    catch (NumberFormatException e)
    {
      return null;
    }
  }

  /**
   * Deletes all the subscriptions (useful for testcases).
   */
  protected void deleteAll()
  {
    List<Subscription> all = all(null, 0, Integer.MAX_VALUE);

    for (Subscription subscription : all)
    {
      delete(subscription);
    }
  }
}