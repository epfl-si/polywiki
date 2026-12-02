/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.service;

import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.model.file.*;
import ch.epfl.kis.polywiki.system.Factory;
import ch.epfl.kis.polywiki.system.*;
import ch.epfl.kis.polywiki.util.*;
import com.github.sardine.*;
import com.github.sardine.impl.*;

import java.io.*;
import java.util.*;

/**
 * SardineService
 */
public class SardineService extends BaseFileService
{
  /**
   * Returns the Sardine object to interact with the webdav server.
   *
   * @return the Sardine object to interact with the webdav server.
   */
  private Sardine getSardine()
  {
    Sardine sardine = SardineFactory.begin(_username, _password);

    // force authentication otherwise only public
    // files are shown
    sardine.enablePreemptiveAuthentication(_host);

    return sardine;
  }

  @Override
  public void moveRoot(String oldName, String newName) throws IOException
  {
    if (Check.isEmpty(oldName) || Check.isEmpty(newName))
    {
      throw new IllegalArgumentException("Empty old or new name");
    }

    String oldUrl = getServerRootUrl() + "/" + encode(oldName) + "/";
    String newUrl = getServerRootUrl() + "/" + encode(newName) + "/";

    // check not root
    assertNotRootUrl(oldUrl);
    assertNotRootUrl(newUrl);

    Sardine sardine = getSardine();

    // newUrl already exists, should not happen
    if (sardine.exists(newUrl))
    {
      return;
    }

    sardine.move(oldUrl, newUrl);
  }

  @Override
  public boolean exists(Wiki wiki, String path) throws IOException
  {
    String url = getUrl(wiki, path);

    Sardine sardine = getSardine();

    return sardine.exists(url);
  }

  @Override
  public void deleteRoot(Wiki wiki) throws IOException
  {
    String url = getUrl(wiki, "/");

    Sardine sardine = getSardine();

    sardine.delete(url);
  }

  @Override
  public void createRoot(Wiki wiki) throws IOException
  {
    String url = getUrl(wiki, "/");

    Sardine sardine = getSardine();

    sardine.createDirectory(url);
  }

  @Override
  public AppFile get(Wiki wiki, String path) throws IOException
  {
    try
    {
      String url = getUrl(wiki, path);

      Sardine sardine = getSardine();

      // we use a depth of 0 so if it's a directory we don't
      // get it's content
      List<DavResource> resources = sardine.list(url, 0);

      return new SardineFile(wiki, resources.get(0));
    }
    catch (SardineException e)
    {
      if (404 == e.getStatusCode())
      {
        return null;
      }

      throw e;
    }
  }

  @Override
  public void copy(Wiki wiki, String source, String destination) throws IOException
  {
    String sourceUrl = getUrl(wiki, source);
    String destinationUrl = getUrl(wiki, destination);

    // same URLs, nothing to do
    if (sourceUrl.equals(destinationUrl))
    {
      return;
    }

    // you cannot copy the root URL
    assertNotRootUrl(wiki, sourceUrl);
    assertNotRootUrl(wiki, destinationUrl);

    Sardine sardine = getSardine();

    sardine.copy(sourceUrl, destinationUrl);
  }

  @Override
  public void createDirectory(Wiki wiki, String path) throws IOException
  {
    String url = getUrl(wiki, path);

    // you cannot create a directory with the root URL
    assertNotRootUrl(wiki, url);

    Sardine sardine = getSardine();

    // already there
    if (sardine.exists(url))
    {
      return;
    }

    sardine.createDirectory(url);
  }

  @Override
  public void put(Wiki wiki, String path, byte[] data) throws IOException
  {
    String url = getUrl(wiki, path);

    // you cannot put stuff at the root URL
    assertNotRootUrl(wiki, url);

    Sardine sardine = getSardine();

    sardine.put(url, data);
  }

  @Override
  public void move(Wiki wiki, String from, String to) throws IOException
  {
    String fromUrl = getUrl(wiki, from);
    String toUrl = getUrl(wiki, to);

    // same URLs, nothing to do
    if (fromUrl.equals(toUrl))
    {
      return;
    }

    // you cannot move from / to the root URL
    assertNotRootUrl(wiki, fromUrl);
    assertNotRootUrl(wiki, toUrl);

    Sardine sardine = getSardine();

    // toUrl already exists
    if (sardine.exists(toUrl))
    {
      return;
    }

    sardine.move(fromUrl, toUrl);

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
    try
    {
      // we clean the path also here because we use it for comparison
      // later, and it must start with /
      path = cleanPath(path);

      String url = getUrl(wiki, path);

      Sardine sardine = getSardine();

      List<DavResource> resources = sardine.list(url);

      // order the files, folders first, case insensitive
      Map<String, SardineFile> ordered = new TreeMap<String, SardineFile>();

      for (DavResource resource : resources)
      {
        SardineFile file = new SardineFile(wiki, resource);

        if (directoriesOnly && !file.isDirectory())
        {
          continue;
        }

        // don't include the path itself
        if (path.equals(file.getPath()))
        {
          continue;
        }

        if (resource.isDirectory())
        {
          ordered.put("a-" + resource.getName().toLowerCase(), file);
        }
        else
        {
          ordered.put("b-" + resource.getName().toLowerCase(), file);
        }
      }

      return new ArrayList<AppFile>(ordered.values());
    }
    catch (SardineException e)
    {
      if (404 == e.getStatusCode())
      {
        return null;
      }

      throw e;
    }
  }

  @Override
  public void delete(Wiki wiki, String path) throws IOException
  {
    String url = getUrl(wiki, path);

    // you cannot delete the root URL
    assertNotRootUrl(wiki, url);

    Sardine sardine = getSardine();

    sardine.delete(url);
  }

  @Override
  public InputStream getInputStream(Wiki wiki, String path) throws IOException
  {
    String url = getUrl(wiki, path);

    // you cannot get the root URL input stream
    assertNotRootUrl(wiki, url);

    Sardine sardine = getSardine();

    return sardine.get(url);
  }
}