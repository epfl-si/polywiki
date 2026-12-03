/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.test.mvc;

import ch.epfl.kis.polywiki.system.mvc.controller.Controller;

public class MockController extends Controller {

  public MockController() {
    setRequest(new MockRequest());
    setResponse(new MockResponse());
  }

  public MockRequest getMockRequest() {
    return (MockRequest) _request;
  }

  public MockResponse getMockResponse() {
    return (MockResponse) _response;
  }

  @Override
  public final String execute() throws Exception {
    return null;
  }

  @Override
  public String securityCheck(Object object) throws Exception {
    return null;
  }
}
