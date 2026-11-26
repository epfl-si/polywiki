/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.util;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.UnsupportedEncodingException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;

import jakarta.servlet.ServletRequest;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.jsp.PageContext;

/**
 * HTTP/servlet helpers: URL building, request inspection, cookies.
 *
 * Phase 0 of the Appilis ejection: faithful port of
 * com.appilis.core.util.HttpUtil (binary-only libs/appilis-latest.jar),
 * API-identical so call sites can be migrated mechanically. The one remaining
 * Appilis dependency is com.appilis.core.system.Config for the site encoding
 * (appilis.site.encoding = ISO-8859-1); it is swapped to the polywiki Config
 * facade in phase 4, together with every other Config call site.
 */
public class HttpUtil {

  private HttpUtil() {
  }

  public static String encode(String string) {
    try {
      return URLEncoder.encode(string, com.appilis.core.system.Config.get("appilis.site.encoding"));
    }
    catch (UnsupportedEncodingException e) {
      throw new RuntimeException(e);
    }
  }

  public static String encode(String string, String encoding) {
    try {
      return URLEncoder.encode(string, encoding);
    }
    catch (UnsupportedEncodingException e) {
      throw new RuntimeException(e);
    }
  }

  public static String encodeUriComponent(String string) {
    return HttpUtil.encode(string).replaceAll("\\+", "%20").replaceAll("\\%21", "!").replaceAll("\\%27", "'")
        .replaceAll("\\%28", "(").replaceAll("\\%29", ")").replaceAll("\\%7E", "~");
  }

  public static String encodeUriComponent(String string, String encoding) {
    return HttpUtil.encode(string, encoding).replaceAll("\\+", "%20").replaceAll("\\%21", "!").replaceAll("\\%27", "'")
        .replaceAll("\\%28", "(").replaceAll("\\%29", ")").replaceAll("\\%7E", "~");
  }

  public static String post(String theUrl, Map<String, String> parametersMap) throws IOException {
    URL url = new URL(theUrl);
    HttpURLConnection connection = (HttpURLConnection) url.openConnection();
    connection.setRequestMethod("POST");
    connection.setDoOutput(true);
    OutputStream out = connection.getOutputStream();
    StringBuilder temp = new StringBuilder();
    for (String key : parametersMap.keySet()) {
      String value = parametersMap.get(key);
      temp.append(key).append("=").append(value).append("&");
    }
    String parameters = StringUtil.removeLastChar(temp.toString());
    out.write(parameters.getBytes());
    out.flush();
    out.close();
    BufferedReader in = new BufferedReader(new InputStreamReader(connection.getInputStream()));
    String line = in.readLine();
    StringBuilder result = new StringBuilder();
    while (line != null) {
      result.append(line);
      result.append("\n");
      line = in.readLine();
    }
    in.close();
    return StringUtil.removeLastChar(result.toString());
  }

  public static String decode(String string) {
    return HttpUtil.decode(string, com.appilis.core.system.Config.get("appilis.site.encoding"));
  }

  public static String decode(String string, String encoding) {
    try {
      return URLDecoder.decode(string, encoding);
    }
    catch (UnsupportedEncodingException e) {
      throw new RuntimeException(e);
    }
  }

