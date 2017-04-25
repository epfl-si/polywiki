/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.mvc.file;


import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.model.file.*;
import ch.epfl.kis.polywiki.service.*;
import com.appilis.core.mvc.controller.*;
import com.appilis.core.system.*;
import com.appilis.core.util.*;

import java.util.*;

/**
 * FileCopyController
 */
@ControllerMeta
    (
        path = "/private/file/copy.go",
        viewBase = "file/copy",
        navigation =
            {
                "${wiki.label}:${wiki.absoluteUrl}",
                "file.plural"
            }
    )
public class FileCopyController extends PrivateNoTokenController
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

    // no selected files of user cancellation
    if (selectedPaths == null || selectedPaths.length < 1 || !isParamaterNull("cancel"))
    {
      return redirect("/private/file/list.go?id=" + wiki.getId() + "&path=" + workingPath);
    }

    // the user has confirmed
    if (!isParamaterNull("confirm"))
    {
      for (String filePath : selectedPaths)
      {
        AppFile appFile = _fileService.get(wiki, filePath);

        String destination = _fileService.getPath(workingPath, appFile.getName());

        _fileService.copy(wiki, appFile.getPath(), destination);
      }

      return redirect("/private/file/list.go?id=" + wiki.getId() + "&path=" + workingPath);
    }

    // we load the files for the view
    List<AppFile> files = new ArrayList<AppFile>();

    StringBuilder baseUrl = new StringBuilder("/private/file/dispatcher.go?");

    for (String filePath : selectedPaths)
    {
      files.add(_fileService.get(wiki, filePath));

      baseUrl.append("fp=").append(HttpUtil.encode(filePath)).append("&");
    }

    baseUrl.append("kopy=true&id=").append(wiki.getId());

    setAttributeUnescaped("linkedPath", BaseFileService.getNavbar(baseUrl.toString(), workingPath, null, getLocale()));

    setAttribute("managedFiles", files);

    // we also load the path files for the view
    List<AppFile> results = _fileService.listDirectories(wiki, workingPath);

    setAttribute("results", results);

    return VIEW_INDEX;
  }
}