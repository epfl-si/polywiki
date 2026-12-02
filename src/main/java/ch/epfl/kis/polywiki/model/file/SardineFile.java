/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.model.file;

import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.service.*;
import ch.epfl.kis.polywiki.system.Factory;
import ch.epfl.kis.polywiki.system.*;
import com.github.sardine.*;

import java.util.*;

/**
 * An AppFile based for Sardine.
 */
public class SardineFile extends BaseAppFile
{
  private static final SardineService _sardineService = Factory.get(SardineService.class);

  private DavResource _resource;
  private Wiki _wiki;

  /**
   * Creates a new AppFile.
   *
   * @param wiki the Wiki.
   * @param resource the DavResource.
   */
  public SardineFile(Wiki wiki, DavResource resource)
  {
    _wiki = wiki;

    _resource = resource;
  }

  @Override
  public Wiki getWiki()
  {
    return _wiki;
  }

  @Override
  public String getPath()
  {
    String href = _resource.getHref().toString();

    String from = _sardineService.getServerRootUrl() + "/" + _wiki.getName();

    String path = href.substring(from.length());

    if (!"/".equals(path) && path.endsWith("/"))
    {
      path = path.substring(0, path.length() - 1);
    }

    return path;
  }

  @Override
  public String getContentType()
  {
    return _resource.getContentType();
  }

  @Override
  public String getUrl()
  {
    return _sardineService.getProxyUrl(_wiki, getPath());
  }

  @Override
  public boolean isDirectory()
  {
    return _resource.isDirectory();
  }

  @Override
  public String getName()
  {
    return _resource.getName();
  }

  @Override
  public long getSize()
  {
    return _resource.getContentLength().longValue();
  }

  @Override
  public Date getLastModified()
  {
    return _resource.getModified();
  }
}