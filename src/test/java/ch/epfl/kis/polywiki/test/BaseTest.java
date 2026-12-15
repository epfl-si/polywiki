/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.test;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Method;
import java.security.Principal;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

import org.apache.commons.beanutils.BeanUtils;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;

import ch.epfl.kis.polywiki.datastore.IDatastoreService;
import ch.epfl.kis.polywiki.model.User;
import ch.epfl.kis.polywiki.security.SecurityContextService;
import ch.epfl.kis.polywiki.security.SystemSecurityContext;
import ch.epfl.kis.polywiki.security.TestSecurityContext;
import ch.epfl.kis.polywiki.system.ApplicationInitializer;
import ch.epfl.kis.polywiki.system.Factory;
import ch.epfl.kis.polywiki.util.StringUtil;

/**
 * Base test case: application bootstrap, security-context helpers and a handful of assert / output
helpers. Deviations from the jar original, all on helpers no test ever called: <ul>
<li>assertMaxEllapsed uses java.time instead of joda-time, which reached the classpath only
transitively through the jar.</li> <li>assertAbstract instantiates through getDeclaredConstructor()
instead of the deprecated Class.newInstance(); the assertion semantics are unchanged (any exception
means the class could not be instantiated).</li> <li>populate() inlines the jar BeanUtil.populate
behavior, using this test's seeded _random instead of the jar utility's static SecureRandom; the jar
BeanUtil had no other polywiki consumer and was not ported.</li> <li>the setSecurityContext overload
that took the jar BaseUser takes the polywiki User, which plays the same role (Principal with
getId/getName).</li> </ul>
 */
public abstract class BaseTest {

  static {
    // Hermetic database: always spin the suite's own throwaway MariaDB on
    // an ephemeral port (a non-localhost target, e.g. the census, is used
    // as-is). Before anything can boot the datastore.
    PolywikiTestDb.ensure();
  }

  protected Random _random;
  protected IDatastoreService _datastore;
  private boolean _cleanupAfterTest = true;
  private boolean _verbose = true;

  @BeforeEach
  public void setUp() throws Exception {
    _random = new Random(System.currentTimeMillis() + (long) getClass().hashCode());
    HashMap<String, String> params = new HashMap<String, String>();
    params.put("testcase", "true");
    params.put("gaeCopyDatastore", "true");
    ApplicationInitializer.initialize(params);
    _datastore = Factory.datastore();
  }

  protected void debug(Object message) {
    System.out.println(getClass().getName() + " DEBUG : " + message);
  }

  /**
   * Randomly populates the bean's simple properties and returns the values
   * used (jar BeanUtil.populate, inlined: see the class javadoc).
   */
  @SuppressWarnings({ "unchecked", "rawtypes" })
  protected Map populate(Object bean) {
    try {
      Map<String, Class> properties = propertyClasses(bean);
      HashMap<String, Object> values = new HashMap<String, Object>();
      for (Map.Entry<String, Class> entry : properties.entrySet()) {
        String attribute = entry.getKey();
        Class klass = entry.getValue();
        Object value = null;
        if (klass == String.class) {
          value = StringUtil.randomString(8);
        }
        else if (klass == Integer.TYPE) {
          value = _random.nextInt(100);
        }
        else if (klass == Long.TYPE) {
          value = (long) _random.nextInt(100);
        }
        else if (klass == Float.TYPE) {
          value = (float) _random.nextInt(100) / 100.0f;
        }
        else if (klass == Double.TYPE) {
          value = (double) ((float) _random.nextInt(100) / 100.0f);
        }
        else if (klass == Boolean.TYPE) {
          value = _random.nextBoolean();
        }
        else if (klass == Date.class) {
          value = new Date();
        }
        values.put(attribute, value);
      }
      BeanUtils.populate(bean, values);
      return values;
    }
    catch (Exception e) {
      throw new RuntimeException(e);
    }
  }

  private static Map<String, Class> propertyClasses(Object bean) {
    Method[] methods = bean.getClass().getMethods();
    HashMap<String, Class> types = new HashMap<String, Class>();
    for (Method method : methods) {
      String name = method.getName();
      if (!name.startsWith("get")) {
        continue;
      }
      String property = name.substring(3);
      property = StringUtil.lowerCaseFirstChar(property);
      types.put(property, method.getReturnType());
    }
    return types;
  }

  protected void warn(Object message) {
    System.out.println(getClass().getName() + " WARN : " + message);
  }

  protected void error(Object message) {
    System.out.println(getClass().getName() + " ERROR : " + message);
  }

  protected void header(Object message) {
    System.out.println(message);
    System.out.println("################################################################################");
  }

