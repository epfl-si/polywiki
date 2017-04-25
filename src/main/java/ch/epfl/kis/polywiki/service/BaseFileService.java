/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.service;

import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.model.file.*;
import ch.epfl.kis.polywiki.system.*;
import com.appilis.core.system.*;
import com.appilis.core.util.*;

import javax.servlet.http.*;
import javax.servlet.jsp.*;
import java.io.*;
import java.util.*;

/**
 * BaseFileService that classes can extend to implement
 * IFileService.
 */
public abstract class BaseFileService implements IFileService
{
  /**
   * The server credentials.
   */
  protected String _server = Config.get("fileService.server");
  protected String _host  = Config.get("fileService.host");
  protected String _username = Config.get("fileService.username");
  protected String _password = Config.get("fileService.password");

  /**
   * The root path where the files are stored on the server.
   */
  protected static final String FILES_ROOT_PATH = Config.get("fileService.rootPath");

  /**
   * Returns the link for the given PageContext.
   *
   * @param context the PageContext.
   * @return the link for the given PageContext.
   */
  public static String getLink(PageContext context)
  {
    AppFile file = (AppFile) context.findAttribute("file");

    String baseUrl = HttpUtil.getForwardedRequestUri((HttpServletRequest) context.getRequest(), true);

    baseUrl = baseUrl.substring(0, baseUrl.indexOf("&path"));

    return baseUrl + "&path=" + file.getPath();
  }

  /**
   * Returns the linked path for the given path.
   *
   * @param baseUrl the base url.
   * @param path the path.
   * @param mode the mode (editor, etc.).
   * @param locale the user locale.
   * @return the navbar for the given path.
   */
  public static String getNavbar(String baseUrl, String path, String mode, Locale locale)
  {
    if (Check.isEmpty(path))
    {
      path = "/";
    }

    // root
    if ("/".equals(path))
    {
      return Message.get("file.root", locale);
    }

    StringBuilder result = new StringBuilder("<a href=\"" + baseUrl + "&amp;path=/");

    if (mode != null)
    {
      result.append("&amp;mode=").append(mode);
    }

    result.append("\">");

    result.append(Message.get("file.root", locale));

    result.append("</a> /");

    if (path.charAt(0) == '/')
    {
      path = path.substring(1);
    }

    String[] folders = path.split("/");

    for (int i = 0; i < folders.length; i++)
    {
      String itemPath = "";

      String itemName = folders[i];

      itemName = HttpUtil.decode(itemName, "UTF-8");

      for (int j = 0; j < i + 1; j++)
      {
        itemPath = itemPath + "/" + folders[j];
      }

      // last item, no link
      if (i + 1 == folders.length)
      {
        result.append(" ").append(itemName);
      }
      else
      {
        result.append(" <a href=\"").append(baseUrl).append("&amp;path=").append(itemPath);

        if (mode != null)
        {
          result.append("&amp;mode=").append(mode);
        }

        result.append("\">").append(itemName).append("</a> /");
      }
    }

    return result.toString();
  }

  @Override
  public String getPath(String base, String suffix) throws IOException
  {
    if (Check.isEmpty(base))
    {
      base = "/";
    }

    if (!base.endsWith("/"))
    {
      base += "/";
    }

    // clean
    suffix = cleanFileName(suffix);

    return base + encode(suffix);
  }

  @Override
  public String getUrl(Wiki wiki, String path)
  {
    checkWiki(wiki);

    // clean
    path = cleanPath(path);

    String url = getServerRootUrl() + "/" + wiki.getName() + path;

    // assert it's not the root URL, because we should NEVER
    // manage (rename, delete, move, etc.) the root URL
    assertNotRootUrl(url);

    return url;
  }

  @Override
  public String encode(String name)
  {
    return HttpUtil.encode(name, Constants.SITE_FILE_SERVICE_ENCODING).replace("+", "%20");
  }

  @Override
  public String cleanPath(String path)
  {
    if (Check.isEmpty(path))
    {
      path = "/";
    }

    path = path.trim();

    // must start with /
    if (!path.startsWith("/"))
    {
      path = "/" + path;
    }

    // must not end with / except for the root path
    if (!"/".equals(path) && path.endsWith("/"))
    {
      path = path.substring(0, path.length() - 1);
    }

    // cleanup
    path = StringUtil.removeChars(path, "<>\"?#;");

    // avoid directory traversal attack
    path = StringUtil.removeDuplicates(path, '.');

    return path;
  }

