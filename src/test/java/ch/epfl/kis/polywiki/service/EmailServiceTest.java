/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.service;

import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.system.*;
import ch.epfl.kis.polywiki.util.*;
import ch.epfl.kis.polywiki.system.*;
import ch.epfl.kis.polywiki.test.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.*;

/**
 * EmailServiceTestCase
 */
public class EmailServiceTest extends BaseWikiTest
{
  private LockService _lockService;
  private WikiService _wikiService;
  private SubscriptionService _subscriptionService;

  @BeforeEach
  public void setUp() throws Exception
  {
    super.setUp();

    _lockService = LockService.instance();
    _wikiService = Factory.get(WikiService.class);
    _subscriptionService = Factory.get(SubscriptionService.class);
  }

  /**
   * testSendLockReleasedNotification
   *
   * @throws Exception on error.
   */
  @Test
  public void sendLockReleasedNotification() throws Exception
  {
    User user = setValidUserContext();

    user.setFirstName("John");
    user.setLastName("Smith");

    Page page = new Page();

    page.setTitle("Lock test");

    page.setId(1);
    page.setWikiId(2);

    Lock lock1 = _lockService.addLock(page);
    Lock lock2 = _lockService.addLock(page);

    _lockService.addWatcher(lock1, Constants.MAIL_TEST_EMAIL, Locale.FRENCH);
    _lockService.addWatcher(lock2, Constants.MAIL_TEST_EMAIL, Locale.ENGLISH);

    EmailService.sendLockReleasedNotification(lock1);
    EmailService.sendLockReleasedNotification(lock2);
  }

  /**
   * testSendPageNotification
   *
   * @throws Exception on error.
   */
  @Test
  public void sendPageNotification() throws Exception
  {
    // first we cleanup all the subscription to avoid unwanted spam
    _subscriptionService.deleteAll();

    setValidUserContext();

    Wiki wiki = DataGenerator.insertWiki();

    wiki.setLabel("Polywiki");

    PageArchive archive = new PageArchive();
    archive.setId(1234567890);
    archive.setPageId(1234567890);
    archive.setWikiId(wiki.getId());
    archive.setAction(PageArchive.ACTION.update.toString());
    archive.setTitle("Ceci est un test");
    archive.setUserLabel("Jean-Paul Sartre");

    Subscription subscription = new Subscription();
    subscription.setComments(true);
    subscription.setEmail(Constants.MAIL_TEST_EMAIL);

    _subscriptionService.subscribeForPage(archive, subscription, null);

    subscription.setConfirmed(true);

    _subscriptionService.update(subscription);

    EmailService.sendPageNotification(archive, PageArchive.ACTION.update);

    _subscriptionService.delete(subscription);

    _wikiService.delete(wiki);
  }

  /**
   * testSendWikiNotification
   *
   * @throws Exception on error.
   */
  @Test
  public void sendWikiNotification() throws Exception
  {
    // first we cleanup all the subscription to avoid unwanted spam
    _subscriptionService.deleteAll();

    setValidUserContext();

    Wiki wiki = DataGenerator.insertWiki();

    wiki.setLabel("Polywiki");

    PageArchive archive = new PageArchive();
    archive.setId(1234567890);
    archive.setPageId(1234567890);
    archive.setWikiId(wiki.getId());
    archive.setAction(PageArchive.ACTION.update.toString());
    archive.setTitle("Ceci est un test");
    archive.setUserLabel("Jean-Paul Sartre");

    Subscription subscription = new Subscription();
    subscription.setComments(true);
    subscription.setEmail(Constants.MAIL_TEST_EMAIL);

    _subscriptionService.subscribeForWiki(wiki, subscription, null);

    subscription.setConfirmed(true);

    _subscriptionService.update(subscription);

    EmailService.sendPageNotification(archive, PageArchive.ACTION.update);

    _subscriptionService.delete(subscription);

    _wikiService.delete(wiki);
  }
}