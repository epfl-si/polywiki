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
import org.apache.commons.lang3.*;
import org.slf4j.*;

import java.io.*;
import java.util.*;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * FileListController
 */

@Controller
@RequestMapping("/private/file/list.go")
public class FileListController extends PrivateNoTokenController
{
  private static final Logger _log = LoggerFactory.getLogger(FileListController.class);

  private static final IFileService _fileService = Factory.get("fileService.class");

  @Override
  public String securityCheck(Object object) throws Exception
  {
    return SecurityService.controllerCanReadWiki(this, getIdParameter());
  }

  @Override
  public String afterSecurityCheck() throws Exception
  {
    Wiki wiki = (Wiki) getAttribute("wiki");

    // mode
    String mode = getAlphaParameter("mode");

    setAttribute("mode", mode);

    // User role for the Wiki, it will determine the type of view we display
    String role = SecurityService.getRole(wiki);

    // we affect the reader role if the Wiki is public
    // and the User has no given role
    if (role == null && wiki.getIsPublic())
    {
      role = SecurityService.ROLE_READER;
    }

    String workingPath = _fileService.getWorkingPath(_request);

    String baseUrl = getContextPath() + "/private/file/list.go?id=" + wiki.getId();

    setAttributeUnescaped("linkedPath", BaseFileService.getNavbar(baseUrl, workingPath, mode, getLocale()));

    List<AppFile> results;

    try
    {
      results = _fileService.list(wiki, workingPath);

      if (results == null)
      {
        return page404();
      }
    }
    catch (IOException e)
    {
      _log.error("Error getting folder " + workingPath + " on wiki #" + wiki.getId() + " : " + e.getMessage());

      return page500();
    }

    setAttribute("results", results);

    // a reader has access to the read only view
    // there is also a special view for the WYSIWYG editor
    String viewPrefix = "edit/";

    if (SecurityService.ROLE_READER.equals(role))
    {
      viewPrefix = "readOnly/";
    }
    else
    {
      if ("editor".equals(mode))
      {
        setAttribute(ATTRIBUTE_TEMPLATE_NO_OVERRIDE, "true");

        String uploaded = HttpUtil.getParameterUndecoded(_request, "uploaded");

        // we have just uploaded a file, we auto-select it with javascript in the view
        if (!Check.isEmpty(uploaded))
        {
          uploaded = _fileService.cleanPath(uploaded);

          uploaded = _fileService.getProxyUrl(wiki, uploaded);

          setAttributeUnescaped("uploaded", StringEscapeUtils.escapeEcmaScript(uploaded));
        }

        setTemplate("basic");

        viewPrefix = "wysiwygEditor/";
      }
    }

    if (results.size() > 0)
    {
      return viewPrefix + "index";
    }
    else
    {
      return viewPrefix + "empty";
    }
  }

  @Override
  public String getDefaultViewBase()
  {
    return "file/list";
  }

  @Override
  public String[] getDefaultNavigation()
  {
    return new String[] { "${wiki.label}:${wiki.absoluteUrl}", "file.plural" };
  }
}
