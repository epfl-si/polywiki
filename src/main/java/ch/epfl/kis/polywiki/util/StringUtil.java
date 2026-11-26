/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.util;

import java.security.SecureRandom;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * String manipulation and charset-restricted filtering.
 *
 * The alphanumeric/alpha/numeric/email/url(...) family is the backbone of
 * query-parameter sanitising in this webapp: characters outside
 * [letterOrDigit + additionalChars] are dropped, the result is trimmed.
 *
 * Phase 0 of the Appilis ejection: faithful port of
 * com.appilis.core.util.StringUtil (binary-only libs/appilis-latest.jar),
 * API-identical so call sites can be migrated mechanically. The only change
 * is getDomainFromEmail(String), which upstream is an instance method on a
 * final class with a private constructor (i.e. dead code); it is static here.
 */
public class StringUtil {

  private static final SecureRandom _secureRandom = new SecureRandom();

  public static final Pattern URL_PATTERN =
      Pattern.compile("[^=>'\"](?i)(((http://)|(https://))[^\\s]*(?:\\b))");
  public static final char[] VOWELS = new char[] { 'a', 'e', 'i', 'o', 'u', 'y' };
  public static final char[] CONSONANTS =
      new char[] { 'a', 'b', 'c', 'd', 'f', 'g', 'h', 'j', 'k', 'l', 'm', 'n', 'p', 'q', 'r', 's', 't', 'v', 'w', 'x', 'z' };
  public static final char[] UNCONFUSING_CHARS = new char[] { 'a', 'b', 'c', 'd', 'e', 'f', 'g', 'h', 'j', 'k', 'm', 'n',
      'p', 'q', 'r', 's', 't', 'u', 'v', 'w', 'x', 'y', 'z', '2', '3', '4', '6', '7', '8', '9' };
  public static final char[] RANDOM_STRING_CHARS = new char[] { 'a', 'b', 'c', 'd', 'e', 'f', 'g', 'h', 'i', 'j', 'k',
      'l', 'm', 'n', 'o', 'p', 'q', 'r', 's', 't', 'u', 'v', 'w', 'x', 'y', 'z', 'A', 'B', 'C', 'D', 'E', 'F', 'G', 'H',
      'I', 'J', 'K', 'L', 'M', 'N', 'O', 'P', 'Q', 'R', 'S', 'T', 'U', 'V', 'W', 'X', 'Y', 'Z', '0', '1', '2', '3', '4',
      '5', '6', '7', '8', '9' };

  private StringUtil() {
  }

  public static String removeChars(String subject, String chars) {
    if (subject == null) {
      return null;
    }
    if (chars == null) {
      return subject;
    }
    StringBuilder result = new StringBuilder();
    for (char c : subject.toCharArray()) {
      if (ArrayUtil.contains(c, chars.toCharArray())) {
        continue;
      }
      result.append(c);
    }
    return result.toString();
  }

  public static String removeLineBreaks(String subject) {
    if (subject == null) {
      return null;
    }
    char[] chars = subject.toCharArray();
    StringBuilder result = new StringBuilder();
    for (char c : chars) {
      if ('\n' == c || '\r' == c) {
        continue;
      }
      result.append(c);
    }
    return result.toString();
  }

  public static String trimEveryLine(String string, boolean removeBlankLines) {
    StringBuilder builder = new StringBuilder();
    for (String line : string.split("\n")) {
      String trimmed = line.trim();
      if (removeBlankLines && "".equals(trimmed)) {
        continue;
      }
      builder.append(trimmed).append("\n");
    }
    return builder.toString().trim();
  }

  public static String trimIfNotNull(String data) {
    if (data == null) {
      return null;
    }
    return data.trim();
  }

  public static char lastChar(String subject) {
    return subject.substring(subject.length() - 1).charAt(0);
  }

  public static char nextToLastChar(String subject) {
    return subject.substring(subject.length() - 2).charAt(0);
  }

  public static String removeLastChar(String subject) {
    if (subject == null || subject.length() == 0) {
      return subject;
    }
    return subject.substring(0, subject.length() - 1);
  }

  public static String removeLastChar(String subject, char toRemove) {
    if (subject == null || subject.length() == 0) {
      return subject;
    }
    int length = subject.length();
    if (subject.charAt(length - 1) == toRemove) {
      return subject.substring(0, length - 1);
    }
    return subject;
  }