  public static String addParameterToUrl(String url, String parameterName, String parameterValue, String anchor,
      boolean escapeAmpersand) {
    int questionMark = url.indexOf('?');
    if (questionMark == -1) {
      return url + "?" + parameterName + "=" + HttpUtil.encode(parameterValue);
    }
    String base = url.substring(0, questionMark);
    String queryString = url.substring(questionMark + 1);
    Object[] parameters = queryString.split("&");
    Arrays.sort(parameters);
    StringBuilder buffer = new StringBuilder();
    buffer.append(base);
    int count = 0;
    for (Object parameter : parameters) {
      String[] parameterData = ((String) parameter).split("=");
      if (parameterData[0].equals(parameterName) || parameterData.length != 2) {
        continue;
      }
      if (count == 0) {
        buffer.append("?");
      }
      else {
        buffer.append("&");
      }
      buffer.append(parameterData[0]);
      buffer.append("=");
      buffer.append(parameterData[1]);
      ++count;
    }
    if (count == 0) {
      buffer.append("?").append(parameterName).append("=").append(HttpUtil.encode(parameterValue));
    }
    else {
      buffer.append("&").append(parameterName).append("=").append(HttpUtil.encode(parameterValue));
    }
    if (anchor != null) {
      buffer.append("#").append(anchor);
    }
    String result = HttpUtil.cleanUrl(buffer.toString());
    if (escapeAmpersand) {
      return result.replace("&", "&amp;");
    }
    return result;
  }

  public static String removeParameterFromUrl(String url, String parameterToRemove, String anchor,
      boolean escapeAmpersand) {
    int questionMark = url.indexOf('?');
    if (questionMark == -1) {
      return url;
    }
    String base = url.substring(0, questionMark);
    String queryString = url.substring(questionMark + 1);
    Object[] parameters = queryString.split("&");
    Arrays.sort(parameters);
    StringBuilder buffer = new StringBuilder();
    buffer.append(base);
    int count = 0;
    for (Object parameter : parameters) {
      String parameterAsString = (String) parameter;
      String[] parameterData;
      if (parameterAsString.equals(parameterToRemove)) {
        continue;
      }
      parameterData = parameterAsString.split("=");
      if (parameterData[0].equals(parameterToRemove) || parameterData.length != 2) {
        continue;
      }
      if (count == 0) {
        buffer.append("?");
      }
      else {
        buffer.append("&");
      }
      buffer.append(parameterData[0]);
      buffer.append("=");
      buffer.append(parameterData[1]);
      ++count;
    }
    if (anchor != null) {
      buffer.append("#").append(anchor);
    }
    String result = HttpUtil.cleanUrl(buffer.toString());
    if (escapeAmpersand) {
      return result.replace("&", "&amp;");
    }
    return result;
  }

  public static String removeParameterFromQueryString(String queryString, String toRemove, String anchor,
      boolean escapeAmpersand) {
    if (queryString == null) {
      return null;
    }
    Object[] parameters = queryString.split("&");
    Arrays.sort(parameters);
    StringBuilder buffer = new StringBuilder();
    for (Object parameter : parameters) {
      String parameterAsString = (String) parameter;
      String[] parameterData;
      if (parameterAsString.equals(toRemove)) {
        continue;
      }
      parameterData = parameterAsString.split("=");
      if (parameterData[0].equals(toRemove) || parameterData.length != 2) {
        continue;
      }
      buffer.append(parameterData[0]);
      buffer.append("=");
      buffer.append(parameterData[1]);
      buffer.append("&");
    }
    int length = buffer.toString().length();
    if (length > 0) {
      buffer.deleteCharAt(length - 1);
    }
    if (anchor != null) {
      buffer.append("#").append(anchor);
    }
    String result = HttpUtil.cleanUrl(buffer.toString());
    if (escapeAmpersand) {
      return result.replace("&", "&amp;");
    }
    return result;
  }

  public static String getForwardedRequestUri(HttpServletRequest request, boolean includeQueryString) {
    String uri = (String) request.getAttribute("jakarta.servlet.forward.request_uri");
    String queryString = (String) request.getAttribute("jakarta.servlet.forward.query_string");
    if (queryString == null) {
      return uri;
    }
    if (includeQueryString) {
      return uri + "?" + queryString;
    }
    return uri;
  }

  public static String getRequestUrl(HttpServletRequest request) {
    String queryString = request.getQueryString();
    if (queryString != null) {
      return request.getRequestURI() + "?" + queryString;
    }
    return request.getRequestURI();
  }

