/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.mail.impl;

import ch.epfl.kis.polywiki.mail.IMailService;

/**
 * The mail service base. Phase 7 of the Appilis ejection: faithful port of
 * com.appilis.core.mail.impl.BaseMailService.
 *
 * Also implements the jar's IMailService while the jar remains on the
 * classpath: the jar Factory resolves the configured mail class through the
 * shared "appilis.factory.mail" property and casts it to
 * com.appilis.core.mail.IMailService. The two interfaces are
 * method-identical (jakarta.mail types on both sides), so no bridge code is
 * needed. Bridge dies with the jar in phase 9.
 */
public abstract class BaseMailService implements IMailService, com.appilis.core.mail.IMailService {
}
