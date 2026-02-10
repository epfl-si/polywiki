/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.service;

import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.model.file.*;

import jakarta.servlet.http.*;
import java.io.*;
import java.util.*;

/**
 * IFileService
 */
public interface IFileService
{
  /**
   * The allowed chars for file and directory names
   * (as a complement to alphanumeric chars).
   */
  public static String ALLOWED_CHARS = " _'+-()[].";

  /**
   * Creates the Wiki root directory.
   *
   * @param wiki the Wiki.
   */
  public void createRoot(Wiki wiki) throws IOException;

  /**
   * Moves the Wiki root directory.
   *
   * @param oldName the old name.
   * @param newName the new name.
   */
  public void moveRoot(String oldName, String newName) throws IOException;

  /**
   * Deletes the Wiki root directory.
   *
   * @param wiki the Wiki.
   */
  public void deleteRoot(Wiki wiki) throws IOException;

  /**
   * Returns the URL for the given Wiki and path.
   *
   * @param wiki the Wiki.
   * @param path the path.
   * @return the URL for the given Wiki and path.
   */
  public String getUrl(Wiki wiki, String path);

  /**
   * Returns the AppFile (can be a file or a directory)
   * for the given Wiki and path.
   *
   * @param wiki the Wiki.
   * @param path the path.
   * @return the AppFile for the given Wiki and path.
   * @throws java.io.IOException on IO error.
   */
  public AppFile get(Wiki wiki, String path) throws IOException;

  /**
   * Cleans the given path by removing unwanted characters.
   *
   * @param path the path.
   * @return the path cleaned.
   */
  public String cleanPath(String path);

  /**
   * Returns the given path as an InputStream.
   *
   * @param wiki the Wiki.
   * @param path the path.
   * @return the given path as an InputStream.
   * @throws java.io.IOException on error.
   */
  public InputStream getInputStream(Wiki wiki, String path) throws IOException;

  /**
   * Returns the working path from the given Request.
   *
   * @param request the Request.
   * @return the working path from the given Request.
   */
  public String getWorkingPath(HttpServletRequest request) throws IOException;

  /**
   * Returns the selected paths from the given Request.
   *
   * @param request the Request.
   * @return the selected paths from the given Request.
   */
  public String[] getSelectedPaths(HttpServletRequest request);

  /**
   * Asserts that the given URL is not the root URL.
   * We should not be managing (deleting / renaming, etc.)
   * the root URL.
   *
   * @param url the URL to check.
   */
  public void assertNotRootUrl(String url);

  /**
   * Asserts that the given URL is not the given Wiki
   * root URL.
   *
   * @param wiki the Wiki.
   * @param url the URL to check.
   */
  public void assertNotRootUrl(Wiki wiki, String url);

  /**
   * Returns the proxy URL for the given path.
   *
   * @param wiki the Wiki.
   * @param path the path.
   * @return the proxy URL.
   */
  public String getProxyUrl(Wiki wiki, String path);

  /**
   * Returns the server root URL.
   *
   * @return the server root URL.
   */
  public String getServerRootUrl();

  /**
   * Returns the path at the given base path, with the given
   * suffix appended. The suffix will be URL encoded.
   *
   * @param base the base path.
   * @param suffix the suffix.
   * @throws java.io.IOException on IO error.
   */
  public String getPath(String base, String suffix) throws IOException;

  /**
   * Deletes the given path on the given Wiki.
   *
   * @param wiki the Wiki.
   * @param path the path.
   */
  public void delete(Wiki wiki, String path) throws IOException;

  /**
   * Returns true if the given path on the given Wiki exists.
   *
   * @param wiki the Wiki.
   * @param path the path.
   */
  public boolean exists(Wiki wiki, String path) throws IOException;

  /**
   * Returns the AppFiles at the given path. The directories are listed
   * first, then the files. All are ordered alphabetically, case
   * insensitive. The path itself is not returned.
   *
   * @param wiki the Wiki.
   * @param path the path.
   * @return the AppFiles at the given path.
   * @throws java.io.IOException on IO error.
   */
  public List<AppFile> list(Wiki wiki, String path) throws IOException;

  /**
   * Returns the directories at the given path, ordered alphabetically,
   * case insensitive.
   *
   * @param wiki the Wiki.
   * @param path the path.
   * @return the directories at the given path.
   * @throws java.io.IOException on IO error.
   */
  public List<AppFile> listDirectories(Wiki wiki, String path) throws IOException;

  /**
   * Move the given source to the given destination.
   *
   * @param wiki the Wiki.
   * @param from the source path.
   * @param to the destination path.
   * @throws java.io.IOException on IO error.
   */
  public void move(Wiki wiki, String from, String to) throws IOException;

  /**
   * Puts the given data at the given path.
   *
   * @param wiki the Wiki.
   * @param path the path.
   * @param data the data.
   * @throws java.io.IOException on IO error.
   */
  public void put(Wiki wiki, String path, byte[] data) throws IOException;

  /**
   * Creates the directory at the given path.
   *
   * @param wiki the Wiki.
   * @param path the path.
   * @throws java.io.IOException on IO error.
   */
  public void createDirectory(Wiki wiki, String path) throws IOException;

  /**
   * Encodes the given name.
   *
   * @param name the name to encode.
   * @throws java.io.IOException on IO error.
   */
  public String encode(String name) throws IOException;

  /**
   * Copy the given source path to the given destination path.
   *
   * @param wiki the Wiki.
   * @param source the source path.
   * @param destination the destination path.
   * @throws java.io.IOException on IO error.
   */
  public void copy(Wiki wiki, String source, String destination) throws IOException;

  /**
   * Cleans the given file name.
   *
   * @param name the name.
   * @return the file name cleaned.
   */
  public String cleanFileName(String name);
}