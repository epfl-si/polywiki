/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.system.mvc;

import java.util.Map;

/**
 * A resolved request: which route to run, plus the optional short-URL rewriting
 * (request URI rewrite and/or synthesized parameters) that replicates what the
 * Apache proxy used to do before the request reached the application.
 */
public final class DispatchHandler
{
  private final Route _route;
  private final String _rewrittenUri;
  private final Map<String, String[]> _parameters;

  public DispatchHandler(Route route, String rewrittenUri, Map<String, String[]> parameters)
  {
    _route = route;
    _rewrittenUri = rewrittenUri;
    _parameters = parameters;
  }

  public Route route()
  {
    return _route;
  }

  /** The request URI the controller should see, or null to keep the request's own. */
  public String rewrittenUri()
  {
    return _rewrittenUri;
  }

  /** Parameters to synthesize (wikiName/pageName for short URLs), or null. */
  public Map<String, String[]> parameters()
  {
    return _parameters;
  }
}
