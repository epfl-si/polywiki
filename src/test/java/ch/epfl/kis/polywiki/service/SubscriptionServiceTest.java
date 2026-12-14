/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.service;

import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.system.*;
import ch.epfl.kis.polywiki.util.*;
import ch.epfl.kis.polywiki.system.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.*;

/**
 * Test case for the SubscriptionService.
 */

public class SubscriptionServiceTest extends BaseWikiTest
{
  private SubscriptionService _subscriptionService;
  private WikiService _wikiService;

  @BeforeEach
  public void setUp() throws Exception
  {
    super.setUp();

    _subscriptionService = Factory.get(SubscriptionService.class);
    _wikiService = Factory.get(WikiService.class);
  }

  @Test
  public void isSubscribed() throws Exception
  {
    setValidUserContext();

    String email = Constants.MAIL_TEST_EMAIL;

    Wiki wiki = DataGenerator.insertWiki();
    Page page = DataGenerator.insertPage(wiki);

    assertFalse(_subscriptionService.isSubscribed(email, wiki.getId(), page.getId()));

    Subscription wikiSub = DataGenerator.subscription(wiki);
    Subscription pageSub = DataGenerator.subscription(wiki, page);

    _subscriptionService.subscribeForWiki(wiki, wikiSub, Locale.ENGLISH);

    // not confirmed
    assertFalse(_subscriptionService.isSubscribed(email, wiki.getId(), 0));

    // confirm
    wikiSub.setConfirmed(true);

    _subscriptionService.update(wikiSub);

    // confirmed, check for Wiki, Page.id = 0
    assertTrue(_subscriptionService.isSubscribed(email, wiki.getId(), 0));

    // check for Page
    assertFalse(_subscriptionService.isSubscribed(email, wiki.getId(), page.getId()));

    // subscribe for Page
    _subscriptionService.subscribeForPage(page, pageSub, Locale.ENGLISH);

    // not confirmed
    assertFalse(_subscriptionService.isSubscribed(email, wiki.getId(), page.getId()));

    // confirm
    pageSub.setConfirmed(true);

    _subscriptionService.update(pageSub);

    // confirmed
    assertTrue(_subscriptionService.isSubscribed(email, wiki.getId(), page.getId()));

    // cleanup
    _wikiService.delete(wiki);
  }
}