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
import java.nio.file.*;
import java.io.*;
import java.util.*;
import java.util.regex.Pattern;

/**
 * LocalFileService
 */
public class LocalFileService extends BaseFileService
{
  /**
   * The deploy-time placeholders, in the `@TOKEN@` style of the
   * container's init.sh and of build.gradle's ReplaceTokens filter.
   */
  private static final Pattern UNRESOLVED_DEPLOY_TOKEN = Pattern.compile(
      "@([A-Z][A-Z0-9_]*)@");

  protected static final String FILES_ROOT_PATH = filesRootPath();

  /**
   * The root must have been resolved by the time the file service is
   * used: by the container's init.sh, or — outside a container, e.g.
   * in the test JVM — from the environment (see
   * ApplicationInitializer's deploy-token resolution). Failing fast
   * here beats quietly creating directories named after the
   * placeholder: that is how the repository once grew a literal
   * `@DOCS_PATH@` directory at its root, refilled on every test run.
   */
  private static String filesRootPath()
  {
    String path = Config.get("fileService.rootPath");

    if (path == null || path.isEmpty() || UNRESOLVED_DEPLOY_TOKEN.matcher(path).find())
    {
      throw new RuntimeException(
          "The property 'fileService.rootPath' is missing, empty, or an unresolved deploy-time"
          + " placeholder ('" + path + "'): set DOCS_PATH in the environment"
          + " (the container's init.sh normally injects it; the Gradle test task provides"
          + " a disposable default under build/).");
    }

    return path;
  }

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