  public static String getRequestBody(HttpServletRequest request) throws IOException {
    String line;
    BufferedReader reader = request.getReader();
    StringBuilder body = new StringBuilder();
    while ((line = reader.readLine()) != null) {
      body.append(line);
    }
    return body.toString();
  }

  public static String cleanUrl(String url) {
    if (url == null) {
      return null;
    }
    int length = url.length();
    StringBuilder result = new StringBuilder(length);
    for (int i = 0; i < length; ++i) {
      char current = url.charAt(i);
      if (current == '<' || current == '>' || current == '\"') {
        continue;
      }
      result.append(current);
    }
    return result.toString();
  }

  public static String cleanQueryString(String queryString, String[] toRemove, boolean removeDuplicates) {
    if (queryString == null) {
      return null;
    }
    TreeMap<String, Object> orderedParameters = new TreeMap<String, Object>();
    HashMap<String, Object> parameterNames = new HashMap<String, Object>();
    for (String parameter : queryString.split("&")) {
      String[] parameterData = parameter.split("=");
      if (parameterData.length < 2 || "0".equals(parameterData[1])
          || toRemove != null && ArrayUtil.contains(parameterData[0], toRemove)
          || removeDuplicates && parameterNames.containsKey(parameterData[0])) {
        continue;
      }
      orderedParameters.put(parameter, null);
      parameterNames.put(parameterData[0], null);
    }
    StringBuilder result = new StringBuilder();
    int i = 0;
    for (String key : orderedParameters.keySet()) {
      result.append(key);
      if (i != orderedParameters.size() - 1) {
        result.append("&");
      }
      ++i;
    }
    return HttpUtil.cleanUrl(result.toString());
  }

  public static String getReferer(HttpServletRequest request) {
    String referer = request.getHeader("Referer");
    if (referer == null) {
      return null;
    }
    return StringUtil.url(referer);
  }

  public static String getRefererUri(HttpServletRequest request) {
    try {
      String referer = request.getHeader("Referer");
      if (referer == null) {
        return null;
      }
      referer = referer.substring(referer.indexOf("://") + 3);
      referer = referer.substring(referer.indexOf('/'));
      return StringUtil.url(referer);
    }
    catch (Exception e) {
      return null;
    }
  }

  public static String getUserAgent(HttpServletRequest request) {
    String userAgent = request.getHeader("User-Agent");
    if (Check.isEmpty(userAgent)) {
      return null;
    }
    return StringUtil.alphanumeric(userAgent, " /.(); _-,", 150);
  }

  public static String getIp(HttpServletRequest request) {
    String result = request.getRemoteAddr();
    String forwarded = request.getHeader("X-Forwarded-For");
    if (forwarded != null) {
      forwarded = StringUtil.alphanumeric(forwarded, "., ");
      result = result + " (" + forwarded + ")";
    }
    return result;
  }

  public static String getParameter(ServletRequest request, String parameterName, String defaultValue) {
    String value = request.getParameter(parameterName);
    if (value == null || value.trim().equals("")) {
      return defaultValue;
    }
    return value;
  }

  public static Map<String, String> queryStringToParameters(String queryString) {
    HashMap<String, String> parameters = new HashMap<String, String>();
    if (Check.isEmpty(queryString)) {
      return parameters;
    }
    for (String nameAndValue : queryString.split("&")) {
      if (nameAndValue.indexOf('=') == -1) {
        continue;
      }
      String name = nameAndValue.substring(0, nameAndValue.indexOf('='));
      String value = nameAndValue.substring(nameAndValue.indexOf('=') + 1);
      parameters.put(name, HttpUtil.decode(value));
    }
    return parameters;
  }

  public static int intAttribute(PageContext context, String attribute, int defaultValue) {
    Object value = context.findAttribute(attribute);
    if (value == null) {
      return defaultValue;
    }
    return NumberUtil.parseInt(value.toString(), defaultValue);
  }

