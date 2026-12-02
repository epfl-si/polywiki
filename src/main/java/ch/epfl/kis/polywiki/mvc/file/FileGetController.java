/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.mvc.file;

import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.model.file.*;
import ch.epfl.kis.polywiki.service.*;
import ch.epfl.kis.polywiki.system.mvc.controller.*;
import ch.epfl.kis.polywiki.system.Factory;
import ch.epfl.kis.polywiki.system.*;
import ch.epfl.kis.polywiki.util.*;
import org.slf4j.*;

import java.io.*;
import java.util.*;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * FileGetController
 */

@Controller
@RequestMapping("^/public/documents/.*")
public class FileGetController extends PublicController
{
  // security check is in getView() method

  /**
   * The log.
   */
  private static final Logger _log = LoggerFactory.getLogger(FileGetController.class);

  private static final WikiService _wikiService = Factory.get(WikiService.class);
  private static final IFileService _fileService = Factory.get("fileService.class");

  private static final Map<String, String> _contentTypes = new HashMap<String, String>();

  static
  {
    _contentTypes.put("docx", "application/vnd.openxmlformats-officedocument.wordprocessingml.document");
    _contentTypes.put("pptx", "application/vnd.openxmlformats-officedocument.presentationml.presentation");
    _contentTypes.put("xlsx", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
  }

  @Override
  public String getView() throws Exception
  {
    Wiki wiki;
    String requestUrl = null;

    try
    {
      // the url is in the form
      // https://wiki.epfl.ch/public/documents/wikiName/doc.pdf
      // so we have to parse it
      requestUrl = HttpUtil.getRequestUrl(_request);

      String[] parts = requestUrl.split("/");

      wiki = _wikiService.byName(parts[3]);

      if (wiki == null)
      {
        return page404();
      }

      setAttribute("wiki", wiki);

      // the file path starts after /public/documents/
      String path = requestUrl.substring(("/public/documents/" + wiki.getName()).length());

      // clean
      path = _fileService.cleanPath(path);

      String redirectUrl = "/" + wiki.getName() + "/documents" + path;

      // security check
      String security = SecurityService.controllerCanReadWiki(this, wiki, redirectUrl);

      if (security != null)
      {
        return security;
      }

      // home folder
      if ("/".equals(path))
      {
        return redirect("/private/file/list.go?id=" + wiki.getId());
      }

      AppFile file = _fileService.get(wiki, path);

      // 404
      if (file == null)
      {
        return page404();
      }

      // we have a directory, redirect to the file manager
      if (file.isDirectory())
      {
        return redirect("/private/file/list.go?id=" + wiki.getId());
      }

      // content length
      _response.setContentLength((int) file.getSize());

      BufferedInputStream in = new BufferedInputStream(_fileService.getInputStream(wiki, path));
      BufferedOutputStream out = new BufferedOutputStream(_response.getOutputStream());

      String contentType = file.getContentType();

      // if we don't have a content type or a generic one,
      // we try to find one with the file extension
      if (contentType == null || "application/octet-stream".equals(contentType))
      {
        int extensionIndex = path.lastIndexOf(".");

        if (extensionIndex != -1)
        {
          String extension = path.substring(extensionIndex + 1);

          String knownContentType = _contentTypes.get(extension);

          if (knownContentType != null)
          {
            contentType = knownContentType;
          }
        }
      }

      if (contentType != null)
      {
        setContentType(contentType);
      }

      int data;

      while ((data = in.read()) != -1)
      {
        out.write(data);
      }

      out.close();
      in.close();

      return stop();
    }
    catch (Exception e)
    {
      String message = e.getMessage();

      // we log only if it's not a client
      // connection reset
      if (message != null && !message.endsWith("Connection reset"))
      {
        _log.error("Error getting file " + requestUrl + " for IP " + getIp());
      }

      // nothing else we can do
      return stop();
    }
  }
}
