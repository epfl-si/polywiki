/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.mvc.file;

import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.service.*;
import ch.epfl.kis.polywiki.system.*;
import ch.epfl.kis.polywiki.system.mvc.controller.*;
import ch.epfl.kis.polywiki.system.Factory;
import ch.epfl.kis.polywiki.util.*;
import jakarta.servlet.http.Part;
import org.apache.commons.io.*;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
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

  @Override
  public String securityCheck(Object object) throws Exception
  {
    Map<String, Part> params = (Map<String, Part>) getAttribute("params");

    String idString = fieldValue(params.get("id"));

    long id = NumberUtil.parseLong(idString, 0);

    return SecurityService.controllerCanEditWiki(this, id);
  }

  @Override
  public String beforeExecute() throws Exception
  {
    // the container parses the multipart request on first access
    // (multipart-config on the dispatcher servlet in web.xml)
    Map<String, Part> paramsMap = new HashMap<String, Part>();

    for (Part part : _request.getParts())
    {
      paramsMap.put(part.getName(), part);
    }

    setAttribute("params", paramsMap);

    return null;
  }

  @Override
  public String afterSecurityCheck() throws Exception
  {
    Wiki wiki = (Wiki) getAttribute("wiki");

    Map<String, Part> params = (Map<String, Part>) getAttribute("params");

    // creates a temp file with the uploaded content
    File tempFile = File.createTempFile("polywiki", null);

    try (InputStream input = params.get("file").getInputStream())
    {
      Files.copy(input, tempFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
    }

    // the path where the file will be uploaded
    String workingPath = fieldValue(params.get("path"));

    if (Check.isEmpty(workingPath))
    {
      workingPath = "/";
    }

    // sanitize
    workingPath = _fileService.cleanPath(workingPath);

    // file name: the container already strips the client path
    String fileName = params.get("file").getSubmittedFileName();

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
      mode = fieldValue(params.get("mode"));
    }

    // escape
    mode = StringUtil.alpha(mode);

    tempFile.delete();

    return redirect("/private/file/list.go?id=" + wiki.getId() + "&path=" + workingPath + "&mode=" + mode + "&uploaded=" + newPath);
  }

  // a form field carries its value as the part body
  private static String fieldValue(Part part) throws IOException
  {
    return (part == null) ? null : new String(part.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
  }
}
