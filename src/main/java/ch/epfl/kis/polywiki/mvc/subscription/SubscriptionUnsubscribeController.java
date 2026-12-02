/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.mvc.subscription;

import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.service.*;
import ch.epfl.kis.polywiki.system.mvc.controller.*;
import ch.epfl.kis.polywiki.system.Factory;
import ch.epfl.kis.polywiki.system.*;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * SubscriptionUnsubscribeController
 */

@Controller
@RequestMapping("/public/subscription/unsubscribe.go")
public class SubscriptionUnsubscribeController extends PublicController
{
  // no securityCheck(), it's a public Controller

  private static final SubscriptionService _subscriptionService = Factory.get(SubscriptionService.class);

  @Override
  public String getView() throws Exception
  {
    Subscription subscription = _subscriptionService.get(getIdParameter());

    if (subscription == null)
    {
      return page404();
    }

    String code = getAlphanumericParameter("code");

    setAttribute("wiki", subscription.getWiki());

    // wrong code
    if (!subscription.getCode().equals(code))
    {
      errorMessageRequest("subscription.error.code.invalid");

      return VIEW_ERROR;
    }

    _subscriptionService.confirmUnsubscribe(subscription);

    successMessageRequest("subscription.unsubscribe.success");

    return VIEW_SUCCESS;
  }

  @Override
  public String getDefaultViewBase()
  {
    return "subscription/unsubscribe";
  }
}
