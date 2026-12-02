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

import java.util.*;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * FileMoveController
 */

@Controller
@RequestMapping("/private/file/move.go")
public class FileMoveController extends PrivateNoTokenController
{
  private static final IFileService _fileService = Factory.get("fileService.class");

  @Override
  public String securityCheck(Object object) throws Exception
  {
    return SecurityService.controllerCanEditWiki(this, getIdParameter());
  }

  @Override
  public String afterSecurityCheck() throws Exception
  {
    Wiki wiki = (Wiki) getAttribute("wiki");

    String workingPath = _fileService.getWorkingPath(_request);

    String[] selectedPaths = _fileService.getSelectedPaths(_request);

    // no file to move or user cancellation
    if (selectedPaths == null || selectedPaths.length < 1 || !isParamaterNull("cancel"))
    {
      return redirect("/private/file/list.go?id=" + wiki.getId() + "&path=" + workingPath);
    }

    // the user has confirmed the move operation
    if (!isParamaterNull("confirm"))
    {
      for (String path : selectedPaths)
      {
        AppFile appFile = _fileService.get(wiki, path);

        String destination = _fileService.getPath(workingPath, appFile.getName());

        _fileService.move(wiki, appFile.getPath(), destination);
      }

      return redirect("/private/file/list.go?id=" + wiki.getId() + "&path=" + workingPath);
    }

    // we load the moved files for the view
    List<AppFile> moved = new ArrayList<AppFile>();

    StringBuilder baseUrl = new StringBuilder("/private/file/dispatcher.go?");

    for (String filePath : selectedPaths)
    {
      moved.add(_fileService.get(wiki, filePath));

      baseUrl.append("fp=").append(HttpUtil.encode(filePath)).append("&");
    }

    baseUrl.append("move=true&id=").append(wiki.getId());

    setAttributeUnescaped("linkedPath", BaseFileService.getNavbar(baseUrl.toString(), workingPath, null, getLocale()));

    setAttribute("managedFiles", moved);

    // we also load the path files for the view
    List<AppFile>results = _fileService.listDirectories(wiki, workingPath);

    setAttribute("results", results);

    return VIEW_INDEX;
  }

  @Override
  public String getDefaultViewBase()
  {
    return "file/move";
  }

  @Override
  public String[] getDefaultNavigation()
  {
    return new String[] { "${wiki.label}:${wiki.absoluteUrl}", "file.plural" };
  }
}
