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
 * SubscriptionConfirmController
 */

@Controller
@RequestMapping("/public/subscription/confirm.go")
public class SubscriptionConfirmController extends PublicController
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

    setAttribute("wiki", subscription.getWiki());

    // already confirmed
    if (subscription.getConfirmed())
    {
      successMessageRequest("subscription.confirm.success");

      return VIEW_SUCCESS;
    }

    String code = getAlphanumericParameter("code");

    if (!subscription.getCode().equals(code))
    {
      errorMessageRequest("subscription.error.code.invalid");

      return VIEW_ERROR;
    }

    _subscriptionService.confirmSubscribe(subscription);

    successMessageRequest("subscription.confirm.success");

    return VIEW_SUCCESS;
  }

  @Override
  public String getDefaultViewBase()
  {
    return "subscription/confirm";
  }
}
