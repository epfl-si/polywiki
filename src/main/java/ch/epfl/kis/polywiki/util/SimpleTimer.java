/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.util;

/**
 * Minimal wall-clock stopwatch.
 *
 * Phase 0 of the Appilis ejection: faithful port of
 * com.appilis.core.util.SimpleTimer (binary-only libs/appilis-latest.jar),
 * API-identical so call sites can be migrated mechanically.
 */
public class SimpleTimer {

  private long _start;
  private long _stop;

  public SimpleTimer() {
    start();
  }

  public void start() {
    _start = System.currentTimeMillis();
  }

  public void stop() {
    _stop = System.currentTimeMillis();
  }

  public long elapsedMillis() {
    return _stop - _start;
  }

  public long elapsedSeconds() {
    return (_stop - _start) / 1000L;
  }

  public void printElapsedMillis() {
    System.out.println(System.currentTimeMillis() - _start);
  }
}
