/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2019
 */

package ch.epfl.kis.polywiki.model.file;

import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.service.*;
import ch.epfl.kis.polywiki.system.*;

import java.nio.file.*;
import java.io.*;
import java.util.*;

/**
 * An AppFile stored on the local filesystem.
 */
public class LocalFile extends BaseAppFile
{
  protected static final String FILES_ROOT_PATH = Config.get("fileService.rootPath");
  private Path _resource;
  private Wiki _wiki;

  /**
   * Creates a new AppFile.
   *
   * @param wiki the Wiki.
   * @param resource the DavResource.
   */
  public LocalFile(Wiki wiki, Path path)
  {
    _wiki = wiki;
    _resource = path;
  }

  @Override
  public Wiki getWiki()
  {
    return _wiki;
  }

  @Override
  public String getPath()
  {
    // return _resource.toString();
    // Path from = Paths.get(FILES_ROOT_PATH);
    Path path = Paths.get(FILES_ROOT_PATH + "/" + _wiki.getName()).relativize(_resource);
    return "/" + path.toString();
  }

  @Override
  public String getContentType()
  {
    try {
      return Files.probeContentType(_resource);
    } catch(IOException e) {
      return "N/A";
    }
  }

  @Override
  public String getUrl()
  {
    // return "file://" + _resource.toString();
    return "https://" + Config.get("site.hostname") + "/" + _wiki.getName() + "/documents" + getPath();
  }

  @Override
  public boolean isDirectory()
  {
    return Files.isDirectory(_resource);
  }

  @Override
  public String getName()
  {
    return _resource.getFileName().toString();
  }

  @Override
  public long getSize()
  {
    try {
      long s = Files.size(_resource);
      return s;
    } catch (IOException e) {
      return 0;
    }
  }

  @Override
  public Date getLastModified()
  {
    try {
      return new Date(Files.getLastModifiedTime(_resource).toMillis());
    } catch(IOException e) {
      // TODO: something more meningful 
      return new Date();
    }
  }
}