  public static String upperCaseFirstChar(String subject) {
    if (subject == null || subject.length() == 0) {
      return subject;
    }
    return Character.toUpperCase(subject.charAt(0)) + subject.substring(1);
  }

  public static String lowerCaseFirstChar(String subject) {
    return Character.toLowerCase(subject.charAt(0)) + subject.substring(1);
  }

  public static String replaceFirst(String search, String replace, String subject) {
    if (subject == null) {
      return null;
    }
    int index = subject.indexOf(search);
    if (index > -1) {
      return new StringBuilder(subject).replace(index, index + search.length(), replace).toString();
    }
    return subject;
  }

  public static String keepCharacters(char[] characters, String subject) {
    char[] subjectArray = subject.toCharArray();
    StringBuilder result = new StringBuilder();
    for (char c : subjectArray) {
      if (!ArrayUtil.contains(c, characters) || result.indexOf(String.valueOf(c)) != -1) {
        continue;
      }
      result.append(c);
    }
    return result.toString();
  }

  public static String replaceNonIsoCharacters(String string) {
    string = string.replace("\u2018", "'");
    string = string.replace("\u2019", "'");
    string = string.replace("\u201c", "\"");
    string = string.replace("\u201d", "\"");
    string = string.replace("\u2013", "-");
    string = string.replace("\u2014", "-");
    string = string.replace("\u0153", "oe");
    string = string.replace("\u2026", "...");
    return string;
  }

  public static String stripInvalidXmlCharacters(String string) {
    StringBuilder result = new StringBuilder();
    for (int i = 0; i < string.length(); ++i) {
      char currentChar = string.charAt(i);
      // XML 1.0 valid chars: tab, LF, CR, 0x20-0xD7FF, 0xE000-0xFFFD. The
      // supplementary-plane range (0x10000-0x10FFFF) of the upstream check is
      // vacuously true for a UTF-16 code unit (char <= 0xFFFF) and is omitted.
      if (!(currentChar == '\t' || currentChar == '\n' || currentChar == '\r'
          || currentChar >= ' ' && currentChar <= '\ud7ff'
          || currentChar >= '\ue000' && currentChar <= '\ufffd')) {
        continue;
      }
      result.append(currentChar);
    }
    return result.toString();
  }

  public static String clean(String string) {
    if (string == null) {
      return null;
    }
    string = StringUtil.replaceNonIsoCharacters(string);
    string = StringUtil.stripInvalidXmlCharacters(string);
    string = string.trim();
    return string;
  }

  public static String removeHtmlTags(String subject) {
    if (subject == null) {
      return null;
    }
    int length = subject.length();
    StringBuilder result = new StringBuilder(length);
    for (int i = 0; i < length; ++i) {
      char current = subject.charAt(i);
      if (current == '<' || current == '>') {
        continue;
      }
      result.append(current);
    }
    return result.toString();
  }

  public static int countChar(String string, char c) {
    int count = 0;
    for (char d : string.toCharArray()) {
      if (d == c) {
        ++count;
      }
    }
    return count;
  }

  public static int countDigit(String string) {
    int count = 0;
    for (char c : string.toCharArray()) {
      if (Character.isDigit(c)) {
        ++count;
      }
    }
    return count;
  }

  public static String escapeDoubleQuote(String subject) {
    return subject.replaceAll("\"", "&quot;");
  }

  public static String highlight(String subject, String query, String highlightPrefix, String highlightSuffix) {
    query = query.replaceAll("\\\\E", "E");
    query = StringUtil.removeDuplicateWhitespace(query);
    String[] words = query.split(" ");
    StringBuilder regex = new StringBuilder("(?i)(");
    for (int i = 0; i < words.length; ++i) {
      String word = words[i];
      regex.append("\\Q").append(word).append("\\E\\b");
      if (i + 1 == words.length) {
        continue;
      }
      regex.append("|");
    }
    regex.append(")");
    Pattern pattern = Pattern.compile(regex.toString());
    Matcher matcher = pattern.matcher(subject);
    StringBuffer result = new StringBuffer();
    while (matcher.find()) {
      String key = matcher.group();
      matcher.appendReplacement(result, highlightPrefix + key + highlightSuffix);
    }
    matcher.appendTail(result);
    return result.toString();
  }

  public static String randomDigitString(int length) {
    StringBuilder result = new StringBuilder(length);
    for (int i = 0; i < length; ++i) {
      result.append(_secureRandom.nextInt(10));
    }
    return result.toString();
  }

