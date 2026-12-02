/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.system.mvc.controller;

import java.util.List;

import ch.epfl.kis.polywiki.datastore.Sort;
import ch.epfl.kis.polywiki.util.Check;
import ch.epfl.kis.polywiki.util.NumberUtil;

/**
 * Paginated listing backed by the datastore (phase 1 of the Appilis ejection:
 * faithful port of com.appilis.core.mvc.controller.ListController). Sorts
 * travel as {@link Sort} tuples, from {@link #getSort()} down to the services.
 * The {@code ?sort=} request parameter and the (binary-only) IDatastoreService
 * members still speak the legacy {@code -column} wire format; {@link Sort}
 * owns its parsing and rendering.
 */
public class ListController extends Controller {

  public static final String VIEW_EMPTY = "empty";
  public static final String PARAMETER_SORT = "sort";
  public static final String PARAMETER_PAGE = "page";
  public static final String ATTRIBUTE_LIMIT = "a6Limit";
  public static final String ATTRIBUTE_SORT = "a6Sort";
  public static final int LIMIT_DEFAULT = 20;

  @Override
  public String securityCheck(Object object) throws Exception {
    return null;
  }

  @Override
  protected String getControllerType() {
    return "list";
  }

  @Override
  @SuppressWarnings("unchecked")
  public final String execute() throws Exception {
    String beforeExecute = this.beforeExecute();
    if (beforeExecute != null) {
      return beforeExecute;
    }
    String securityCheck = this.securityCheck(null);
    if (securityCheck != null) {
      return securityCheck;
    }
    Sort sort = this.getSort();
    int limit = this.getLimit();
    int offset = (NumberUtil.parseInt(this._request.getParameter(PARAMETER_PAGE), 1) - 1) * limit;
    List results = this.find(sort, offset, limit);
    int size = results.size();
    if (size == 0) {
      if (offset == 0) {
        return this.getEmptyView();
      }
      return this.page404();
    }
    long count = offset + size;
    if (size == limit) {
      count = this.count();
    }
    this.setAttribute(ATTRIBUTE_LIMIT, limit);
    // the (binary-only) ListerTag reads this attribute and renders it through
    // toString(), i.e. the wire format
    this.setAttribute(ATTRIBUTE_SORT, sort);
    this.setAttribute("a6Objects", results);
    this.setAttribute("a6Count", count);
    return this.getIndexView();
  }

  private String getEmptyView() {
    return VIEW_EMPTY;
  }

  protected Sort getSortDefault() {
    return this.meta().sort();
  }

  @SuppressWarnings("unchecked")
  protected List find(Sort sort, int offset, int limit) throws Exception {
    return _datastore.all(this.getObjectClass(), Sort.toWire(sort), offset, limit);
  }

  protected long count() throws Exception {
    return _datastore.count(this.getObjectClass());
  }

  protected int getLimit() {
    return 20;
  }

  public Sort getSort() {
    String unsafeSort = this.getUnsafeParameter(PARAMETER_SORT);
    if (Check.isEmpty(unsafeSort)) {
      return this.getSortDefault();
    }
    Sort sort = Sort.fromWire(unsafeSort);
    if (sort == null) {
      return this.getSortDefault();
    }
    return sort;
  }
}
