/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.util;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * File helpers and MIME-type to file-type mapping.
 *
 * Phase 0 of the Appilis ejection: faithful port of
 * com.appilis.core.util.FileUtil (binary-only libs/appilis-latest.jar),
 * API-identical so call sites can be migrated mechanically.
 */
public class FileUtil {

  private static final Map<String, String> mimeTypes = new HashMap<String, String>();

  private FileUtil() {
  }

  public static String getFileType(String mimeType) {
    if (Check.isEmpty(mimeType)) {
      return "file";
    }
    String found = mimeTypes.get(mimeType);
    if (found != null) {
      return found;
    }
    int slash = mimeType.indexOf('/');
    if (slash == -1) {
      return "file";
    }
    String primaryType = mimeType.substring(0, slash);
    found = mimeTypes.get(primaryType);
    if (found != null) {
      return found;
    }
    return "file";
  }

  public static boolean containsString(File file, String string) throws IOException {
    String line;
    BufferedReader reader = new BufferedReader(new FileReader(file));
    while ((line = reader.readLine()) != null) {
      if (!line.contains(string)) {
        continue;
      }
      reader.close();
      return true;
    }
    reader.close();
    return false;
  }

  public static String getAbsolutePath(String fileName) {
    URL resource = FileUtil.class.getResource(fileName);
    if (resource == null) {
      throw new NullPointerException("File " + fileName + " not found in class path");
    }
    return resource.getPath();
  }

  @SuppressWarnings("rawtypes")
  public static List addLinesToList(File file, List list) throws IOException {
    String line;
    BufferedReader reader = new BufferedReader(new FileReader(file));
    while ((line = reader.readLine()) != null) {
      list.add(line);
    }
    reader.close();
    return list;
  }

  public static List<String> toList(String file) throws IOException {
    return FileUtil.toList(new File(file));
  }

  public static List<String> toList(File file) throws IOException {
    return FileUtil.toList(new BufferedReader(new FileReader(file)));
  }

  public static List<String> toList(BufferedReader reader) throws IOException {
    String line;
    ArrayList<String> list = new ArrayList<String>();
    while ((line = reader.readLine()) != null) {
      list.add(line);
    }
    reader.close();
    return list;
  }

  public static String readContent(String file) throws IOException {
    String line;
    BufferedReader reader = new BufferedReader(new FileReader(file));
    StringBuilder content = new StringBuilder();
    while ((line = reader.readLine()) != null) {
      content.append(line).append('\n');
    }
    reader.close();
    return StringUtil.removeLastChar(content.toString());
  }

  public static void writeContent(String file, String content) throws IOException {
    BufferedWriter writer = new BufferedWriter(new FileWriter(file));
    writer.write(content);
    writer.close();
  }

  public static void moveFile(File sourceFile, File destinationFile, boolean force) throws IOException {
    FileUtil.copyFile(sourceFile, destinationFile, force);
    sourceFile.delete();
  }

  public static void copyFile(String source, String destination, boolean force) throws IOException {
    FileUtil.copyFile(new File(source), new File(destination), force);
  }

  public static void copyFile(File sourceFile, File destinationFile, boolean force) throws IOException {
    if (!force && destinationFile.exists()) {
      return;
    }
    FileInputStream source = new FileInputStream(sourceFile);
    FileOutputStream destination = new FileOutputStream(destinationFile);
    byte[] buffer = new byte[4096];
    int bytesRead;
    while ((bytesRead = source.read(buffer)) != -1) {
      destination.write(buffer, 0, bytesRead);
    }
    source.close();
    destination.close();
  }

  public static void copyDirectory(File sourceDirectory, File destinationDirectory, boolean force) throws IOException {
    if (sourceDirectory.isDirectory()) {
      if (!destinationDirectory.exists()) {
        destinationDirectory.mkdir();
      }
      for (String child : sourceDirectory.list()) {
        FileUtil.copyDirectory(new File(sourceDirectory, child), new File(destinationDirectory, child), force);
      }
    }
    else {
      FileUtil.copyFile(sourceDirectory, destinationDirectory, force);
    }
  }

  public static File createHtmlTempFile(String data) throws IOException {
    File file = File.createTempFile("page", ".html");
    FileWriter writer = new FileWriter(file);
    writer.write(data);
    writer.flush();
    writer.close();
    return file;
  }

