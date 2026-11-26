/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.model.file;

import ch.epfl.kis.polywiki.util.*;

/**
 * BaseAppFile
 */
public abstract class BaseAppFile implements AppFile
{
  @Override
  public boolean getIsDirectory()
  {
    return isDirectory();
  }

  /**
   * Returns the file icon.
   *
   * @return the file icon.
   */
  public String getIcon()
  {
    try
    {
      // folder
      if (isDirectory())
      {
        return htmlIcon("folder.png");
      }

      // file type
      String type = FileUtil.getFileType(getContentType());

      return htmlIcon(type + ".png");
    }
    catch (Exception e)
    {
      return htmlIcon("file.png");
    }
  }

  /**
   * Returns the HTML code for the given icon.
   *
   * @param icon the icon.
   * @return the HTML code for the given icon.
   */
  private String htmlIcon(String icon)
  {
    return "<img alt=\"\" src=\"/static/images/file/" + icon + "\" style=\"vertical-align:bottom;border:0\"/>";
  }

  /**
   * Returns the file manager link.
   *
   * @return the file manager link.
   */
  public String getFileManagerLink()
  {
    // directory
    if (isDirectory())
    {
      return getIcon() + " <a href=\"/private/file/list.go?id=" + getWiki().getId() + "&amp;path=" + getPath() + "\">" + getName() + "</a>";
    }
    // file
    else
    {
      return getIcon() + " <a href=\"" + getUrl() + "\" target=\"_blank\">" + getName() + "</a>";
    }
  }

  @Override
  public int getPathHashCode()
  {
    return getPath().hashCode();
  }
}