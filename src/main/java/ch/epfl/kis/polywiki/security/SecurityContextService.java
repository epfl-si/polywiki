/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.security;

/**
 * Holds the {@link ISecurityContext} for the current thread. The
 * {@link SecurityContextFilter} installs a {@link ServletSecurityContext} for
 * every request. Phase 3 of the Appilis ejection: faithful port of
 * com.appilis.core.security.SecurityContextService.
 */
public final class SecurityContextService {

  private static final ThreadLocal<ISecurityContext> _threadContext = new ThreadLocal<ISecurityContext>();

  private SecurityContextService() {
  }

  public static ISecurityContext getISecurityContext() {
    return _threadContext.get();
  }

  public static ISecurityContext setSecurityContext(ISecurityContext context) {
    _threadContext.set(context);
    return context;
  }

  public static TestSecurityContext setTestCaseSecurityContext() {
    TestSecurityContext context = new TestSecurityContext();
    _threadContext.set(context);
    return context;
  }

  public static void removeSecurityContext() {
    _threadContext.set(null);
  }
}
