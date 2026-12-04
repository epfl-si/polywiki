/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.service;

import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.util.*;
import ch.epfl.kis.polywiki.system.*;
import com.github.difflib.DiffUtils;
import com.github.difflib.patch.AbstractDelta;
import com.github.difflib.patch.Chunk;
import com.github.difflib.patch.DeltaType;
import com.github.difflib.patch.Patch;
import org.apache.commons.lang3.StringEscapeUtils;

import java.util.*;

/**
 * This is the JSPWiki 'traditional' diff.
 *
 * @author Janne Jalkanen
 * @author Erik Bunn
 * @author <a href="mailto:hps@intermeta.de">Henning P. Schmiedehausen</a>
 */

public class DiffService
{
  private static final String CSS_DIFF_ADDED = "<tr><td bgcolor=\"#CCFFCC\">";
  private static final String CSS_DIFF_REMOVED = "<tr><td bgcolor=\"#FFCCCC\">";
  private static final String CSS_DIFF_UNCHANGED = "<tr><td>";
  private static final String CSS_DIFF_CLOSE = "</td></tr>\n";

  /**
   * Makes the html diff between the two given PageArchives.
   *
   * @param archive1 the first PageArchive.
   * @param archive2 the second PageArchive.
   * @param locale the Locale.
   * @return the html diff between the two given PageArchives.
   */
  public String makeDiffHtml(PageArchive archive1, PageArchive archive2, Locale locale)
  {
    // cleaning the HTML first is usefull to get ride of all the unwanted tags that are on several lines, like style
    String content1 = Util.cleanHtml(archive1.getContent());
    String content2 = Util.cleanHtml(archive2.getContent());

    content1 = content1.replaceAll("<.*?>", " ");
    content2 = content2.replaceAll("<.*?>", " ");

    content1 = StringEscapeUtils.unescapeHtml4(content1);
    content2 = StringEscapeUtils.unescapeHtml4(content2);

    content1 = StringUtil.removeDuplicateWhitespace(content1);
    content2 = StringUtil.removeDuplicateWhitespace(content2);

    content1 = StringUtil.trimEveryLine(content1, true);
    content2 = StringUtil.trimEveryLine(content2, true);

    List<String> first = toLines(content1);
    List<String> second = toLines(content2);

    StringBuffer buffer = new StringBuffer();

    Patch<String> patch = DiffUtils.diff(first, second);

    String nameAndTitleDiff = getNameAndTitleDiff(locale, archive1.getName(), archive2.getName(), archive1.getTitle(), archive2.getTitle());

    // No difference in the content
    if (patch.getDeltas().isEmpty())
    {
      if (!Check.isEmpty(nameAndTitleDiff))
      {
        buffer.append("<p>").append(nameAndTitleDiff).append("</p>\n");
      }

      buffer.append("<p>");
      buffer.append(Message.get("pageArchive.diff.content.noDiff", locale));
      buffer.append("</p>\n");

      return buffer.toString();
    }

    if (!Check.isEmpty(nameAndTitleDiff))
    {
      buffer.append("<p>").append(nameAndTitleDiff).append("</p>\n");
    }

    buffer.append("<table border=\"0\" cellspacing=\"0\" cellpadding=\"0\">\n");

    for (AbstractDelta<String> delta : patch.getDeltas())
    {
      printDelta(buffer, locale, delta);
    }

    buffer.append("</table>\n");

    return buffer.toString();
  }

  /**
   * Returns the page name and title diffs, if any.
   *
   * @param locale the locale.
   * @param name1 the first name.
   * @param name2 the second name.
   * @param title1 the first title.
   * @param title2 the second title.
   * @return the page name and title diffs, if any.
   */
  protected String getNameAndTitleDiff(Locale locale, String name1, String name2, String title1, String title2)
  {
    if (name1.equals(name2) && title1.equals(title2))
    {
      return "";
    }

    StringBuilder buffer = new StringBuilder();

    if (!name1.equals(name2))
    {
      buffer.append(Message.format("pageArchive.diff.name", locale, name1, name2));

      if (!title1.equals(title2))
      {
        buffer.append("<br/><br/>");
      }
    }

    if (!title1.equals(title2))
    {
      buffer.append(Message.format("pageArchive.diff.title", locale, StringEscapeUtils.escapeHtml4(title1), StringEscapeUtils.escapeHtml4(title2)));
    }

    return buffer.toString();
  }

  /**
   * Prints one delta, the JSPWiki 'traditional' way: a header line followed by
   * the removed lines (red), then the added lines (green) for a modification.
   */
  private void printDelta(StringBuffer buffer, Locale locale, AbstractDelta<String> delta)
  {
    if (delta.getType() == DeltaType.INSERT)
    {
      Chunk<String> added = delta.getTarget();

      print(buffer, locale, added, " " + Message.get("pageArchive.diff.additionOf", locale) + " ");

      printLines(buffer, added.getLines(), CSS_DIFF_ADDED);
    }
    else if (delta.getType() == DeltaType.DELETE)
    {
      Chunk<String> removed = delta.getSource();

      print(buffer, locale, removed, " " + Message.get("pageArchive.diff.deletionOf", locale) + " ");

      printLines(buffer, removed.getLines(), CSS_DIFF_REMOVED);
    }
    else
    {
      Chunk<String> removed = delta.getSource();
      Chunk<String> added = delta.getTarget();

      print(buffer, locale, removed, " " + Message.get("pageArchive.diff.modificationOf", locale) + " ");

      printLines(buffer, removed.getLines(), CSS_DIFF_REMOVED);
      printLines(buffer, added.getLines(), CSS_DIFF_ADDED);
    }
  }

  private void print(StringBuffer buffer, Locale locale, Chunk<String> changed, String type)
  {
    buffer.append(CSS_DIFF_UNCHANGED);
    buffer.append("&nbsp;");
    buffer.append(CSS_DIFF_CLOSE);
    buffer.append(CSS_DIFF_UNCHANGED);
    buffer.append(Message.get("pageArchive.diff.atLine", locale));
    buffer.append(" ");
    buffer.append(changed.getPosition() + 1);
    buffer.append(",");
    buffer.append(type);
    buffer.append(changed.size());
    buffer.append(" ");
    buffer.append(Message.get("pageArchive.diff.line", locale));
    buffer.append((changed.size() == 1) ? " :" : "s :");
    buffer.append(CSS_DIFF_CLOSE);
    buffer.append(CSS_DIFF_UNCHANGED);
    buffer.append("&nbsp;");
    buffer.append(CSS_DIFF_CLOSE);
  }

  private static void printLines(StringBuffer buffer, List<String> lines, String css)
  {
    for (String line : lines)
    {
      buffer.append(css);
      buffer.append(line);
      buffer.append(CSS_DIFF_CLOSE);
    }
  }

  // splits like BufferedReader.readLine() does: \n, \r or \r\n terminators,
  // no line at all for an empty input
  private static List<String> toLines(String content)
  {
    return content.isEmpty() ? List.of() : Arrays.asList(content.split("\r\n|[\r\n]"));
  }
}