  public static String randomAlphaString(int length) {
    StringBuilder result = new StringBuilder(length);
    for (int i = 0; i < length; ++i) {
      char c = 'a';
      c = (char) (c + _secureRandom.nextInt(26));
      result.append(c);
    }
    return result.toString();
  }

  public static String randomEmail() {
    return (StringUtil.randomString(8) + "@" + StringUtil.randomString(12) + "." + StringUtil.randomAlphaString(3))
        .toLowerCase();
  }

  public static String randomString(int length) {
    StringBuilder result = new StringBuilder(length);
    for (int i = 0; i < length; ++i) {
      int next = _secureRandom.nextInt(RANDOM_STRING_CHARS.length);
      result.append(RANDOM_STRING_CHARS[next]);
    }
    return result.toString();
  }

  public static String randomPronounceableString(int length) {
    StringBuilder result = new StringBuilder(length);
    for (int i = 0; i < length; ++i) {
      char c = i % 2 == 0 ? CONSONANTS[_secureRandom.nextInt(CONSONANTS.length)] : VOWELS[_secureRandom.nextInt(VOWELS.length)];
      result.append(c);
    }
    return result.toString();
  }

  public static String randomUnconfusingString(int length) {
    StringBuilder result = new StringBuilder(length);
    for (int i = 0; i < length; ++i) {
      int next = _secureRandom.nextInt(UNCONFUSING_CHARS.length);
      result.append(UNCONFUSING_CHARS[next]);
    }
    return result.toString();
  }

  public static String removeSuccessiveExtraNewLines(String string, int limit) {
    if (string == null) {
      return null;
    }
    StringBuilder result = new StringBuilder();
    int length = string.length();
    char current = '\u0000';
    int previous = 0;
    int successive = 0;
    for (int i = 0; i < length; ++i) {
      current = string.charAt(i);
      if (!(current != '\n' && current != '\r' || previous != 10 && previous != 13)) {
        ++successive;
      }
      if (successive >= limit) {
        if (current != '\n' && current != '\r') {
          successive = 0;
          result.append(current);
        }
      }
      else {
        result.append(current);
      }
      previous = current;
    }
    return result.toString();
  }

  public static String removeWhitespace(String subject) {
    int length = subject.length();
    StringBuilder result = new StringBuilder(length);
    for (int i = 0; i < length; ++i) {
      char currentChar = subject.charAt(i);
      if (currentChar == ' ') {
        continue;
      }
      result.append(currentChar);
    }
    return result.toString();
  }

  public static String email(String subject) {
    return StringUtil.alphanumeric(subject, "@.-_");
  }

  public static String phone(String subject) {
    subject = subject.trim();
    boolean startsWithPlus = false;
    if (subject.startsWith("+")) {
      startsWithPlus = true;
    }
    StringBuilder result = new StringBuilder();
    for (char c : subject.toCharArray()) {
      if (Character.isDigit(c)) {
        result.append(c);
        continue;
      }
      result.append(' ');
    }
    String phone = result.toString();
    phone = StringUtil.removeDuplicateWhitespace(phone);
    if (startsWithPlus) {
      return "+" + phone;
    }
    return phone;
  }

  public static String url(String url) {
    return StringUtil.alphanumeric(url, ":/?%&=_-.");
  }

  public static String alpha(String subject) {
    return StringUtil.alpha(subject, null);
  }

  public static String alpha(String subject, String additionalChars) {
    if (subject == null) {
      return null;
    }
    char[] characters = null;
    if (additionalChars != null && additionalChars.length() > 0) {
      characters = additionalChars.toCharArray();
    }
    int length = subject.length();
    StringBuilder result = new StringBuilder(length);
    for (int i = 0; i < length; ++i) {
      char currentChar = subject.charAt(i);
      if (Character.isLetter(currentChar)) {
        result.append(currentChar);
        continue;
      }
      if (characters == null || !ArrayUtil.contains(currentChar, characters)) {
        continue;
      }
      result.append(currentChar);
    }
    return result.toString().trim();
  }

  public static String alpha(String subject, String additionalChars, int maxLength) {
    if (subject == null) {
      return null;
    }
    if (subject.length() > maxLength) {
      subject = subject.substring(0, maxLength);
    }
    return StringUtil.alpha(subject, additionalChars);
  }

  public static String alphanumeric(String subject, String additionalChars, int maxLength) {
    if (subject == null) {
      return null;
    }
    if (subject.length() > maxLength) {
      subject = subject.substring(0, maxLength);
    }
    return StringUtil.alphanumeric(subject, additionalChars);
  }

