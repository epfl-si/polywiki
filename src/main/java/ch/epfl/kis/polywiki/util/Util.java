/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.util;

import ch.epfl.kis.polywiki.util.*;
import org.owasp.validator.html.*;
import org.slf4j.*;

/**
 * Util.
 */
public class Util
{
  // antisamy is thread safe, see https://lists.owasp.org/pipermail/owasp-antisamy/2009-October/000278.html
  private static final AntiSamy ANTI_SAMY = new AntiSamy();
  private static final Policy ANTISAMY_POLICY_EBAY;
  private static final Policy ANTISAMY_POLICY_BARE;

  static
  {
    try
    {
      ANTISAMY_POLICY_EBAY = Policy.getInstance(Util.class.getResource("/antisamy-ebay-1.4.1.xml").getPath());
      ANTISAMY_POLICY_BARE = Policy.getInstance(Util.class.getResource("/antisamy-bare.xml").getPath());
    }
    catch (PolicyException e)
    {
      throw new RuntimeException(e);
    }
  }

  /**
   * Private constructor, use static methods instead.
   */
  private Util()
  {
  }

  /**
   * Cleans the given html.
   *
   * @param html the html to clean.
   * @return the cleaned html.
   */
  public static String cleanHtml(String html)
  {
    try
    {
      CleanResults cleanResults = ANTI_SAMY.scan(html, ANTISAMY_POLICY_BARE);

      String clean = cleanResults.getCleanHTML().trim();

      clean = clean.replace("<br>", "<br/>");

      clean = replaceTag(clean, "h1", "h2");
      clean = replaceTag(clean, "b", "strong");
      clean = replaceTag(clean, "i", "em");

      return clean;
    }
    catch (Exception e)
    {
      throw new RuntimeException(e);
    }
  }

  /**
   * Replace the given old tag by the new tag.
   *
   * @param subject the subject.
   * @param oldTag the old tag, e.g. "b"
   * @param newTag the new tag, e.g. "strong"
   * @return the String with replacement done.
   */
  private static String replaceTag(String subject, String oldTag, String newTag)
  {
    subject = subject.replace("<" + oldTag + ">", "<" + newTag + ">");

    return subject.replace("</" + oldTag + ">", "</" + newTag + ">");
  }

  /**
   * Cleans the given String, removing illegal ISO-8859-1 characters like curly quotes and &oelig;, invalid XML characters, and finally trims the String.
   *
   * @param string the String to clean.
   * @return the cleaned String.
   */
  public static String clean(String string)
  {
    if (string == null)
    {
      return null;
    }

    // IMPORTANT : this should be adapted if the system is migrated to UTF-8
    string = string.replace("\u0091", "'");
    string = string.replace("\u0092", "'");
    string = string.replace("\u0093", "\"");
    string = string.replace("\u0094", "\"");
    string = string.replace("\u009C", "oe");

    string = StringUtil.stripInvalidXmlCharacters(string);
    string = string.trim();

    return string;
  }

  /**
   * Removes the <script> tag from the given string.
   *
   * @param string the string.
   * @return a new String with the <script> tag removed.
   */
  public static String removeScriptTag(String string)
  {
    if (string == null)
    {
      return null;
    }

    return string.replaceAll("(?i)<[ ]*(script).*>", "");
  }

  /**
   * Removes all the potential XSS of the given String.
   *
   * @param string the string.
   * @return a new String with the potential XSS removed.
   */
  public static String removeXss(String string)
  {
    if (string == null)
    {
      return null;
    }

    try
    {
      CleanResults cleanResults = ANTI_SAMY.scan(string, ANTISAMY_POLICY_EBAY);

      return cleanResults.getCleanHTML().trim();
    }
    catch (Exception e)
    {
      throw new RuntimeException(e);
    }
  }
}