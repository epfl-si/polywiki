/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.model;

import java.util.Date;

/**
 * The payment business object. Not mapped in the hibernate configuration and
 * not persisted in this deployment; ported because the {@link ch.epfl.kis.polywiki.payment.IPaymentService}
 * contract references it. Phase 7 of the Appilis ejection: faithful port of
 * com.appilis.core.model.app.Payment.
 */
public class Payment extends BusinessObject {

  private long _userId;
  private long _objectId;
  private String _objectName;
  private Date _created;
  private String _createdFootprint;
  private float _amount;
  private String _currency;
  private String _method;
  private String _provider;
  private String _providerReference;
  private String _merchantReference;

  public long getUserId() {
    return _userId;
  }

  public void setUserId(long userId) {
    _userId = userId;
  }

  public long getObjectId() {
    return _objectId;
  }

  public void setObjectId(long objectId) {
    _objectId = objectId;
  }

  public String getObjectName() {
    return _objectName;
  }

  public void setObjectName(String objectName) {
    _objectName = objectName;
  }

  public Date getCreated() {
    return _created;
  }

  public void setCreated(Date created) {
    _created = created;
  }

  public String getCreatedFootprint() {
    return _createdFootprint;
  }

  public void setCreatedFootprint(String createdFootprint) {
    _createdFootprint = createdFootprint;
  }

  public float getAmount() {
    return _amount;
  }

  public void setAmount(float amount) {
    _amount = amount;
  }

  public String getCurrency() {
    return _currency;
  }

  public void setCurrency(String currency) {
    _currency = currency;
  }

  public String getMethod() {
    return _method;
  }

  public void setMethod(String method) {
    _method = method;
  }

  public String getProvider() {
    return _provider;
  }

  public void setProvider(String provider) {
    _provider = provider;
  }

  public String getProviderReference() {
    return _providerReference;
  }

  public void setProviderReference(String providerReference) {
    _providerReference = providerReference;
  }

  public String getMerchantReference() {
    return _merchantReference;
  }

  public void setMerchantReference(String merchantReference) {
    _merchantReference = merchantReference;
  }
}
