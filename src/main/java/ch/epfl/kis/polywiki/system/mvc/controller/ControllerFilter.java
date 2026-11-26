/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.system.mvc.controller;

/**
 * Hook executed after every controller execution. Registered on
 * {@link Controller#addFilter(ControllerFilter)} at boot (phase 1 of the
 * Appilis ejection: faithful port of com.appilis.core.mvc.controller.ControllerFilter).
 */
public interface ControllerFilter {

  void afterExecute(Controller controller);
}
