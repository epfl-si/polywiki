/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.system;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

/**
 * Loads the application properties and hands initialization to the class
 * named by the "appilis.applicationInitializer" property. Phase 6 of the
 * Appilis ejection: faithful port of
 * com.appilis.core.system.ApplicationInitializer, with two temporary bridges
 * until the remaining jar consumers leave: the properties are also published
 * to the jar ApplicationResources (the jar Validator and form classes still
 * read the jar Config at runtime), and the file / key names stay
 * "appilis.*" because the jar ApplicationInitializer and Factory (the live
 * tests bootstrap through them) read them literally.
 */
public class ApplicationInitializer {

  public static final String PROPERTIES_FILE_NAME = "appilis.application.properties";
  public static final String INITIALIZER_CLASS = "appilis.applicationInitializer";

  private ApplicationInitializer() {
  }

  public static void initialize(Map<String, String> params) {
    String implementationClass = null;
    try {
      if (params == null) {
        params = new HashMap<String, String>();
      }
      Properties properties = new Properties();
      properties.load(ApplicationInitializer.class.getResourceAsStream("/" + PROPERTIES_FILE_NAME));
      ApplicationResources.setProperties(properties);
      com.appilis.core.system.ApplicationResources.setProperties(properties);
      implementationClass = properties.getProperty(INITIALIZER_CLASS);
      if (implementationClass == null) {
        throw new RuntimeException("The property 'appilis.applicationInitializer' must be set in the properties file 'appilis.application.properties' to the class used for initialization");
      }
      Class<?> klass = Class.forName(implementationClass);
      Initializer initializer = (Initializer) klass.getDeclaredConstructor().newInstance();
      initializer.initialize(params);
      if (ApplicationResources.getDefaultLocale() == null) {
        throw new RuntimeException("No default locale was set");
      }
    }
    catch (NullPointerException e) {
      throw new RuntimeException("Can not find appilis.application.properties in the class path", e);
    }
    catch (IOException e) {
      throw new RuntimeException("Can not find appilis.application.properties in the class path", e);
    }
    catch (ClassNotFoundException e) {
      throw new RuntimeException("Can not find initialize class " + implementationClass, e);
    }
    catch (InstantiationException e) {
      throw new RuntimeException("Error trying to instanciate class " + implementationClass, e);
    }
    catch (IllegalAccessException e) {
      throw new RuntimeException("Error trying to access class " + implementationClass, e);
    }
    catch (Exception e) {
      throw new RuntimeException(e.getMessage(), e);
    }
  }
}
