/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2019
 *
 */

package ch.epfl.kis.polywiki.service;

import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.model.file.*;
import ch.epfl.kis.polywiki.system.Factory;
import ch.epfl.kis.polywiki.system.*;
import ch.epfl.kis.polywiki.util.*;
import com.github.sardine.*;
import com.github.sardine.impl.*;

import java.nio.file.*;
import java.io.*;
import java.util.*;

/**
 * SardineService
 */
public class LocalFileService extends BaseFileService
{
  protected static final String FILES_ROOT_PATH = Config.get("fileService.rootPath");

  private Path getFile(Wiki wiki, String path)
  {
    if (Check.isEmpty(wiki.getName()))
    {
      throw new RuntimeException("The given Wiki has not a valid name");
    }
    String decoded_path = HttpUtil.decode(path, "UTF-8");
    return Paths.get(FILES_ROOT_PATH + "/" + wiki.getName() + decoded_path);
  }

  @Override
  public void moveRoot(String oldName, String newName) throws IOException
  {
    if (Check.isEmpty(oldName) || Check.isEmpty(newName))
    {
      throw new IllegalArgumentException("Empty old or new name");
    }

    Path oldFile = Paths.get(FILES_ROOT_PATH + "/" + oldName);
    Path newFile = Paths.get(FILES_ROOT_PATH + "/" + newName);
     
    if (Files.exists(newFile)) {
      return;
    }

    Files.move(oldFile, newFile);
  }

  @Override
  public boolean exists(Wiki wiki, String path) throws IOException
  {
    return Files.exists(getFile(wiki, path));
  }

  @Override
  public void deleteRoot(Wiki wiki) throws IOException
  {
    // TODO: replace this with a true recursive delete
    // Files.delete requires the directory to be empty
    // Files.delete(getFile(wiki, "/"));
    Files.move(getFile(wiki, "/"), Paths.get(getFile(wiki, "/") + ".DeleteMe"));

  }

  @Override
  public void createRoot(Wiki wiki) throws IOException
  {
    Files.createDirectories(getFile(wiki, "/"));
  }

  @Override
  public AppFile get(Wiki wiki, String path) throws IOException
  {
    return new LocalFile(wiki, getFile(wiki, path));
  }

  @Override
  public void copy(Wiki wiki, String source, String destination) throws IOException
  {
    if (source == destination) 
    {
      return;
    }

    // TODO: check source, destination not root

    Path sourceFile = getFile(wiki, source);
    Path destinationFile = getFile(wiki, destination);

    Files.copy(sourceFile, destinationFile, StandardCopyOption.REPLACE_EXISTING);
  }

  @Override
  public void createDirectory(Wiki wiki, String path) throws IOException
  {
    // TODO: check path not root
    Files.createDirectory(getFile(wiki, path));
  }

  @Override
  public void put(Wiki wiki, String path, byte[] data) throws IOException
  {
    // TODO: check path not root
    Files.write(getFile(wiki, path), data);
  }

  @Override
  public void move(Wiki wiki, String from, String to) throws IOException
  {
    if (from == to) 
    {
      return;
    }

    Files.move(getFile(wiki, from), getFile(wiki, to));

    AppFile toFile = get(wiki, to);


    // replace the links
    Factory.get(PageService.class)
        .replaceLinks(
            wiki.getId(),
            toFile.isDirectory(),
            getProxyUrl(wiki, from),
            getProxyUrl(wiki, to));
  }

  @Override
  public List<AppFile> list(Wiki wiki, String path) throws IOException
  {
    return list(wiki, path, false);
  }

  @Override
  public List<AppFile> listDirectories(Wiki wiki, String path) throws IOException
  {
    return list(wiki, path, true);
  }

  /**
   * Returns the files of the given path.
   *
   * @param wiki the Wiki.
   * @param path the path.
   * @param directoriesOnly if true return only the directories.
   */
  private List<AppFile> list(Wiki wiki, String path, boolean directoriesOnly) throws IOException
  {

    Path dir = getFile(wiki, path);

    DirectoryStream<Path> resources = Files.newDirectoryStream(dir);

    // order the files, folders first, case insensitive
    Map<String, LocalFile> ordered = new TreeMap<String, LocalFile>();

    for (Path resource : resources)
    {
      if (directoriesOnly && !Files.isDirectory(resource))
      {
        continue;
      }

      // don't include the path itself
      if (dir.equals(resource))
      {
        continue;
      }

      String k;
      if (Files.isDirectory(resource))
      {
        k = "a-" + resource.toString().toLowerCase();
      } else {
        k = "b-" + resource.toString().toLowerCase();
      }
      ordered.put(k, new LocalFile(wiki, resource));
    }
    return new ArrayList<AppFile>(ordered.values());
  }

  @Override
  public void delete(Wiki wiki, String path) throws IOException
  {
    Files.delete(getFile(wiki, path));
  }

  @Override
  public InputStream getInputStream(Wiki wiki, String path) throws IOException
  {
    return Files.newInputStream(getFile(wiki, path));
  }
}