/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.util;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * String predicates and format checks.
 *
 * Phase 0 of the Appilis ejection: faithful port of
 * com.appilis.core.util.Check (binary-only libs/appilis-latest.jar),
 * API-identical so call sites can be migrated mechanically.
 */
public class Check {

  // guarded with synchronizedMap: written from isValidEmailDomain() on request
  // threads (the upstream uses a bare HashMap; same semantics, race-free)
  private static final Map<String, String> _validDomainCache =
      Collections.synchronizedMap(new HashMap<String, String>());

  private static final String EMAIL_REGEXP =
      "^([a-zA-Z0-9_\\-])+(\\.([a-zA-Z0-9_\\-])+)*@((\\[(((([0-1])?([0-9])?[0-9])|(2[0-4][0-9])|(2[0-5][0-5])))\\.(((([0-1])?([0-9])?[0-9])|(2[0-4][0-9])|(2[0-5][0-5])))\\.(((([0-1])?([0-9])?[0-9])|(2[0-4][0-9])|(2[0-5][0-5])))\\.(((([0-1])?([0-9])?[0-9])|(2[0-4][0-9])|(2[0-5][0-5]))\\]))|((([a-zA-Z0-9])+(([\\-])+([a-zA-Z0-9])+)*\\.)+([a-zA-Z])+(([\\-])+([a-zA-Z0-9])+)*))$";
  private static final String PHONE_REGEXP = "[\\d\\.-/+ ]*";
  private static final String URL_REGEXP = "^(https?)://[-a-zA-Z0-9+&@#/%?=~_|!:,.;]*[-a-zA-Z0-9+&@#/%=~_|]";
  private static final String HOSTNAME_REGEXP =
      "^(([a-zA-Z]|[a-zA-Z][a-zA-Z0-9\\-]*[a-zA-Z0-9])\\.)*([A-Za-z]|[A-Za-z][A-Za-z0-9\\-]*[A-Za-z0-9])$";
  public static final String IP_REGEXP =
      "(25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)\\.(25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)\\.(25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)\\.(25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)";
  private static final String CONTAINS_EMAIL_REGEXP =
      ".*([a-zA-Z0-9_\\-])+(\\.([a-zA-Z0-9_\\-])+)*@((\\[(((([0-1])?([0-9])?[0-9])|(2[0-4][0-9])|(2[0-5][0-5])))\\.(((([0-1])?([0-9])?[0-9])|(2[0-4][0-9])|(2[0-5][0-5])))\\.(((([0-1])?([0-9])?[0-9])|(2[0-4][0-9])|(2[0-5][0-5])))\\.(((([0-1])?([0-9])?[0-9])|(2[0-4][0-9])|(2[0-5][0-5]))\\]))|((([a-zA-Z0-9])+(([\\-])+([a-zA-Z0-9])+)*\\.)+([a-zA-Z])+(([\\-])+([a-zA-Z0-9])+)*)).*";

  private Check() {
  }

  public static boolean containsEmail(String text) {
    return text != null && text.matches(CONTAINS_EMAIL_REGEXP);
  }

  public static boolean containsLink(String text) {
    if (text == null) {
      return false;
    }
    text = StringUtil.removeWhitespace(text).toLowerCase();
    return text.contains("www.") || text.contains("http:");
  }

  public static boolean containsDigit(String text) {
    if (text == null) {
      return false;
    }
    for (char character : text.toCharArray()) {
      if (Character.isDigit(character)) {
        return true;
      }
    }
    return false;
  }

  public static boolean containsLetter(String text) {
    if (text == null) {
      return false;
    }
    for (char character : text.toCharArray()) {
      if (Character.isLetter(character)) {
        return true;
      }
    }
    return false;
  }

  public static boolean hasTooMuchNonAlphaNumericChars(String string, int percentAllowed) {
    string = string.trim().toLowerCase();
    int length = string.length();
    int nonAlphaNum = 0;
    for (int i = 0; i < length; ++i) {
      if (Character.isLetterOrDigit(string.charAt(i))) {
        continue;
      }
      ++nonAlphaNum;
    }
    return (float) nonAlphaNum / (float) length > (float) percentAllowed / 100.0f;
  }

  public static boolean isAlpha(String string) {
    for (char c : string.toCharArray()) {
      if (Character.isLetter(c)) {
        continue;
      }
      return false;
    }
    return true;
  }

  public static boolean isNumeric(String string) {
    for (char c : string.toCharArray()) {
      if (Character.isDigit(c)) {
        continue;
      }
      return false;
    }
    return true;
  }

  public static boolean isAlphanumeric(String string) {
    for (char c : string.toCharArray()) {
      if (Character.isDigit(c) || Character.isLetter(c)) {
        continue;
      }
      return false;
    }
    return true;
  }

