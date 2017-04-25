/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.validator;

import ch.epfl.kis.polywiki.util.*;
import com.appilis.core.validator.*;

import java.util.*;

/**
 * CommentValidator
 */
public class CommentValidator extends Validator
{
  public CommentValidator(Object object, Map<String, Object> values, int mode, Locale locale)
  {
    super(object, values, mode, locale);

    attribute("pageId");

    attribute("content");

    // XSS
    setValue(Util.removeXss(getValueAsString("content")));
  }
}