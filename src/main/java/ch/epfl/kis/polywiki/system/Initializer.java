/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.system;

import java.util.Map;

/**
 * The application-bootstrap contract: implemented by {@link Init} and
 * instantiated by {@link ApplicationInitializer} from the
 * "appilis.applicationInitializer" property. Phase 6 of the Appilis
 * ejection: faithful port of com.appilis.core.system.Initializer.
 */
public interface Initializer {

  void initialize(Map<String, String> params) throws Exception;
}
