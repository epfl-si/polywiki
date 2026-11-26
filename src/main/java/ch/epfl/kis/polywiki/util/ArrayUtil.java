/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.util;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;

/**
 * Array helpers.
 *
 * Phase 0 of the Appilis ejection: faithful port of
 * com.appilis.core.util.ArrayUtil (binary-only libs/appilis-latest.jar),
 * API-identical so call sites can be migrated mechanically.
 */
public class ArrayUtil {

  private static final SecureRandom _secureRandom = new SecureRandom();

  private ArrayUtil() {
  }

  public static int smallest(int[] array) {
    int[] copy = new int[array.length];
    System.arraycopy(array, 0, copy, 0, array.length);
    Arrays.sort(copy);
    return copy[0];
  }

  public static int biggest(int[] array) {
    int[] copy = new int[array.length];
    System.arraycopy(array, 0, copy, 0, array.length);
    Arrays.sort(copy);
    return copy[copy.length - 1];
  }

  public static String[] mergeStringArrays(String[] array1, String[] array2) {
    LinkedHashSet<String> set = new LinkedHashSet<String>(array1.length);
    Collections.addAll(set, array1);
    Collections.addAll(set, array2);
    return set.toArray(new String[set.size()]);
  }

  public static boolean contains(Object object, Object[] array) {
    if (object == null) {
      return false;
    }
    for (Object element : array) {
      if (object.equals(element)) {
        return true;
      }
    }
    return false;
  }

  public static boolean contains(int value, int[] array) {
    for (int element : array) {
      if (element == value) {
        return true;
      }
    }
    return false;
  }

  public static boolean contains(char value, char[] array) {
    for (char element : array) {
      if (element == value) {
        return true;
      }
    }
    return false;
  }

  public static int[] stringToIntArray(String string, String delimiter) {
    String[] data = string.split(delimiter);
    return ArrayUtil.toIntArray(data);
  }

  public static String arrayToString(int[] array, String delimiter) {
    String[] stringArray = ArrayUtil.toStringArray(array);
    return ArrayUtil.arrayToString(stringArray, delimiter, null, null);
  }

  public static String arrayToString(String[] array, String delimiter) {
    return ArrayUtil.arrayToString(array, delimiter, null, null);
  }

  public static String debug(String[] array) {
    StringBuilder result = new StringBuilder();
    if (array == null) {
      return null;
    }
    int i = 0;
    for (String s : array) {
      result.append(i).append(" = ").append(s);
      result.append("\n");
      ++i;
    }
    return StringUtil.removeLastChar(result.toString());
  }

  public static String arrayToString(String[] array, String delimiter, String prefix, String suffix) {
    if (array == null) {
      return null;
    }
    StringBuilder builder = new StringBuilder(128);
    if (prefix != null) {
      builder.append(prefix);
    }
    builder.append(array[0]);
    if (suffix != null) {
      builder.append(suffix);
    }
    for (int i = 1; i < array.length; ++i) {
      builder.append(delimiter);
      if (prefix != null) {
        builder.append(prefix);
      }
      builder.append(array[i]);
      if (suffix == null) {
        continue;
      }
      builder.append(suffix);
    }
    return builder.toString();
  }

  public static String[] add(String value, String[] source) {
    String[] destination = new String[source.length + 1];
    System.arraycopy(source, 0, destination, 0, source.length);
    destination[destination.length - 1] = value;
    return destination;
  }

  public static String[] removeFromArray(String[] subject, String[] remove) {
    ArrayList<String> result = new ArrayList<String>();
    for (String element : subject) {
      if (ArrayUtil.contains(element, remove)) {
        continue;
      }
      result.add(element);
    }
    return result.toArray(new String[result.size()]);
  }

  public static int[] removeFromArray(int[] array, int remove) {
    ArrayList<Integer> clean = new ArrayList<Integer>();
    for (int element : array) {
      if (element == remove) {
        continue;
      }
      clean.add(element);
    }
    int[] result = new int[clean.size()];
    for (int i = 0; i < clean.size(); ++i) {
      result[i] = clean.get(i);
    }
    return result;
  }

  public static int[] shuffle(int[] array) {
    for (int i = 0; i < array.length; ++i) {
      int position = _secureRandom.nextInt(array.length);
      int temp = array[i];
      array[i] = array[position];
      array[position] = temp;
    }
    return array;
  }

  public static char[] shuffle(char[] array) {
    for (int i = 0; i < array.length; ++i) {
      int position = _secureRandom.nextInt(array.length);
      char temp = array[i];
      array[i] = array[position];
      array[position] = temp;
    }
    return array;
  }

  public static String[] shuffle(String[] array) {
    for (int i = 0; i < array.length; ++i) {
      int position = _secureRandom.nextInt(array.length);
      String temp = array[i];
      array[i] = array[position];
      array[position] = temp;
    }
    return array;
  }

  public static String[] toStringArray(char[] chars) {
    String[] result = new String[chars.length];
    for (int i = 0; i < chars.length; ++i) {
      result[i] = String.valueOf(chars[i]);
    }
    return result;
  }

  public static String[] toStringArray(int[] ints) {
    String[] result = new String[ints.length];
    for (int i = 0; i < ints.length; ++i) {
      result[i] = String.valueOf(ints[i]);
    }
    return result;
  }

  public static int indexOf(String[] array, String string) {
    for (int i = 0; i < array.length; ++i) {
      if (array[i].equals(string)) {
        return i;
      }
    }
    return -1;
  }

  public static String[] shuffleCopy(String[] array) {
    String[] copy = new String[array.length];
    System.arraycopy(array, 0, copy, 0, array.length);
    return ArrayUtil.shuffle(copy);
  }

  public static void reverse(String[] array) {
    int size = array.length;
    for (int i = 0; i < size / 2; ++i) {
      String temp = array[i];
      array[i] = array[size - 1 - i];
      array[size - 1 - i] = temp;
    }
  }

  public static int sum(int[] array) {
    int sum = 0;
    for (int i : array) {
      sum += i;
    }
    return sum;
  }

  public static void reverse(int[] array) {
    int size = array.length;
    for (int i = 0; i < size / 2; ++i) {
      int temp = array[i];
      array[i] = array[size - 1 - i];
      array[size - 1 - i] = temp;
    }
  }

  public static String toString(int[] array, String delimiter) {
    StringBuilder result = new StringBuilder();
    int i = 0;
    for (int s : array) {
      result.append(s);
      if (i < array.length - 1) {
        result.append(delimiter);
      }
      ++i;
    }
    return result.toString();
  }

  public static String toString(String[] array, String delimiter) {
    StringBuilder result = new StringBuilder();
    int i = 0;
    for (String s : array) {
      result.append(s);
      if (i < array.length - 1) {
        result.append(delimiter);
      }
      ++i;
    }
    return result.toString();
  }

  public static int[] toIntArray(String[] array) {
    int[] result = new int[array.length];
    for (int i = 0; i < result.length; ++i) {
      result[i] = Integer.parseInt(array[i]);
    }
    return result;
  }

  public static int[] toIntArray(List<Integer> list) {
    int[] array = new int[list.size()];
    for (int i = 0; i < array.length; ++i) {
      array[i] = list.get(i);
    }
    return array;
  }
}
