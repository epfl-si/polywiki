/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.util;

/**
 * Minimal wall-clock stopwatch.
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