  public static boolean booleanAttribute(PageContext context, String attribute, boolean defaultValue) {
    Object value = context.findAttribute(attribute);
    if (value == null) {
      return defaultValue;
    }
    return Boolean.parseBoolean(value.toString());
  }

  public static String stringAttribute(HttpServletRequest request, String attribute) {
    Object value = request.getAttribute(attribute);
    if (value == null) {
      return null;
    }
    return value.toString();
  }

  public static String getParameterUndecoded(HttpServletRequest request, String name) {
    try {
      String queryString = request.getQueryString();
      if (Check.isEmpty(queryString)) {
        return null;
      }
      for (String s : queryString.split("&")) {
        if (!s.startsWith(name + "=")) {
          continue;
        }
        String[] values = s.split("=");
        return values[1];
      }
      return null;
    }
    catch (Exception e) {
      return null;
    }
  }

  public static String[] getParameterValuesUndecoded(HttpServletRequest request, String name) {
    try {
      ArrayList<String> result = new ArrayList<String>();
      String queryString = request.getQueryString();
      if (Check.isEmpty(queryString)) {
        return null;
      }
      for (String s : queryString.split("&")) {
        if (!s.startsWith(name + "=")) {
          continue;
        }
        String[] values = s.split("=");
        result.add(values[1]);
      }
      return result.toArray(new String[0]);
    }
    catch (Exception e) {
      return null;
    }
  }

  public static Map<String, Object> parametersMap(HttpServletRequest request, boolean removeHtmlTags, boolean trim) {
    HashMap<String, Object> values = new HashMap<String, Object>();
    Enumeration<?> parameters = request.getParameterNames();
    while (parameters.hasMoreElements()) {
      String parameter = (String) parameters.nextElement();
      String[] parameterValues = request.getParameterValues(parameter);
      if (trim) {
        for (int i = 0; i < parameterValues.length; ++i) {
          parameterValues[i] = parameterValues[i].trim();
        }
      }
      if (removeHtmlTags) {
        for (int i = 0; i < parameterValues.length; ++i) {
          parameterValues[i] = StringUtil.removeHtmlTags(parameterValues[i]);
        }
      }
      if (parameterValues == null) {
        values.put(parameter, null);
        continue;
      }
      if (parameterValues.length > 1) {
        values.put(parameter, parameterValues);
        continue;
      }
      values.put(parameter, parameterValues[0]);
    }
    return values;
  }

  public static Map<String, String> parametersMap(HttpServletRequest request, String[] parameters, boolean stripHtml) {
    HashMap<String, String> values = new HashMap<String, String>();
    for (String parameter : parameters) {
      String[] parameterValues = request.getParameterValues(parameter);
      if (parameterValues == null) {
        values.put(parameter, null);
        continue;
      }
      if (parameterValues.length > 1) {
        values.put(parameter, HttpUtil.parameterValuesToEnumString(parameterValues));
        continue;
      }
      if (stripHtml) {
        values.put(parameter, StringUtil.removeHtmlTags(parameterValues[0]));
        continue;
      }
      values.put(parameter, parameterValues[0]);
    }
    return values;
  }

  public static Map<String, String> parametersMapSingle(HttpServletRequest request, boolean removeHtmlTags, boolean trim) {
    HashMap<String, String> values = new HashMap<String, String>();
    Enumeration<?> parameters = request.getParameterNames();
    while (parameters.hasMoreElements()) {
      String parameter = (String) parameters.nextElement();
      String[] parameterValues = request.getParameterValues(parameter);
      if (trim) {
        for (int i = 0; i < parameterValues.length; ++i) {
          parameterValues[i] = parameterValues[i].trim();
        }
      }
      if (removeHtmlTags) {
        for (int i = 0; i < parameterValues.length; ++i) {
          parameterValues[i] = StringUtil.removeHtmlTags(parameterValues[i]);
        }
      }
      if (parameterValues == null) {
        values.put(parameter, null);
        continue;
      }
      values.put(parameter, parameterValues[0]);
    }
    return values;
  }

