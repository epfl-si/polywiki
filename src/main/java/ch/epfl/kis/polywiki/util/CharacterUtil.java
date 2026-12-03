/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.util;

/**
 * Character helpers.
 */
public class CharacterUtil {

  private CharacterUtil() {
  }

  public static boolean isInArray(char c, char[] array) {
    for (char aChar : array) {
      if (c == aChar) {
        return true;
      }
    }
    return false;
  }
}
