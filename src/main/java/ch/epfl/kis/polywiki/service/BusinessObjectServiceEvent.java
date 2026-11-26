/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.service;

import java.util.EventObject;

/**
 * Phase 2 of the Appilis ejection: faithful port of
 * com.appilis.core.service.BusinessObjectServiceEvent.
 */
public class BusinessObjectServiceEvent extends EventObject {

  public BusinessObjectServiceEvent(Object source) {
    super(source);
  }
}
