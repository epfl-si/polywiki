/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.mvc.file;

import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.service.*;
import ch.epfl.kis.polywiki.system.*;
import ch.epfl.kis.polywiki.system.mvc.controller.*;
import ch.epfl.kis.polywiki.system.Factory;
import com.appilis.core.system.*;
import ch.epfl.kis.polywiki.util.*;
import org.apache.commons.fileupload.*;
import org.apache.commons.fileupload.disk.*;
import org.apache.commons.fileupload.servlet.*;
import org.apache.commons.io.*;

import java.io.*;
import java.util.*;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * FileUploadController
 */

@Controller
@RequestMapping("/private/file/upload.go")
public class FileUploadController extends PrivateNoTokenController
{
  private static final IFileService _fileService = Factory.get("fileService.class");
  private static final DiskFileItemFactory _factory = new DiskFileItemFactory();
  private static final ServletFileUpload _fileUpload = new ServletFileUpload();

  @Override
  public String securityCheck(Object object) throws Exception
  {
    Map<String, FileItem> params = (Map<String, FileItem>) getAttribute("params");

    String idString = params.get("id").getString();

    long id = NumberUtil.parseLong(idString, 0);

    return SecurityService.controllerCanEditWiki(this, id);
  }

  static
  {
    _factory.setRepository(new File(Constants.SYSTEM_TEMP_PATH));

    _fileUpload.setFileItemFactory(_factory);
  }

  @Override
  public String beforeExecute() throws Exception
  {
    // parse the request
    List params = _fileUpload.parseRequest(_request);

    // put them in a Map for easier access
    Map<String, FileItem> paramsMap = new HashMap<String, FileItem>();

    for (Object item : params)
    {
      FileItem fileItem = (FileItem) item;

      paramsMap.put(fileItem.getFieldName(), fileItem);
    }

    setAttribute("params", paramsMap);

    return null;
  }

  @Override
  public String afterSecurityCheck() throws Exception
  {
    Wiki wiki = (Wiki) getAttribute("wiki");

    Map<String, FileItem> params = (Map<String, FileItem>) getAttribute("params");

    // creates a temp file with the uploaded content
    File tempFile = File.createTempFile("polywiki", null);

    params.get("file").write(tempFile);

    // the path where the file will be uploaded
    String workingPath = params.get("path").getString();

    if (Check.isEmpty(workingPath))
    {
      workingPath = "/";
    }

    // sanitize
    workingPath = _fileService.cleanPath(workingPath);

    // file name
    String fileName = params.get("file").getName();

    // some clients include the path with the file names, so must must remove it
    fileName = FilenameUtils.getName(fileName);

    // clean
    fileName = _fileService.cleanFileName(fileName);

    // no file name, probably an empty form
    if (Check.isEmpty(fileName))
    {
      tempFile.delete();

      return redirect("/private/file/list.go?id=" + wiki.getId() + "&path=" + workingPath);
    }

    String newPath = _fileService.getPath(workingPath, fileName);

    byte[] data = FileUtils.readFileToByteArray(tempFile);

    // upload the file
    _fileService.put(wiki, newPath, data);

    // the file manager mode
    String mode = null;

    if (params.get("mode") != null)
    {
      mode = params.get("mode").getString();
    }

    // escape
    mode = StringUtil.alpha(mode);

    tempFile.delete();

    return redirect("/private/file/list.go?id=" + wiki.getId() + "&path=" + workingPath + "&mode=" + mode + "&uploaded=" + newPath);
  }
}
