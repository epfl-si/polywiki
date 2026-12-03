/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.service;

public interface IBusinessObjectServiceListener {

  void preInsert(BusinessObjectServiceEvent event);

  void postInsert(BusinessObjectServiceEvent event);

  void preUpdate(BusinessObjectServiceEvent event);

  void postUpdate(BusinessObjectServiceEvent event);

  void preDelete(BusinessObjectServiceEvent event);

  void postDelete(BusinessObjectServiceEvent event);
}
