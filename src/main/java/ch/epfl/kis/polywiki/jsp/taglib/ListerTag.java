/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.jsp.taglib;

import java.io.IOException;

import jakarta.servlet.jsp.JspException;
import jakarta.servlet.jsp.JspWriter;

/**
 * Value holder for the child lister tags: reads the count, limit and sort
 * (the "a6Sort" attribute, a {@link ch.epfl.kis.polywiki.datastore.Sort}
 * since the typed-sort refactor, rendered through toString()) from the page
 * context and exposes them plus the paging parameters to
 * {@link ListerHeaderTag}, {@link ListerSelectAllHeaderTag} and
 * {@link ListerPagesTag}. Phase 5 of the Appilis ejection: faithful port of
 * com.appilis.core.jsp.taglib.ListerTag.
 */
public class ListerTag extends AbstractBodyTag {

  public static final String HTML_ANCHOR = "lister";

  private String _sortDefault;
  private long _count;
  private String _path;
  private boolean _useAnchor = true;
  private String _pageParameter = "page";
  private String _sortParameter = "sort";
  private int _limit = 20;
  private int _headers = 0;

  @Override
  public int doStartTag(JspWriter out) throws IOException, JspException {
    _headers = 0;
    return 2;
  }

  public String getSortDefault() {
    Object sort = pageContext.findAttribute("a6Sort");
    if (sort != null) {
      return sort.toString();
    }
    return _sortDefault;
  }

  public void setSortDefault(String sortDefault) {
    _sortDefault = sortDefault;
  }

  public long getCount() {
    Object count = pageContext.findAttribute("a6Count");
    if (count != null) {
      return ((Number) count).longValue();
    }
    return _count;
  }

  public void setCount(long count) {
    _count = count;
  }

  public void setCount(int count) {
    _count = count;
  }

  public void setLimit(int limit) {
    _limit = limit;
  }

  public int getLimit() {
    Object limit = pageContext.findAttribute("a6Limit");
    if (limit != null) {
      return (Integer) limit;
    }
    return _limit;
  }

  public String getPath() {
    return _path;
  }

  public void setPath(String path) {
    _path = path;
  }

  public String getPageParameter() {
    return _pageParameter;
  }

  public void setPageParameter(String pageParameter) {
    _pageParameter = pageParameter;
  }

  public String getSortParameter() {
    return _sortParameter;
  }

  public void increaseHeaders() {
    _headers++;
  }

  public int getHeaders() {
    return _headers;
  }

  public void setSortParameter(String sortParameter) {
    _sortParameter = sortParameter;
  }

  public boolean getUseAnchor() {
    return _useAnchor;
  }

  public void setUseAnchor(boolean useAnchor) {
    _useAnchor = useAnchor;
  }
}
