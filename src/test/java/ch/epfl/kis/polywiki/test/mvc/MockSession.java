/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.test.mvc;

import java.util.Collections;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;

import jakarta.servlet.ServletContext;
import jakarta.servlet.http.HttpSession;

/**
 * Minimal in-memory HttpSession: identity, attributes, invalidate. Returned
 * by {@link MockRequest#getSession()}; like the other mocks, the getters the
 * tests never needed return null / 0.
 */
public class MockSession implements HttpSession {

  private final String _id;
  private final long _creationTime;
  private final Map<String, Object> _attributes = new HashMap<String, Object>();
  private boolean _invalid = false;

  public MockSession() {
    this("mock-" + Long.toHexString(System.nanoTime()));
  }

  public MockSession(String id) {
    _id = id;
    _creationTime = System.currentTimeMillis();
  }

  @Override
  public long getCreationTime() {
    return _creationTime;
  }

  @Override
  public String getId() {
    return _id;
  }

  @Override
  public long getLastAccessedTime() {
    return _creationTime;
  }

  @Override
  public ServletContext getServletContext() {
    return null;
  }

  @Override
  public void setMaxInactiveInterval(int interval) {
  }

  @Override
  public int getMaxInactiveInterval() {
    return 0;
  }

  @Override
  public Object getAttribute(String name) {
    return _attributes.get(name);
  }

  @Override
  public Enumeration<String> getAttributeNames() {
    return Collections.enumeration(_attributes.keySet());
  }

  @Override
  public void setAttribute(String name, Object value) {
    if (value == null) {
      removeAttribute(name);
      return;
    }
    _attributes.put(name, value);
  }

  @Override
  public void removeAttribute(String name) {
    _attributes.remove(name);
  }

  @Override
  public void invalidate() {
    _attributes.clear();
    _invalid = true;
  }

  @Override
  public boolean isNew() {
    return true;
  }

  /** True once {@link #invalidate()} was called; no state is enforced after. */
  public boolean isInvalid() {
    return _invalid;
  }
}