  static {
    mimeTypes.put("application/acrobat", "pdf");
    mimeTypes.put("application/designspace", "file");
    mimeTypes.put("application/dia", "image");
    mimeTypes.put("application/excel", "xls");
    mimeTypes.put("application/java", "text");
    mimeTypes.put("application/java-archive", "zip");
    mimeTypes.put("application/mathematica", "text");
    mimeTypes.put("application/ms-excel", "xls");
    mimeTypes.put("application/mspowerpoint", "ppt");
    mimeTypes.put("application/msword", "doc");
    mimeTypes.put("application/octet-stream", "file");
    mimeTypes.put("application/octetstream", "file");
    mimeTypes.put("application/pdf", "pdf");
    mimeTypes.put("application/postscript", "pdf");
    mimeTypes.put("application/powerpoint", "ppt");
    mimeTypes.put("application/rar", "zip");
    mimeTypes.put("application/rtf", "doc");
    mimeTypes.put("application/save-as", "file");
    mimeTypes.put("application/stream", "file");
    mimeTypes.put("application/vnd.google-earth.kml+xml", "text");
    mimeTypes.put("application/vnd.mindjet.mindmanager", "file");
    mimeTypes.put("application/vnd.ms-excel", "xls");
    mimeTypes.put("application/vnd.ms-powerpoint", "ppt");
    mimeTypes.put("application/vnd.ms-project", "file");
    mimeTypes.put("application/vnd.ms-publisher", "file");
    mimeTypes.put("application/vnd.ms-word.document.macroEnabled.12", "doc");
    mimeTypes.put("application/vnd.oasis.opendocument.graphics", "image");
    mimeTypes.put("application/vnd.oasis.opendocument.presentation", "odp");
    mimeTypes.put("application/vnd.oasis.opendocument.spreadsheet", "ods");
    mimeTypes.put("application/vnd.oasis.opendocument.text", "odt");
    mimeTypes.put("application/vnd.openxmlformats-officedocument.presentationml.presentation", "ppt");
    mimeTypes.put("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", "xls");
    mimeTypes.put("application/vnd.openxmlformats-officedocument.wordprocessingml.document", "doc");
    mimeTypes.put("application/vnd.rn-realmedia", "video");
    mimeTypes.put("application/vnd.sun.xml.draw", "image");
    mimeTypes.put("application/vnd.sun.xml.impress", "odp");
    mimeTypes.put("application/vnd.sun.xml.math", "text");
    mimeTypes.put("application/vnd.sun.xml.writer", "odt");
    mimeTypes.put("application/vnd.visio", "file");
    mimeTypes.put("application/x-bzip", "zip");
    mimeTypes.put("application/x-compressed", "zip");
    mimeTypes.put("application/x-compressed-tar", "zip");
    mimeTypes.put("application/x-endnote-library", "file");
    mimeTypes.put("application/x-gzip", "zip");
    mimeTypes.put("application/x-ms-word", "doc");
    mimeTypes.put("application/x-msdos-program", "text");
    mimeTypes.put("application/x-msdownload", "file");
    mimeTypes.put("application/x-msword", "doc");
    mimeTypes.put("application/x-octetstream", "file");
    mimeTypes.put("application/x-pdf", "pdf");
    mimeTypes.put("application/x-powerpoint", "ppt");
    mimeTypes.put("application/x-rar", "zip");
    mimeTypes.put("application/x-rar-compressed", "zip");
    mimeTypes.put("application/x-secure-container", "file");
    mimeTypes.put("application/x-sh", "txt");
    mimeTypes.put("application/x-shockwave-flash", "video");
    mimeTypes.put("application/x-tar", "zip");
    mimeTypes.put("application/x-tex", "text");
    mimeTypes.put("application/x-unknown", "file");
    mimeTypes.put("application/x-unknown-application-msword", "doc");
    mimeTypes.put("application/x-unknown-application-octet-stream", "file");
    mimeTypes.put("application/x-unknown-application-pdf", "pdf");
    mimeTypes.put("application/x-unknown-application-vnd.ms-powerpoint", "ppt");
    mimeTypes.put("application/x-unknown-application-x-unknown-application-msword", "doc");
    mimeTypes.put("application/x-unknown-application-x-unknown-application-octet-stream", "file");
    mimeTypes.put("application/x-unknown-application-x-unknown-application-pdf", "pdf");
    mimeTypes.put("application/x-unknown-application-x-unknown-video-x-ms-wmv", "video");
    mimeTypes.put("application/x-webarchive", "zip");
    mimeTypes.put("application/x-zip", "zip");
    mimeTypes.put("application/x-zip-compressed", "zip");
    mimeTypes.put("application/zip", "zip");
    mimeTypes.put("applications/pdf", "pdf");
    mimeTypes.put("archive/zip", "zip");
    mimeTypes.put("binary/octet-stream", "file");
    mimeTypes.put("message/rfc822", "text");
    mimeTypes.put("multipart/appledouble", "file");
    mimeTypes.put("multipart/form-data", "file");
    mimeTypes.put("other/pdf", "pdf");
    mimeTypes.put("audio", "audio");
    mimeTypes.put("image", "image");
    mimeTypes.put("text", "text");
    mimeTypes.put("video", "video");
  }
}