  public static String alphanumeric(String subject, String additionalChars) {
    if (subject == null) {
      return null;
    }
    char[] characters = null;
    if (additionalChars != null) {
      characters = additionalChars.toCharArray();
    }
    int length = subject.length();
    StringBuilder result = new StringBuilder(length);
    for (int i = 0; i < length; ++i) {
      char currentChar = subject.charAt(i);
      if (Character.isLetterOrDigit(currentChar)) {
        result.append(currentChar);
        continue;
      }
      if (characters == null || !ArrayUtil.contains(currentChar, characters)) {
        continue;
      }
      result.append(currentChar);
    }
    return result.toString().trim();
  }

  public static String numeric(String subject, String additionalChars) {
    if (subject == null) {
      return null;
    }
    char[] characters = null;
    if (additionalChars != null) {
      characters = additionalChars.toCharArray();
    }
    int length = subject.length();
    StringBuilder result = new StringBuilder(length);
    for (int i = 0; i < length; ++i) {
      char currentChar = subject.charAt(i);
      if (Character.isDigit(currentChar)) {
        result.append(currentChar);
        continue;
      }
      if (characters == null || !ArrayUtil.contains(currentChar, characters)) {
        continue;
      }
      result.append(currentChar);
    }
    return result.toString().trim();
  }

  public static String removeDuplicateWhitespace(String subject) {
    if (subject == null) {
      return null;
    }
    return StringUtil.removeDuplicates(subject.trim(), ' ');
  }

  public static String removeDuplicates(String subject, char duplicate) {
    if (subject == null) {
      return null;
    }
    int length = subject.length();
    if (length == 0) {
      return subject;
    }
    StringBuilder result = new StringBuilder(length);
    char lastChar = subject.charAt(0);
    for (int i = 0; i < length; ++i) {
      char currentChar = subject.charAt(i);
      if (i == 0) {
        result.append(currentChar);
        continue;
      }
      if (currentChar != duplicate) {
        lastChar = currentChar;
        result.append(currentChar);
        continue;
      }
      if (currentChar != lastChar) {
        result.append(currentChar);
      }
      lastChar = currentChar;
    }
    return result.toString();
  }

  public static String newLineToBr(String data) {
    if (data == null) {
      return null;
    }
    StringBuilder result = new StringBuilder();
    int length = data.length();
    for (int i = 0; i < length; ++i) {
      char currentChar = data.charAt(i);
      if (currentChar == '\n') {
        result.append("<br/>");
        continue;
      }
      result.append(currentChar);
    }
    return result.toString();
  }

  public static String truncate(String string, int length) {
    if (string.length() > length) {
      string = string.substring(0, length);
      string = string.indexOf(' ') != -1 ? string.substring(0, string.lastIndexOf(' ')) + "..." : string + "...";
    }
    return string;
  }

  public static String getDomainFromEmail(String email) {
    if (!Check.isEmail(email)) {
      throw new IllegalArgumentException("The email '" + email + "' has a wrong syntax");
    }
    return email.substring(email.lastIndexOf('@') + 1);
  }

  public static String escapeUrls(String string) {
    Matcher matcher = URL_PATTERN.matcher(string);
    StringBuffer result = new StringBuffer();
    while (matcher.find()) {
      String key = matcher.group();
      char first = key.charAt(0);
      if (first != 'h') {
        key = key.substring(1);
        matcher.appendReplacement(result, first + "<a href=\"" + key + "\">" + key + "</a>");
        continue;
      }
      matcher.appendReplacement(result, "<a href=\"" + key + "\">" + key + "</a>");
    }
    matcher.appendTail(result);
    return result.toString();
  }

  public static String removeTagsAndQuotations(String string) {
    if (string == null) {
      return null;
    }
    int length = string.length();
    StringBuilder result = new StringBuilder(length);
    for (int i = 0; i < length; ++i) {
      char current = string.charAt(i);
      if (current == '<' || current == '>' || current == '\"' || current == '\'') {
        continue;
      }
      result.append(current);
    }
    return result.toString();
  }

  public static String[] removeTagsAndQuotations(String[] strings) {
    if (strings == null) {
      return null;
    }
    for (int i = 0; i < strings.length; ++i) {
      strings[i] = StringUtil.removeTagsAndQuotations(strings[i]);
    }
    return strings;
  }
}
