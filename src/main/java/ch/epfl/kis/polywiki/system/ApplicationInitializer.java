/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.system;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Loads the application properties and hands initialization to the class
 * named by the "polywiki.applicationInitializer" property. The properties
 * are published to the polywiki ApplicationResources.
 */
public class ApplicationInitializer {

  public static final String PROPERTIES_FILE_NAME = "polywiki.application.properties";
  public static final String INITIALIZER_CLASS = "polywiki.applicationInitializer";

  /**
   * The deploy-time placeholders, in the `@TOKEN@` style of the
   * ReplaceTokens filter (see build.gradle) and of the container's
   * init.sh. The main resources ship them unresolved — the container
   * injects the real values at startup; outside a container, the same
   * values resolve from the environment (12-factor: same source, same
   * names). A token with no environment value stays literal, for the
   * FileService to fail fast on rather than quietly writing to a
   * directory named after the placeholder.
   */
  private static final Pattern DEPLOY_TOKEN = Pattern.compile("@([A-Z][A-Z0-9_]*)@");

  private ApplicationInitializer() {
  }

  /**
   * Loads the application properties from the class path, with the
   * remaining `@TOKEN@` deploy-time placeholders resolved from the
   * environment. Shared by the webapp bootstrap and the tests' one
   * (see Init).
   */
  public static Properties loadProperties() {
    InputStream input = ApplicationInitializer.class.getResourceAsStream("/" + PROPERTIES_FILE_NAME);
    if (input == null) {
      throw new RuntimeException("Can not find " + PROPERTIES_FILE_NAME + " in the class path");
    }

    Properties properties = new Properties();
    try {
      properties.load(input);
    }
    catch (IOException e) {
      throw new RuntimeException("Can not read " + PROPERTIES_FILE_NAME, e);
    }

    for (String key : new ArrayList<String>(properties.stringPropertyNames())) {
      properties.setProperty(key, resolveDeployTokens(properties.getProperty(key)));
    }
    return properties;
  }

  private static String resolveDeployTokens(String value) {
    if (value == null || value.indexOf('@') < 0) {
      return value;
    }

    Matcher matcher = DEPLOY_TOKEN.matcher(value);
    StringBuffer resolved = new StringBuffer();
    while (matcher.find()) {
      String fromEnvironment = System.getenv(matcher.group(1));
      matcher.appendReplacement(resolved, Matcher.quoteReplacement(
          fromEnvironment != null ? fromEnvironment : matcher.group(0)));
    }
    matcher.appendTail(resolved);
    return resolved.toString();
  }

  public static void initialize(Map<String, String> params) {
    String implementationClass = null;
    try {
      if (params == null) {
        params = new HashMap<String, String>();
      }
      Properties properties = loadProperties();
      ApplicationResources.setProperties(properties);
      implementationClass = properties.getProperty(INITIALIZER_CLASS);
      if (implementationClass == null) {
        throw new RuntimeException("The property 'polywiki.applicationInitializer' must be set in the properties file 'polywiki.application.properties' to the class used for initialization");
      }
      Class<?> klass = Class.forName(implementationClass);
      Initializer initializer = (Initializer) klass.getDeclaredConstructor().newInstance();
      initializer.initialize(params);
      if (ApplicationResources.getDefaultLocale() == null) {
        throw new RuntimeException("No default locale was set");
      }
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
