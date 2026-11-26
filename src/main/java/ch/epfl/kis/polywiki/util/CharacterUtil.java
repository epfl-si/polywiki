/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.util;

/**
 * Character helpers.
 *
 * Phase 0 of the Appilis ejection: faithful port of
 * com.appilis.core.util.CharacterUtil (binary-only libs/appilis-latest.jar),
 * API-identical so call sites can be migrated mechanically.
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
