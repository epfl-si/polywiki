/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.form.field;

import ch.epfl.kis.polywiki.service.CaptchaService;

import java.io.IOException;

/**
 * The ReCAPTCHA widget row (never active in this deployment: no captcha
 * keys configured). Phase 8 of the Appilis ejection: faithful port of
 * com.appilis.core.form.field.CaptchaField.
 */
public class CaptchaField
  extends Field {

  public CaptchaField() {
    super("captcha", null, true);
    setPrefix("common.captcha.image.fill");
  }

  @Override
  protected void printBody() throws IOException {
    printStart();
    if (isMobile()) {
      String pageId = getForm().getAttribute("a6PageId").toString();
      _out.print(CaptchaService.getMobileScript(pageId, getLocale()));
    }
    else {
      _out.print(CaptchaService.getScript(getLocale()));
    }
    printEnd();
  }
}
