/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.datastore;

import ch.epfl.kis.polywiki.util.Check;

/**
 * An immutable sort specification: a column name and a direction.
 *
 * <p>Sorts travel through the layers as this typed value — from the route
 * metadata ({@code MetaValues.sort()}) through the list controllers down to
 * the services — and are only rendered into the wire format at the
 * boundaries: the {@code ?sort=} request parameter (parsed back by
 * {@code ListController}) and the (binary-only) {@code IDatastoreService}
 * members, whose sort parameters are Strings until phase 7. The wire format
 * is {@code column} for ascending and {@code -column} for descending, which
 * is also what the (binary-only) lister tags emit in their sort links.</p>
 */
public final class Sort {

  /** The sort direction. */
  public enum Direction {
    ASC, DESC
  }

  private final String _column;
  private final Direction _direction;

  private Sort(String column, Direction direction) {
    _column = column;
    _direction = direction;
  }

  /** An ascending sort on the given column. */
  public static Sort asc(String column) {
    return new Sort(column, Direction.ASC);
  }

  /** A descending sort on the given column. */
  public static Sort desc(String column) {
    return new Sort(column, Direction.DESC);
  }

  /** The column to sort on (a validated identifier). */
  public String column() {
    return _column;
  }

  /** The sort direction. */
  public Direction direction() {
    return _direction;
  }

  /**
   * The wire format: {@code -column} for descending, {@code column} for
   * ascending. This is the form used by the {@code ?sort=} parameter, the
   * {@code a6Sort} attribute and the (binary-only) IDatastoreService members.
   */
  public String toWire() {
    return _direction == Direction.DESC ? "-" + _column : _column;
  }

  /**
   * The wire format of the given sort, or null if the sort is null. Every
   * call into the (binary-only) IDatastoreService renders through this
   * method, as its sort parameters tolerate null.
   */
  public static String toWire(Sort sort) {
    return sort != null ? sort.toWire() : null;
  }

  /**
   * Decodes the wire format ({@code [-]column}); tolerates a leading
   * {@code +} for ascending, as the legacy sanitizers did. Returns null for
   * a null or empty input and for anything that is not a single column
   * identifier (letters and digits) — in particular there are no commas, so
   * multi-column sorts are not expressible.
   */
  public static Sort fromWire(String wire) {
    if (Check.isEmpty(wire)) {
      return null;
    }
    String column = wire;
    Direction direction = Direction.ASC;
    if (column.charAt(0) == '-') {
      direction = Direction.DESC;
      column = column.substring(1);
    }
    else if (column.charAt(0) == '+') {
      column = column.substring(1);
    }
    for (int i = 0; i < column.length(); ++i) {
      if (!Character.isLetterOrDigit(column.charAt(i))) {
        return null;
      }
    }
    return column.length() > 0 ? new Sort(column, direction) : null;
  }

  @Override
  public boolean equals(Object object) {
    if (this == object) {
      return true;
    }
    if (!(object instanceof Sort)) {
      return false;
    }
    Sort sort = (Sort) object;
    return _column.equals(sort._column) && _direction == sort._direction;
  }

  @Override
  public int hashCode() {
    return _column.hashCode() * 31 + _direction.hashCode();
  }

  /** The wire format. */
  @Override
  public String toString() {
    return this.toWire();
  }
}