  public static boolean isAlphanumericAndHyphen(String string) {
    for (char c : string.toCharArray()) {
      if (Character.isDigit(c) || Character.isLetter(c) || c == '-') {
        continue;
      }
      return false;
    }
    return true;
  }

  public static boolean isInt(String string) {
    try {
      Integer.parseInt(string);
      return true;
    }
    catch (NumberFormatException ex) {
      return false;
    }
  }

  public static boolean isLong(String string) {
    try {
      Long.parseLong(string);
      return true;
    }
    catch (NumberFormatException ex) {
      return false;
    }
  }

  public static boolean startsWith(String string, String[] prefixes) {
    if (Check.isEmpty(string)) {
      return false;
    }
    for (String prefix : prefixes) {
      if (string.startsWith(prefix)) {
        return true;
      }
    }
    return false;
  }

  public static boolean startsWithLetter(String string) {
    return !Check.isEmpty(string) && Character.isLetter(string.charAt(0));
  }

  public static boolean endsWithLetter(String string) {
    return !Check.isEmpty(string) && Character.isLetter(string.charAt(string.length() - 1));
  }

  public static boolean startsWithLetterOrDigit(String string) {
    return !Check.isEmpty(string) && (Character.isLetter(string.charAt(0)) || Character.isDigit(string.charAt(0)));
  }

  public static boolean endsWithLetterOrDigit(String string) {
    return !Check.isEmpty(string)
        && (Character.isLetter(string.charAt(string.length() - 1)) || Character.isDigit(string.charAt(string.length() - 1)));
  }

  public static boolean isEmpty(String str) {
    return str == null || str.trim().length() == 0;
  }

  public static boolean hasEnoughWords(String string, int minWords) {
    if (string == null) {
      return false;
    }
    string = string.replace('\r', ' ');
    string = string.replace('\n', ' ');
    string = string.trim();
    int length = string.length();
    char currentChar = '\u0000';
    char previousChar = '\u0000';
    int numWords = 1;
    for (int i = 0; i < length; ++i) {
      currentChar = string.charAt(i);
      if (currentChar == ' ' && previousChar != ' ') {
        ++numWords;
      }
      previousChar = currentChar;
    }
    return numWords >= minWords;
  }

  public static boolean hasTooMuchNonAlphanumericChars(String string, int percentAllowed) {
    string = string.trim().toLowerCase();
    int length = string.length();
    int nonAlphaNum = 0;
    for (int i = 0; i < length; ++i) {
      if (Character.isLetterOrDigit(string.charAt(i))) {
        continue;
      }
      ++nonAlphaNum;
    }
    return (float) nonAlphaNum / (float) length > (float) percentAllowed / 100.0f;
  }

  public static boolean isInRange(int value, int rangeFrom, int rangeTo) {
    if (rangeFrom > rangeTo) {
      String message = "The 'from' parameter (in this call " + rangeFrom + ") must "
          + " be bigger than the 'to' parameter (in this call " + rangeTo + ")";
      throw new IllegalArgumentException(message);
    }
    return value >= rangeFrom && value <= rangeTo;
  }

  public static boolean isEmail(String email) {
    return email != null && email.matches(EMAIL_REGEXP);
  }

  public static boolean isIp(String ip) {
    return !Check.isEmpty(ip) && ip.matches(IP_REGEXP);
  }

  public static boolean isPhone(String string) {
    return string != null && string.matches(PHONE_REGEXP);
  }

  public static boolean isUrl(String string) {
    return string != null && string.matches(URL_REGEXP);
  }

  public static boolean isHostname(String string) {
    return string != null && string.matches(HOSTNAME_REGEXP);
  }

  public static boolean isValidEmailDomain(String email) {
    if (!Check.isEmail(email)) {
      throw new IllegalArgumentException("The email '" + email + "' has a wrong syntax");
    }
    String domain = email.substring(email.lastIndexOf('@') + 1);
    if (_validDomainCache.get(domain) != null) {
      return true;
    }
    try {
      InetAddress.getByName(domain);
      _validDomainCache.put(domain, domain);
      return true;
    }
    catch (UnknownHostException e) {
      return false;
    }
  }

  public static boolean hasTooMuchCaps(String string, float percentAllowed) {
    int length;
    string = string.trim();
    int checkedLength = length = string.length();
    int numCaps = 0;
    for (int i = 0; i < length; ++i) {
      char c = string.charAt(i);
      if (c == ' ') {
        --checkedLength;
        continue;
      }
      if (c < 'A' || c > 'Z') {
        continue;
      }
      ++numCaps;
    }
    return (float) numCaps / (float) checkedLength > percentAllowed / 100.0f;
  }

  public static boolean hasValidLengthMultiple(String str, int number) {
    return str.length() % number <= 0;
  }
}
