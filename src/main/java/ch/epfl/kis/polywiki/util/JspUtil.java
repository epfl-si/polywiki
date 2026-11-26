/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.util;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.commons.beanutils.BeanUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import jakarta.servlet.ServletRequest;
import jakarta.servlet.jsp.PageContext;

/**
 * Minimal ${object.property} EL expansion inside strings held in request
 * attributes (used by the view layer, not the JSP EL engine itself).
 *
 * Phase 0 of the Appilis ejection: faithful port of
 * com.appilis.core.util.JspUtil (binary-only libs/appilis-latest.jar),
 * API-identical so call sites can be migrated mechanically.
 */
public class JspUtil {

  private static final Logger _log = LoggerFactory.getLogger(JspUtil.class);
  private static final Pattern EL_PATTERN = Pattern.compile("(\\$\\{[a-zA-Z0-9.]*\\}*)");

  private JspUtil() {
  }

  public static String parseEl(PageContext pageContext, String string) {
    Matcher matcher = EL_PATTERN.matcher(string);
    StringBuffer result = new StringBuffer();
    while (matcher.find()) {
      JspUtil.replaceEl(pageContext.getRequest(), matcher, result);
    }
    matcher.appendTail(result);
    return result.toString();
  }

  public static String parseEl(ServletRequest request, String string) {
    Matcher matcher = EL_PATTERN.matcher(string);
    StringBuffer result = new StringBuffer();
    while (matcher.find()) {
      JspUtil.replaceEl(request, matcher, result);
    }
    matcher.appendTail(result);
    return result.toString();
  }

  private static void replaceEl(ServletRequest request, Matcher matcher, StringBuffer result) {
    String group = matcher.group();
    String expression = group.substring(2, group.length() - 1);
    int point = expression.indexOf('.');
    if (point == -1) {
      Object attribute = request.getAttribute(expression);
      if (attribute != null) {
        matcher.appendReplacement(result, attribute.toString());
      }
      return;
    }
    String objectName = expression.substring(0, point);
    Object object = request.getAttribute(objectName);
    if (object == null) {
      _log.error("Cannot find object named " + objectName);
      return;
    }
    String property = expression.substring(point + 1);
    try {
      String replacement = BeanUtils.getSimpleProperty(object, property);
      matcher.appendReplacement(result, replacement);
    }
    catch (Exception e) {
      _log.error("Error getting property " + property + " for object " + objectName + " : " + e.getMessage());
    }
  }
}
