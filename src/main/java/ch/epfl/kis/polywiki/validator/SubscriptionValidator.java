/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.validator;

import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.service.*;
import ch.epfl.kis.polywiki.system.Factory;
import ch.epfl.kis.polywiki.system.*;

import java.util.*;

/**
 * SubscriptionValidator.
 */
public class SubscriptionValidator extends Validator
{
  private static final SubscriptionService _subscriptionService = Factory.get(SubscriptionService.class);

  public SubscriptionValidator (Object object, Map<String, Object> values, int mode, Locale locale)
  {
    super(object, values, mode, locale);

    attribute("typeId");
    intEnum("subscription.typeId.label");

    attribute("wikiId");
    isInt();

    attribute("pageId");
    isInt();

    attribute("email");
    email();

    // check if this email is already subscribed
    if (!attributeHasError())
    {
      int typeId = getValueAsInt("typeId");
      int wikiId = getValueAsInt("wikiId");
      int pageId = getValueAsInt("pageId");
      String email = getValueAsString("email");

      // if it's a Subscription for the whole wiki,
      // the page id is irrelevant
      if (typeId == Subscription.TYPE_ID_WIKI)
      {
        pageId = 0;
      }

      if (_subscriptionService.isSubscribed(email, wikiId, pageId))
      {
        error("subscription.error.already");
      }
    }

    attribute("comments");
    isBoolean();
  }
}