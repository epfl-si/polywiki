/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.web;

import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.service.*;
import ch.epfl.kis.polywiki.util.*;
import ch.epfl.kis.polywiki.system.*;
import org.junit.*;

/**
 * SubscriptionWebTest.
 */
public class SubscriptionWebTest extends BaseWebTest
{
  @Test
  public void confirm()
  {
    SecurityService.setValidUserContext();

    Wiki wiki = DataGenerator.insertPublicWiki();

    Subscription subscription = DataGenerator.insertSubscription(wiki);

    // page 404
    get("/public/subscription/confirm.go");
    assertTextPresent("common.page.404");

    // wrong code
    get("/public/subscription/confirm.go?id=" + subscription.getId() + "&code=wrong");
    assertTextPresent("subscription.error.code.invalid");

    // ok
    get("/public/subscription/confirm.go?id=" + subscription.getId() + "&code=" + subscription.getCode());
    assertTextPresent("subscription.confirm.success");

    // cleanup
    DataGenerator.deleteWiki(wiki);
  }

  @Test
  public void submit()
  {
    String email = Config.get("mail.account.test.email");

    SecurityService.setValidUserContext();

    Wiki wiki = DataGenerator.insertPublicWiki();

    Page page = Factory.get(PageService.class).byWiki(wiki.getId()).get(0);

    get("/public/subscription/submit.go?wikiId=" + wiki.getId() + "&pageId=" + page.getId());

    set("subscriptionFormEmail", email);

    click("subscriptionFormSubmitButton");

    assertTextPresent(email);

    assertTextPresent("Your request has been processed successfully");

    // cleanup
    DataGenerator.deleteWiki(wiki);
  }

  @Test
  public void unsubscribe()
  {
    SecurityService.setValidUserContext();

    Wiki wiki = DataGenerator.insertPublicWiki();

    Subscription subscription = DataGenerator.insertSubscription(wiki);

    // page 404
    get("/public/subscription/unsubscribe.go");
    assertTextPresent("common.page.404");

    // wrong code
    get("/public/subscription/unsubscribe.go?id=" + subscription.getId() + "&code=wrong");
    assertTextPresent("subscription.error.code.invalid");

    // ok
    get("/public/subscription/unsubscribe.go?id=" + subscription.getId() + "&code=" + subscription.getCode());
    assertTextPresent("subscription.unsubscribe.success");

    // cleanup
    DataGenerator.deleteWiki(wiki);
  }
}