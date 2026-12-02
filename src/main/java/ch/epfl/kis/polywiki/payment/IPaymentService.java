/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.payment;

import java.util.Map;

import ch.epfl.kis.polywiki.model.BaseUser;
import ch.epfl.kis.polywiki.model.Payment;
import ch.epfl.kis.polywiki.system.mvc.controller.Controller;

/**
 * The payment contract. No implementation is configured in this deployment
 * (Factory.payment() resolves a missing property and returns null); the
 * interface is ported for completeness of the ejection. Phase 7 of the
 * Appilis ejection: faithful port of com.appilis.core.payment.IPaymentService,
 * with the signatures re-typed to the polywiki Payment / BaseUser /
 * Controller.
 */
public interface IPaymentService {

  String PARAM_AMOUNT = "amount";
  String PARAM_MERCHANT_REFERENCE = "merchantReference";
  String PARAM_LANGUAGE = "language";
  String PARAM_SUBMIT_LABEL = "submitLabel";
  String PARAM_SUBMIT_SUFFIX = "submitSuffix";

  Payment get(long id);

  String getProviderName();

  String getPaymentForm(Map<String, String> params);

  boolean isPaymentValid(Controller controller);

  Payment getPayment(BaseUser user, Controller controller);

  void insert(Payment payment);

  void paymentParams(Map<String, String> params);

  void beforeSuccess(BaseUser user, Controller controller);
}
