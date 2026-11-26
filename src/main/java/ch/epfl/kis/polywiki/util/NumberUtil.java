/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.util;

import java.security.SecureRandom;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.Collections;

/**
 * Number parsing (with defaults), formatting and random generation.
 *
 * Phase 0 of the Appilis ejection: faithful port of
 * com.appilis.core.util.NumberUtil (binary-only libs/appilis-latest.jar),
 * API-identical so call sites can be migrated mechanically.
 */
public class NumberUtil {

  private static final DecimalFormat JAVA_FORMAT = new DecimalFormat("0.##");
  private static final SecureRandom _random = new SecureRandom();

  private NumberUtil() {
  }

  public static int randomInt(String range) {
    String[] operands = range.split("\\.\\.");
    int min = Integer.parseInt(operands[0]);
    int max = Integer.parseInt(operands[1]);
    return NumberUtil.randomInt(min, max);
  }

  public static int randomInt(int min, int max) {
    if (min == max) {
      return min;
    }
    int diff = max - min;
    return min + _random.nextInt(diff + 1);
  }

  public static int randomInt(int length) {
    if (length < 1 || length > 10) {
      throw new IllegalArgumentException("Length must be between 1 inclusive and 10 inclusive");
    }
    int subLimit = (int) Math.pow(10.0, length - 1);
    int upLimit = 9 * subLimit;
    return _random.nextInt(upLimit) + subLimit;
  }

  public static int[] randomInts(int[] array, int num) {
    int[] copy = new int[array.length];
    System.arraycopy(array, 0, copy, 0, array.length);
    ArrayUtil.shuffle(copy);
    int[] result = new int[num];
    System.arraycopy(copy, 0, result, 0, num);
    return result;
  }

  public static int[] randomInts(int min, int max, int num) {
    ArrayList<Integer> list = new ArrayList<Integer>();
    for (int i = min; i <= max; ++i) {
      list.add(i);
    }
    Collections.shuffle(list);
    int[] result = new int[num];
    for (int i = 0; i < num; ++i) {
      result[i] = list.get(i);
    }
    return result;
  }

  public static int[] divisors(int num, boolean includeSelf) {
    ArrayList<Integer> list = new ArrayList<Integer>();
    for (int i = 1; i <= num; ++i) {
      if (num % i != 0 || !includeSelf && (i == 1 || i == num)) {
        continue;
      }
      list.add(i);
    }
    int[] divisors = new int[list.size()];
    for (int i = 0; i < divisors.length; ++i) {
      divisors[i] = list.get(i);
    }
    return divisors;
  }

  public static boolean isPrime(int num) {
    if (num == 2) {
      return true;
    }
    if (num % 2 == 0) {
      return false;
    }
    int i = 3;
    while (i * i <= num) {
      if (num % i == 0) {
        return false;
      }
      i += 2;
    }
    return true;
  }

  public static String formatInt(int value, char groupingSeparator) {
    String valueString = String.valueOf(value);
    StringBuilder result = new StringBuilder();
    if (value < 0) {
      result.append('-');
      valueString = valueString.substring(1);
    }
    char[] characters = valueString.toCharArray();
    for (int i = 0; i < characters.length; ++i) {
      result.append(characters[i]);
      if (i + 1 == characters.length || (characters.length - (i + 1)) % 3 != 0) {
        continue;
      }
      result.append(groupingSeparator);
    }
    return result.toString();
  }

  /**
   * Keeps the digits of the string and parses them ("a12b3" -> 123). Throws
   * NumberFormatException when the string holds no digit at all.
   */
  public static int parseIntLenient(String string) {
    int length = string.length();
    StringBuilder result = new StringBuilder(length);
    for (int i = 0; i < length; ++i) {
      char currentChar = string.charAt(i);
      if (!Character.isDigit(currentChar)) {
        continue;
      }
      result.append(currentChar);
    }
    return Integer.parseInt(result.toString());
  }

  public static int parseIntLenient(String string, int defaultValue) {
    if (Check.isEmpty(string)) {
      return defaultValue;
    }
    try {
      return NumberUtil.parseIntLenient(string);
    }
    catch (NumberFormatException e) {
      return defaultValue;
    }
  }

  public static int parseInt(String value, int defaultValue) {
    if (Check.isEmpty(value)) {
      return defaultValue;
    }
    try {
      return Integer.parseInt(value);
    }
    catch (NumberFormatException e) {
      return defaultValue;
    }
  }

  public static long parseLong(String value, long defaultValue) {
    if (Check.isEmpty(value)) {
      return defaultValue;
    }
    try {
      return Long.parseLong(value);
    }
    catch (NumberFormatException e) {
      return defaultValue;
    }
  }

  public static int parseInt(Object value, int defaultValue) {
    if (value == null) {
      return defaultValue;
    }
    try {
      return Integer.parseInt(value.toString());
    }
    catch (NumberFormatException e) {
      return defaultValue;
    }
  }

  public static String javaFormat(double number) {
    return JAVA_FORMAT.format(number);
  }

  public static double parseDoubleLenient(String string, char[] decimalSeparators) {
    int length = string.length();
    StringBuilder toParse = new StringBuilder(length);
    boolean hasUnit = false;
    for (int i = 0; i < length; ++i) {
      char currentChar = string.charAt(i);
      if (Character.isDigit(currentChar)) {
        toParse.append(currentChar);
        continue;
      }
      if (!CharacterUtil.isInArray(currentChar, decimalSeparators) || hasUnit) {
        continue;
      }
      toParse.append('.');
      hasUnit = true;
    }
    return Double.parseDouble(toParse.toString());
  }

  public static double parseDoubleLenient(String string, char[] decimalSeparators, double defaultValue) {
    if (Check.isEmpty(string)) {
      return defaultValue;
    }
    try {
      return NumberUtil.parseDoubleLenient(string, decimalSeparators);
    }
    catch (NumberFormatException e) {
      return defaultValue;
    }
  }

  public static String toRomanNumeral(int value) {
    if (value < 1 || value > 3999) {
      return "Invalid value";
    }
    String s = "";
    while (value >= 1000) {
      s = s + "M";
      value -= 1000;
    }
    while (value >= 900) {
      s = s + "CM";
      value -= 900;
    }
    while (value >= 500) {
      s = s + "D";
      value -= 500;
    }
    while (value >= 400) {
      s = s + "CD";
      value -= 400;
    }
    while (value >= 100) {
      s = s + "C";
      value -= 100;
    }
    while (value >= 90) {
      s = s + "XC";
      value -= 90;
    }
    while (value >= 50) {
      s = s + "L";
      value -= 50;
    }
    while (value >= 40) {
      s = s + "XL";
      value -= 40;
    }
    while (value >= 10) {
      s = s + "X";
      value -= 10;
    }
    while (value >= 9) {
      s = s + "IX";
      value -= 9;
    }
    while (value >= 5) {
      s = s + "V";
      value -= 5;
    }
    while (value >= 4) {
      s = s + "IV";
      value -= 4;
    }
    while (value >= 1) {
      s = s + "I";
      --value;
    }
    return s;
  }

  static {
    DecimalFormatSymbols symbols = new DecimalFormatSymbols();
    symbols.setDecimalSeparator('.');
    JAVA_FORMAT.setDecimalFormatSymbols(symbols);
  }
}
