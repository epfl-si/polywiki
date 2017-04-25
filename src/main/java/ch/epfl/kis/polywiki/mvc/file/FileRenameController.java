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
 * FileRenameController
 */
@ControllerMeta
    (
        path = "/private/file/rename.go",
        viewBase = "file/rename",
        navigation = {
            "${wiki.label}:${wiki.absoluteUrl}",
            "file.plural"
        }
    )
public class FileRenameController extends PrivateNoTokenController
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

    // no file to rename or cancel
    if (selectedPaths == null || selectedPaths.length < 1 || !isParamaterNull("cancel"))
    {
      return redirect("/private/file/list.go?id=" + wiki.getId() + "&path=" + workingPath);
    }

    // the user has confirmed
    if (!isParamaterNull("confirm"))
    {
      for (String oldPath : selectedPaths)
      {
        AppFile appFile = _fileService.get(wiki, oldPath);

        String newName = getAlphanumericParameter("new" + oldPath.hashCode(), IFileService.ALLOWED_CHARS);

        if (!Check.isEmpty(newName))
        {
          String newPath = _fileService.getPath(workingPath, newName);

          _fileService.move(wiki, appFile.getPath(), newPath);
        }
      }

      return redirect("/private/file/list.go?id=" + wiki.getId() + "&path=" + workingPath);
    }

    // we load the files for the form
    Collection<AppFile> results = new ArrayList<AppFile>();

    String linkedPath = getContextPath() + "/private/file/list.go?id=" + wiki.getId();

    setAttributeUnescaped("linkedPath", BaseFileService.getNavbar(linkedPath, workingPath, null, getLocale()));

    for (String file : selectedPaths)
    {
      results.add(_fileService.get(wiki, file));
    }

    setAttribute("results", results);

    return VIEW_INDEX;
  }
}