/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.service;

import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.util.*;
import ch.epfl.kis.polywiki.system.*;
import ch.epfl.kis.polywiki.util.*;
import org.apache.commons.jrcs.diff.*;
import org.apache.commons.jrcs.diff.myers.*;
import org.apache.commons.lang.*;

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
  private static final String CSS_DIFF_CLOSE = "</td></tr>" + Diff.NL;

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
    try
    {
      // cleaning the HTML first is usefull to get ride of all the unwanted tags that are on several lines, like style
      String content1 = Util.cleanHtml(archive1.getContent());
      String content2 = Util.cleanHtml(archive2.getContent());

      content1 = content1.replaceAll("<.*?>", " ");
      content2 = content2.replaceAll("<.*?>", " ");

      content1 = StringEscapeUtils.unescapeHtml(content1);
      content2 = StringEscapeUtils.unescapeHtml(content2);

      content1 = StringUtil.removeDuplicateWhitespace(content1);
      content2 = StringUtil.removeDuplicateWhitespace(content2);

      content1 = StringUtil.trimEveryLine(content1, true);
      content2 = StringUtil.trimEveryLine(content2, true);

      String name1 = archive1.getName();
      String name2 = archive2.getName();

      String title1 = archive1.getTitle();
      String title2 = archive2.getTitle();

      String[] first = Diff.stringToArray(content1);
      String[] second = Diff.stringToArray(content2);

      StringBuffer buffer = new StringBuffer();

      Revision rev = Diff.diff(first, second, new MyersDiff());

      String nameAndTitleDiff = getNameAndTitleDiff(locale, name1, name2, title1, title2);

      // No difference in the content
      if (rev == null || rev.size() == 0)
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
      rev.accept(new RevisionPrint(buffer, locale));
      buffer.append("</table>\n");

      return buffer.toString();
    }
    catch (DifferentiationFailedException e)
    {
      throw new RuntimeException(e);
    }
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
      buffer.append(Message.format("pageArchive.diff.title", locale, StringEscapeUtils.escapeHtml(title1), StringEscapeUtils.escapeHtml(title2)));
    }

    return buffer.toString();
  }

  public class RevisionPrint implements RevisionVisitor
  {
    private StringBuffer _buffer;
    private Locale _locale;

    private RevisionPrint(StringBuffer buffer, Locale locale)
    {
      _buffer = buffer;
      _locale = locale;
    }

    public void visit(Revision rev)
    {
      // GNDN (Goes nowhere, does nothing)
    }

    /**
     * Insert
     *
     * @param addDelta the AddDelta.
     */
    public void visit(AddDelta addDelta)
    {
      Chunk changed = addDelta.getRevised();
      print(changed, " " + Message.get("pageArchive.diff.additionOf", _locale) + " ");
      changed.toString(_buffer, CSS_DIFF_ADDED, CSS_DIFF_CLOSE);
    }

    /**
     * Update
     *
     * @param changeDelta the ChangeDelta.
     */
    public void visit(ChangeDelta changeDelta)
    {
      Chunk changed = changeDelta.getOriginal();
      print(changed, " " + Message.get("pageArchive.diff.modificationOf", _locale) + " ");
      changed.toString(_buffer, CSS_DIFF_REMOVED, CSS_DIFF_CLOSE);
      changeDelta.getRevised().toString(_buffer, CSS_DIFF_ADDED, CSS_DIFF_CLOSE);
    }

    /**
     * Delete
     *
     * @param deleteDelta the DeleteDelta.
     */
    public void visit(DeleteDelta deleteDelta)
    {
      Chunk changed = deleteDelta.getOriginal();
      print(changed, " " + Message.get("pageArchive.diff.deletionOf", _locale) + " ");
      changed.toString(_buffer, CSS_DIFF_REMOVED, CSS_DIFF_CLOSE);
    }

    private void print(Chunk changed, String type)
    {
      _buffer.append(CSS_DIFF_UNCHANGED);
      _buffer.append("&nbsp;");
      _buffer.append(CSS_DIFF_CLOSE);
      _buffer.append(CSS_DIFF_UNCHANGED);
      _buffer.append(Message.get("pageArchive.diff.atLine", _locale));
      _buffer.append(" ");
      _buffer.append(changed.first() + 1);
      _buffer.append(",");
      _buffer.append(type);
      _buffer.append(changed.size());
      _buffer.append(" ");
      _buffer.append(Message.get("pageArchive.diff.line", _locale));
      _buffer.append((changed.size() == 1) ? " :" : "s :");
      _buffer.append(CSS_DIFF_CLOSE);
      _buffer.append(CSS_DIFF_UNCHANGED);
      _buffer.append("&nbsp;");
      _buffer.append(CSS_DIFF_CLOSE);
    }
  }
}