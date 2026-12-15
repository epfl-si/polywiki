/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.util;

import ch.epfl.kis.polywiki.model.Comment;
import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.model.file.*;
import ch.epfl.kis.polywiki.system.mvc.controller.*;
import ch.epfl.kis.polywiki.system.*;
import ch.epfl.kis.polywiki.util.*;
import org.apache.commons.lang3.*;
import org.jsoup.*;
import org.jsoup.nodes.*;

import jakarta.servlet.jsp.*;
import java.io.*;
import java.text.*;
import java.util.*;

/**
 * Formater contains the method used to format the different data of the
 * application.
 */
public class Formatter
{
  /**
   * Private constructor, use only static methods.
   */
  private Formatter()
  {
  }

  /**
   * Returns the formatted publication date for the given comment, using the
   * long format (e.g. "le jeudi 12 mars a 10:50").
   *
   * @param comment the comment for which you want to format the publication date.
   * @param locale the locale used to determine the format.
   * @return the formatted publication date for the given comment, using the
   *         long format (e.g. "le jeudi 12 mars a 10:50").
   */
  public static String formatCommentPublicationDateLong(Comment comment, Locale locale)
  {
    String pattern = Message.get("comment.publicationDate.format.long", locale);

    SimpleDateFormat format = new SimpleDateFormat(pattern, locale);

    return format.format(comment.getCreated());
  }

  /**
   * Formats the time of the given Date.
   *
   * @param date the Date.
   * @param locale the Locale.
   * @return the time of the given Date formated.
   */
  public static String formatTime(Date date, Locale locale)
  {
    String pattern = Message.get("time.format", locale);

    SimpleDateFormat format = new SimpleDateFormat(pattern, locale);

    return format.format(date);
  }

  /**
   * Formats the given page date.
   *
   * @param context the PageContext.
   * @param attribute the request attribute holding the date.
   * @return the page creation date formated.
   */
  public static String formatPageDate(PageContext context, String attribute)
  {
    Locale locale = Controller.getLocale(context);

    String pattern = Message.get("page.created.format", locale);

    Date date = ((Page) context.findAttribute(attribute)).getCreated();

    SimpleDateFormat format = new SimpleDateFormat(pattern, locale);

    return format.format(date);
  }

  /**
   * Formats the given page date and xml escape the result.
   *
   * @param context the PageContext.
   * @param attribute the request attribute holding the date.
   * @return the page creation date formated and xml escaped.
   */
  public static String formatPageDateEscaped(PageContext context, String attribute)
  {
    return StringEscapeUtils.escapeXml10(formatPageDate(context, attribute));
  }

  /**
   * Formats the given page date.
   *
   * @param context the PageContext.
   * @return the page creation date formated.
   */
  public static String fileDate(PageContext context)
  {
    Locale locale = Controller.getLocale(context);

    String pattern = Message.get("file.created.format", locale);

    AppFile file = ((AppFile) context.findAttribute("file"));

    if (file == null)
    {
      return "";
    }

    SimpleDateFormat format = new SimpleDateFormat(pattern, locale);

    return format.format(file.getLastModified());
  }

  /**
   * Formats the given file size.
   *
   * @param context the PageContext.
   * @return the formated file size.
   */
  public static String fileSize(PageContext context)
  {
    Locale locale = Controller.getLocale(context);

    AppFile file = ((AppFile) context.findAttribute("file"));

    return formatFileSize(file.getSize(), locale);
  }

  /**
   * Formats the given file size.
   *
   * @param size the file size.
   * @param locale the locale.
   * @return the formated file size.
   */
  public static String formatFileSize(long size, Locale locale)
  {
    if (size < 0)
    {
      return "";
    }

    // do we have KB, MB, GB, TB?
    int scale = (int) (Math.log(size) / Math.log(1024));

    double result = size / (Math.pow(1024, scale));

    // The bundle pattern spells the separators literally (file.size.format =
    // "#.#" → dot decimal in pattern syntax), so the DecimalFormat symbols
    // must not re-localize them to the JVM default locale: a fr_CH server
    // would otherwise render "1,4 Ko" where every bundle and the test suite
    // say "1.4 Ko". Locale-stable decimals; only the scale word (Ko/Mo/…)
    // and the pattern come from the message lookup.
    DecimalFormat format = new DecimalFormat(Message.get("file.size.format", locale),
        DecimalFormatSymbols.getInstance(Locale.ROOT));

    return format.format(result) + " " + Message.get("file.size.scale." + scale, locale);
  }

  /**
   * Formats the given page content for search results by removing the html tags, truncating
   * the content, etc.
   *
   * @param pageContext the PageContext.
   */
  public static void printPageListing(PageContext pageContext) throws IOException
  {
    Page page = (Page) pageContext.findAttribute("page");

    JspWriter out = pageContext.getOut();

    String query = pageContext.findAttribute("q").toString();

    out.print("<a href=\"" + page.getAbsoluteUrl() + "\">");
    out.print(StringUtil.highlight(page.getTitle(), query, "<strong>", "</strong>"));
    out.print("</a><br/>");

    Document doc = Jsoup.parse(page.getContent());

    String content = doc.text();

    content = content.replace("&nbsp;", " ");

    int length = content.length();

    if (length > 200)
    {
      content = content.substring(0, 200);
      content = content.substring(0, content.lastIndexOf(' '));
      content += "...";
    }

    length = content.length();

    // separate the content in half if it's too long
    if (length > 100 && content.lastIndexOf(' ') != -1)
    {
      String firstHalf = content.substring(0, (length + 15) / 2);

      firstHalf = content.substring(0, firstHalf.lastIndexOf(' '));

      String secondHalf = content.substring(firstHalf.length()).trim();

      content = firstHalf + "<br/>" + secondHalf;
    }

    content = StringUtil.highlight(content, query, "<strong>", "</strong>");

    out.print(content);

    out.print("<br/>\n");
    out.print("<span style=\"color:#008000\">" + page.getAbsoluteUrl() + "</span>\n");
    out.print("<br/><br/>\n");
  }
}