/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.service;

import ch.epfl.kis.polywiki.system.Config;
import ch.epfl.kis.polywiki.system.Message;
import ch.epfl.kis.polywiki.system.mvc.PolywikiRoutes;
import ch.epfl.kis.polywiki.util.Check;
import ch.epfl.kis.polywiki.util.HttpUtil;
import ch.epfl.kis.polywiki.validator.Validator;

import java.util.HashMap;
import java.util.Locale;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Google ReCAPTCHA v1 verification, invoked by {@link ch.epfl.kis.polywiki.validator.Validator#captcha()}
 * and rendered by the captcha form field. Never active in this deployment
 * (no captcha keys configured). Phase 8 of the Appilis ejection: faithful
 * port of com.appilis.core.service.app.CaptchaService; the jar logged under
 * the defunct MvcRouter class, the polywiki router stands in.
 */
public class CaptchaService {

  private static final Logger _log = LoggerFactory.getLogger(PolywikiRoutes.class);

  public static String getScript(Locale locale) {
    StringBuilder result = new StringBuilder();
    String publicKey = Config.get("captcha.key.public");
    result.append("<script type=\"text/javascript\">var RecaptchaOptions={theme:'clean'};</script>\n");
    result.append("<script type=\"text/javascript\" src=\"https://www.google.com/recaptcha/api/challenge?hl=").append(locale.toString()).append("&k=").append(publicKey).append("\"></script>\n");
    result.append("<noscript>").append(Message.get("common.form.noscript", locale)).append("</noscript>\n");
    return result.toString();
  }

  public static String getMobileScript(String pageId, Locale locale) {
    String publicKey = Config.get("captcha.key.public");
    String imageChange = Message.get("common.captcha.image.change", locale);
    String imageSwitch = Message.get("common.captcha.image.switch", locale);
    String audioFill = Message.get("common.captcha.audio.fill", locale);
    String audioSwitch = Message.get("common.captcha.audio.switch", locale);
    String help = Message.get("common.captcha.help", locale);
    return "<div id=\"recaptcha_widget\" style=\"display:none\">\n  <div id=\"recaptcha_image\"></div>\n  <div class=\"recaptcha_only_if_audio\">" + audioFill + "</div>\n" + "  <input type=\"text\" id=\"recaptcha_response_field\" name=\"recaptcha_response_field\"/>\n" + "  <ul>\n" + "    <li><a href=\"javascript:Recaptcha.reload()\">" + imageChange + "</a></li><li class=\"recaptcha_only_if_image\"><a href=\"javascript:Recaptcha.switch_type('audio')\">" + audioSwitch + "</a></li><li class=\"recaptcha_only_if_audio\"><a href=\"javascript:Recaptcha.switch_type('image')\">" + imageSwitch + "</a></li><li><a href=\"javascript:Recaptcha.showhelp()\">" + help + "</a></li>\n" + "  </ul>\n" + "</div>\n" + "<script type=\"text/javascript\">\n" + "  $('#" + pageId + "').live('pageinit',function(){" + "  $.getScript('https://www.google.com/recaptcha/api/js/recaptcha_ajax.js',\n" + "      function ()\n" + "      {\n" + "        var RecaptchaOptions = {\n" + "          lang:'" + locale.toString() + "',\n" + "          theme:'custom',\n" + "          custom_theme_widget:'recaptcha_widget'\n" + "        };\n" + "        Recaptcha.create(\"" + publicKey + "\", \"recaptcha_widget\", RecaptchaOptions);\n" + "      });\n" + "  });" + "</script>";
  }

  public static void validate(Validator validator) {
    if (validator.hasErrors()) {
      return;
    }
    String challenge = validator.getValueAsString("recaptcha_challenge_field");
    String response = validator.getValueAsString("recaptcha_response_field");
    if (Check.isEmpty(challenge) || Check.isEmpty(response)) {
      validator.setError("captcha", "error.common.captcha.empty");
      return;
    }
    try {
      String footprint = BaseSecurityService.getFootprint();
      HashMap<String, String> parameters = new HashMap<String, String>();
      parameters.put("privatekey", Config.get("captcha.key.private"));
      parameters.put("remoteip", footprint);
      parameters.put("challenge", challenge);
      parameters.put("response", response);
      String serverResponse = HttpUtil.post("https://www.google.com/recaptcha/api/verify", parameters);
      if (!serverResponse.startsWith("true")) {
        validator.setError("captcha", "error.common.captcha.invalid");
        return;
      }
    }
    catch (Exception e) {
      _log.error(e.getMessage(), e);
      validator.setError("captcha", "error.common.captcha.invalid");
      return;
    }
  }
}