  public static Cookie getCookie(HttpServletRequest request, String cookieName) {
    Cookie[] cookies = request.getCookies();
    if (cookies == null) {
      return null;
    }
    for (Cookie cookie : cookies) {
      if (!cookieName.equals(cookie.getName())) {
        continue;
      }
      return cookie;
    }
    return null;
  }

  public static String getCookieValue(HttpServletRequest request, String cookieName) {
    Cookie cookie = HttpUtil.getCookie(request, cookieName);
    if (cookie == null) {
      return null;
    }
    return cookie.getValue();
  }

  public static String parameterValuesToEnumString(String[] parameterValues) {
    HashMap<Integer, Object> parameterMap = new HashMap<Integer, Object>();
    int max = 0;
    for (String parameterValue : parameterValues) {
      int value = Integer.parseInt(parameterValue);
      if (value > max) {
        max = value;
      }
      parameterMap.put(value, null);
    }
    StringBuilder result = new StringBuilder(max);
    for (int i = 1; i <= max; ++i) {
      if (parameterMap.containsKey(i)) {
        result.append('1');
        continue;
      }
      result.append('0');
    }
    return result.toString();
  }

  public static String getDebugInfo(HttpServletRequest request, Exception e) {
    StringBuilder result = new StringBuilder();
    result.append("\n==========================================\n");
    result.append(e.getClass().getName()).append(" : ").append(e.getMessage()).append("\n");
    result.append("==========================================\n");
    result.append(HttpUtil.getDebugInfo(request));
    return result.toString();
  }

