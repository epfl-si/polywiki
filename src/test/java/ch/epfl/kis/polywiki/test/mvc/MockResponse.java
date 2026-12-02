/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.test.mvc;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.Collection;
import java.util.Locale;

import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;

/**
 * No-op HttpServletResponse, ported from the jar
 * com.appilis.core.mvc.test.MockResponse during the Appilis ejection
 * (phase 9); behavior unchanged.
 *
 * The jar original predates the servlet 3.1 - 6.0 APIs; the no-op methods
 * they added to the interface (status / header getters, setContentLengthLong)
 * are implemented here so the mock compiles against servlet-api 6.0.
 */
public class MockResponse implements HttpServletResponse {

  @Override
  public void addCookie(Cookie cookie) {
  }

  @Override
  public boolean containsHeader(String name) {
    return false;
  }

  @Override
  public String encodeURL(String url) {
    return null;
  }

  @Override
  public String encodeRedirectURL(String url) {
    return null;
  }

  @Override
  public void sendError(int status, String message) throws IOException {
  }

  @Override
  public void sendError(int status) throws IOException {
  }

  @Override
  public void sendRedirect(String location) throws IOException {
  }

  @Override
  public void setDateHeader(String name, long date) {
  }

  @Override
  public void addDateHeader(String name, long date) {
  }

  @Override
  public void setHeader(String name, String value) {
  }

  @Override
  public void addHeader(String name, String value) {
  }

  @Override
  public void setIntHeader(String name, int value) {
  }

  @Override
  public void addIntHeader(String name, int value) {
  }

  @Override
  public void setStatus(int status) {
  }

  @Override
  public String getCharacterEncoding() {
    return null;
  }

  @Override
  public String getContentType() {
    return null;
  }

  @Override
  public ServletOutputStream getOutputStream() throws IOException {
    return null;
  }

  @Override
  public PrintWriter getWriter() throws IOException {
    return null;
  }

  @Override
  public void setCharacterEncoding(String charset) {
  }

  @Override
  public void setContentLength(int len) {
  }

  @Override
  public void setContentType(String type) {
  }

  @Override
  public void setBufferSize(int size) {
  }

  @Override
  public int getBufferSize() {
    return 0;
  }

  @Override
  public void flushBuffer() throws IOException {
  }

  @Override
  public void resetBuffer() {
  }

  @Override
  public boolean isCommitted() {
    return false;
  }

  @Override
  public void reset() {
  }

  @Override
  public void setLocale(Locale locale) {
  }

  @Override
  public Locale getLocale() {
    return null;
  }

  @Override
  public int getStatus() {
    return 0;
  }

  @Override
  public String getHeader(String name) {
    return null;
  }

  @Override
  public Collection<String> getHeaders(String name) {
    return null;
  }

  @Override
  public Collection<String> getHeaderNames() {
    return null;
  }

  @Override
  public void setContentLengthLong(long length) {
  }
}
