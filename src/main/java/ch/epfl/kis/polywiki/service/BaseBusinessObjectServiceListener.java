/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.service;

/**
 * No-op base for the business-object service listeners. Phase 2 of the Appilis
 * ejection: faithful port of
 * com.appilis.core.service.app.BaseBusinessObjectServiceListener. The four
 * ch.epfl.kis.polywiki.listener.* classes extend this one; it lives in the
 * service package so their existing ch.epfl.kis.polywiki.service.* wildcard
 * import resolves it (and the event type) without further edits.
 */
public abstract class BaseBusinessObjectServiceListener implements IBusinessObjectServiceListener {

  @Override
  public void preInsert(BusinessObjectServiceEvent event) {
  }

  @Override
  public void postInsert(BusinessObjectServiceEvent event) {
  }

  @Override
  public void preUpdate(BusinessObjectServiceEvent event) {
  }

  @Override
  public void postUpdate(BusinessObjectServiceEvent event) {
  }

  @Override
  public void preDelete(BusinessObjectServiceEvent event) {
  }

  @Override
  public void postDelete(BusinessObjectServiceEvent event) {
  }
}