  public static String getDebugInfo(HttpServletRequest request) {
    String attribute;
    Enumeration<String> attributes;
    StringBuilder result = new StringBuilder();
    result.append("==========================================\n");
    result.append("Request\n");
    result.append("==========================================\n");
    result.append("Method : ").append(request.getMethod()).append("\n");
    result.append("Forwarded request : ").append(HttpUtil.getForwardedRequestUri(request, true)).append("\n");
    result.append("RequestURI : ").append(request.getRequestURI()).append("\n");
    result.append("RequestURL : ").append(request.getRequestURL()).append("\n");
    result.append("QueryString : ").append(request.getQueryString()).append("\n");
    result.append("RequestedSessionId : ").append(request.getRequestedSessionId()).append("\n");
    result.append("AuthType : ").append(request.getAuthType()).append("\n");
    result.append("CharacterEncoding : ").append(request.getCharacterEncoding()).append("\n");
    result.append("ContentLength : ").append(request.getContentLength()).append("\n");
    result.append("ContentType : ").append(request.getContentType()).append("\n");
    result.append("==========================================\n");
    result.append("User\n");
    result.append("==========================================\n");
    result.append("UserPrincipal : ").append(request.getUserPrincipal()).append("\n");
    result.append("RemoteAddr : ").append(request.getRemoteAddr()).append("\n");
    result.append("RemoteUser : ").append(request.getRemoteUser()).append("\n");
    result.append("==========================================\n");
    result.append("Parameters\n");
    result.append("==========================================\n");
    Enumeration<String> parameters = request.getParameterNames();
    while (parameters.hasMoreElements()) {
      String parameter = parameters.nextElement();
      result.append(parameter).append(" = ").append(request.getParameter(parameter)).append("\n");
    }
    HttpSession session = request.getSession(false);
    if (session != null) {
      try {
        result.append("==========================================\n");
        result.append("Session\n");
        result.append("==========================================\n");
        result.append("Id : ").append(session.getId()).append("\n");
        result.append("CreationTime : ").append(new Date(session.getCreationTime())).append("\n");
        result.append("LastAccessedTime : ").append(new Date(session.getLastAccessedTime())).append("\n");
        result.append("MaxInactiveInterval : ").append(session.getMaxInactiveInterval()).append("\n");
        result.append("ServletContext : ").append(session.getServletContext()).append("\n");
        result.append("====================\n");
        result.append("Session attributes\n");
        result.append("====================\n");
        attributes = session.getAttributeNames();
        while (attributes.hasMoreElements()) {
          attribute = attributes.nextElement();
          result.append(attribute).append(" = ").append(request.getAttribute(attribute)).append("\n");
        }
      }
      catch (Exception e) {
        result.append("ERROR : could not get session informations : ").append(e.getMessage());
      }
    }
    result.append("==========================================\n");
    result.append("Request attributes\n");
    result.append("==========================================\n");
    attributes = request.getAttributeNames();
    while (attributes.hasMoreElements()) {
      attribute = attributes.nextElement();
      result.append(attribute).append(" = ").append(request.getAttribute(attribute)).append("\n");
    }
    result.append("==========================================\n");
    result.append("Cookies\n");
    result.append("==========================================\n");
    Cookie[] cookies = request.getCookies();
    if (cookies == null) {
      result.append("None\n");
    }
    else {
      for (Cookie cookie : cookies) {
        result.append("name = ").append(cookie.getName()).append(", ");
        result.append("value = ").append(cookie.getValue()).append(", ");
        result.append("comment = ").append(cookie.getComment()).append(", ");
        result.append("domain = ").append(cookie.getDomain()).append(", ");
        result.append("maxAge = ").append(cookie.getMaxAge()).append(", ");
        result.append("path = ").append(cookie.getPath()).append(", ");
        result.append("secure = ").append(cookie.getSecure()).append(", ");
        result.append("version = ").append(cookie.getVersion()).append("\n");
      }
    }
    result.append("==========================================\n");
    result.append("HTTP Headers\n");
    result.append("==========================================\n");
    Enumeration<String> headers = request.getHeaderNames();
    while (headers.hasMoreElements()) {
      String header = headers.nextElement();
      result.append(header).append(" = ").append(request.getHeader(header)).append("\n");
    }
    result.append("==========================================\n");
    result.append("Server :\n");
    result.append("==========================================\n");
    result.append("ContextPath : ").append(request.getContextPath()).append("\n");
    result.append("PathInfo : ").append(request.getPathInfo()).append("\n");
    result.append("PathTranslated : ").append(request.getPathTranslated()).append("\n");
    result.append("Protocol : ").append(request.getProtocol()).append("\n");
    result.append("Scheme : ").append(request.getScheme()).append("\n");
    result.append("ServerName : ").append(request.getServerName()).append("\n");
    result.append("ServerPort : ").append(request.getServerPort()).append("\n");
    result.append("ServletPath : ").append(request.getServletPath()).append("\n");
    return result.toString();
  }

  public static String removeLastUrlUnmeaningfulChar(String url) {
    if (url.endsWith("/") || url.endsWith("?")) {
      return StringUtil.removeLastChar(url);
    }
    return url;
  }

  public static String getUrlContent(String url) throws Exception {
    String line;
    HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
    int responseCode = connection.getResponseCode();
    if (responseCode != 200) {
      throw new Exception("Error for URL : " + url + " response code is " + responseCode);
    }
    StringBuilder result = new StringBuilder();
    BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
    while ((line = reader.readLine()) != null) {
      result.append(line);
    }
    reader.close();
    connection.disconnect();
    return result.toString();
  }

  public static void checkUrl(String url, String[] errorMessages) throws Exception {
    String line;
    HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
    int responseCode = connection.getResponseCode();
    if (responseCode != 200) {
      throw new Exception("Error for URL : " + url + " response code is " + responseCode);
    }
    BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
    while ((line = reader.readLine()) != null) {
      for (String errorMessage : errorMessages) {
        if (line.indexOf(errorMessage) == -1) {
          continue;
        }
        throw new Exception("Error for URL " + url);
      }
    }
    reader.close();
    connection.disconnect();
  }
}
