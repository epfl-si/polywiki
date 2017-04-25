/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.model.file;

import ch.epfl.kis.polywiki.model.*;

import java.util.*;

/**
 * An AppFile.
 */
public interface AppFile
{
  /**
   * Returns true if the file is a directory.
   *
   * @return true if the file is a directory.
   */
  public boolean isDirectory();

  /**
   * Same as isDirectory but used in JSPs e.g.
   * ${file.isDirectory}.
   *
   * @return true if the file is a directory.
   */
  public boolean getIsDirectory();

  /**
   * Returns the file content type.
   *
   * @return the file content type.
   */
  public String getContentType();

  /**
   * Returns the file path.
   *
   * @return the file path.
   */
  public String getPath();

  /**
   * Returns the file path hash code.
   *
   * @return the file path hash code.
   */
  public int getPathHashCode();

  /**
   * Returns the file URL.
   *
   * @return the file URL.
   */
  public String getUrl();

  /**
   * Returns the file name.
   *
   * @return the file name.
   */
  public String getName();

  /**
   * Returns the Wiki.
   *
   * @return the Wiki;
   */
  public Wiki getWiki();

  /**
   * Returns the file size.
   *
   * @return the file size.
   */
  public long getSize();

  /**
   * Returns the file last modified date.
   *
   * @return the file last modified date.
   */
  public Date getLastModified();
}