  @Override
  public String cleanFileName(String name)
  {
    name = StringUtil.alphanumeric(name, IFileService.ALLOWED_CHARS);

    name = StringUtil.removeDuplicates(name, '.');

    name = StringUtil.removeDuplicates(name, ' ');

    name = name.trim();

    return name;
  }

  @Override
  public String getWorkingPath(HttpServletRequest request) throws IOException
  {
    String path;

    // if we have a POST we can simply use getParameter because the
    // parameter value will not be URL decoded, e.g.
    // /%C3%A9t%C3%A9 will stay that way
    if ("POST".equalsIgnoreCase(request.getMethod()))
    {
      path = request.getParameter("path");
    }
    // if we have a GET will must retrieve the parameter value undecoded,
    // otherwise request.getParameter() will decode it, e.g.
    // /%C3%A9t%C3%A9 will become /�t�
    else
    {
      path = HttpUtil.getParameterUndecoded(request, "path");
    }

    // the / & % signs should not be URL encoded
    if (path != null)
    {
      path = path.replace("%2F", "/");
      path = path.replace("%25", "%");
    }

    // clean
    path = cleanPath(path);

    request.setAttribute("path", path);

    return path;
  }

  @Override
  public String[] getSelectedPaths(HttpServletRequest request)
  {
    String[] selected = request.getParameterValues("fp");

    if (selected == null)
    {
      return null;
    }

    for (int i = 0; i < selected.length; i++)
    {
      selected[i] = selected[i].replace("%2F", "/");
      selected[i] = selected[i].replace("%25", "%");

      selected[i] = cleanPath(selected[i]);

      i++;
    }

    request.setAttribute("fp", selected);

    return selected;
  }

  @Override
  public String getProxyUrl(Wiki wiki, String path)
  {
    checkWiki(wiki);

    // clean
    path = cleanPath(path);

    return "https://" + Config.get("site.hostname") + "/" + wiki.getName() + "/documents" + path;
  }

  @Override
  public String getServerRootUrl()
  {
    return _server + FILES_ROOT_PATH;
  }

  /**
   * Checks if the given Wiki is valid before
   * doing operations on it.
   *
   * @param wiki the Wiki to check.
   */
  private void checkWiki(Wiki wiki)
  {
    if (Check.isEmpty(wiki.getName()))
    {
      throw new RuntimeException("The given Wiki has not a valid name");
    }
  }

  @Override
  public void assertNotRootUrl(String url)
  {
    // we do a check without the special characters, to avoid
    // the /, ../, etc.
    String root = StringUtil.alphanumeric(getServerRootUrl(), null).toLowerCase();
    String temp1 = StringUtil.alphanumeric(url, null).toLowerCase();

    // check
    if (root.equals(temp1))
    {
      throw new RuntimeException("You cannot manage the root URL! Got : " + url);
    }

    String path = url.substring(getServerRootUrl().length());

    // must start with /
    if (!path.startsWith("/"))
    {
      throw new RuntimeException("You cannot manage the root URL! Got : " + url);
    }

    path = path.substring(1);

    // and then a letter or a digit, e.g. a Wiki name
    if (!Check.startsWithLetterOrDigit(path))
    {
      throw new RuntimeException("You cannot manage the root URL! Got : " + url);
    }
  }

  @Override
  public void assertNotRootUrl(Wiki wiki, String url)
  {
    // we do a check without the special characters, to avoid
    // the /, ../, etc.
    String root = StringUtil.alphanumeric(getUrl(wiki, "/"), null).toLowerCase();
    String temp1 = StringUtil.alphanumeric(url, null).toLowerCase();

    // check
    if (root.equals(temp1))
    {
      throw new RuntimeException("You cannot manage the root URL! Got : " + url);
    }

    String path = url.substring(getServerRootUrl().length());

    // must start with /
    if (!path.startsWith("/"))
    {
      throw new RuntimeException("You cannot manage the root URL! Got : " + url);
    }

    // must not end with "/"
    if (path.endsWith("/"))
    {
      throw new RuntimeException("You cannot manage the root URL! Got : " + url);
    }

    path = path.substring(1);

    String relative = path.substring(path.indexOf('/') + 1);

    String[] illegal = {"?", "&", "!", "#", "+", ";"};

    for (String s : illegal)
    {
      if (relative.startsWith(s))
      {
        throw new RuntimeException("You cannot manage the root URL! Got : " + url);
      }
    }
  }
}