  protected void lineAfter(Object message) {
    System.out.println(message);
    System.out.println("________________________________________________________________________________");
  }

  protected void separator(Object message) {
    System.out.println("________________________________________________________________________________");
    System.out.println(message);
    System.out.println("________________________________________________________________________________");
  }

  protected File createHtmlResponseFile(String data) throws IOException {
    File file = File.createTempFile("page", ".html");
    FileWriter writer = new FileWriter(file);
    writer.write(data);
    writer.flush();
    writer.close();
    return file;
  }

  public boolean cleanupAfterTest() {
    return _cleanupAfterTest;
  }

  public void setCleanupAfterTest(boolean cleanupAfterTest) {
    _cleanupAfterTest = cleanupAfterTest;
  }

  public boolean isVerbose() {
    return _verbose;
  }

  public void setVerbose(boolean verbose) {
    _verbose = verbose;
  }

  public void setSystemSecurityContext() {
    SecurityContextService.setSecurityContext(new SystemSecurityContext());
  }

  public void setSecurityContext(User user) {
    TestSecurityContext context = new TestSecurityContext(user.getName(), user.getId(), null, "127.0.0.1");
    context.setPrincipal(user);
    SecurityContextService.setSecurityContext(context);
  }

  public void setSecurityContext(Principal principal, long principalId) {
    TestSecurityContext context = new TestSecurityContext(principal.getName(), principalId, null, "127.0.0.1");
    context.setPrincipal(principal);
    SecurityContextService.setSecurityContext(context);
  }

  public void setSecurityContext(Principal principal, long principalId, String roles, String footprint) {
    TestSecurityContext context = new TestSecurityContext(principal.getName(), principalId, roles, footprint);
    context.setPrincipal(principal);
    SecurityContextService.setSecurityContext(context);
  }

  public void setSecurityContext(String username, int userId, String roles, String footprint) {
    SecurityContextService.setSecurityContext(new TestSecurityContext(username, userId, roles, footprint));
  }

  public void removeSecurityContext() {
    SecurityContextService.removeSecurityContext();
  }

  public void fail() {
    Assertions.fail();
  }

  public void fail(String reason) {
    Assertions.fail(reason);
  }

  public void assertAbstract(Class<?> klass) {
    boolean failed = false;
    try {
      klass.getDeclaredConstructor().newInstance();
    }
    catch (Exception e) {
      failed = true;
    }
    assertTrue(failed);
  }

  public void assertMaxEllapsed(Date date, int seconds) {
    Instant last = date.toInstant();
    int ellapsed = (int) Duration.between(last, Instant.now()).getSeconds();
    assertTrue(ellapsed <= seconds);
  }

  public void assertEquals(String message, Object expected, Object actual) {
    Assertions.assertEquals(expected, actual, message);
  }

  public void assertEquals(Object expected, Object actual) {
    Assertions.assertEquals(expected, actual);
  }

  public void assertEquals(long expected, long actual) {
    Assertions.assertEquals(expected, actual);
  }

  public void assertEquals(String message, double expected, double actual, double delta) {
    Assertions.assertEquals(expected, actual, delta, message);
  }

  public void assertEquals(double expected, double actual, double delta) {
    Assertions.assertEquals(expected, actual, delta);
  }

  public void assertNotSame(Object unexpected, Object actual) {
    Assertions.assertNotSame(unexpected, actual);
  }

  public void assertNull(String message, Object object) {
    Assertions.assertNull(object, message);
  }

  public void assertNull(Object object) {
    Assertions.assertNull(object);
  }

  public void assertNotNull(Object object) {
    Assertions.assertNotNull(object);
  }

  public void assertFalse(boolean condition) {
    Assertions.assertFalse(condition);
  }

  public void assertFalse(String message, boolean condition) {
    Assertions.assertFalse(condition, message);
  }

  public void assertTrue(String message, boolean condition) {
    Assertions.assertTrue(condition, message);
  }

  public void assertTrue(boolean condition) {
    Assertions.assertTrue(condition);
  }

  public void assertSameValues(Object bean1, Object bean2) {
    try {
      Map map1 = BeanUtils.describe(bean1);
      Map map2 = BeanUtils.describe(bean2);
      for (Object key : map1.keySet()) {
        Object value1 = map1.get(key);
        Object value2 = map2.get(key);
        if (value1 == null) {
          if (value2 != null) {
            throw new AssertionError(key + " is null for first bean but not second");
          }
          continue;
        }
        if (!value1.equals(value2)) {
          throw new AssertionError(key + " value mismatch : " + value1 + " != " + value2);
        }
      }
    }
    catch (Exception e) {
      throw new RuntimeException(e);
    }
  }
}
