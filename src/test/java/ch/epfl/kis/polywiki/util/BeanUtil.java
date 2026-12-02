/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.util;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.security.SecureRandom;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import org.apache.commons.beanutils.BeanUtils;
import org.apache.commons.beanutils.PropertyUtils;

/**
 * Bean introspection helpers.
 *
 * Port of the jar com.appilis.core.util.BeanUtil during the Appilis ejection
 * (phase 9). Only tests ever called it, so it lives in the test sources;
 * behavior unchanged.
 */
public class BeanUtil {

  private static final SecureRandom _random = new SecureRandom();

  private BeanUtil() {
  }

  @SuppressWarnings("unchecked")
  public static Map getValuesMap(Object bean, String[] attributes) {
    HashMap<String, String> map = new HashMap<String, String>();
    for (String attribute : attributes) {
      try {
        map.put(attribute, BeanUtils.getSimpleProperty(bean, attribute));
      }
      catch (IllegalAccessException e) {
        throw new RuntimeException(e);
      }
      catch (InvocationTargetException e) {
        throw new RuntimeException(e);
      }
      catch (NoSuchMethodException e) {
        throw new RuntimeException(e);
      }
    }
    return map;
  }

  public static void printInfo(Object bean) {
    System.out.print(BeanUtil.getInfo(bean, "Info about object " + bean));
  }

  public static void printInfo(Object bean, String debugMessage) {
    System.out.print(BeanUtil.getInfo(bean, debugMessage));
  }

  public static String getInfo(Object bean) {
    return BeanUtil.getInfo(bean, "Info about object " + bean);
  }

  public static String getInfo(Object bean, String debugMessage) {
    StringBuilder result = new StringBuilder();
    try {
      result.append("############################################\n");
      result.append(debugMessage).append("\n");
      result.append("############################################\n");
      Map map = BeanUtils.describe(bean);
      for (Object key : map.keySet()) {
        result.append(key).append(" = ").append(map.get(key)).append("\n");
      }
    }
    catch (Exception e) {
      throw new RuntimeException(e);
    }
    return result.toString();
  }

  public static Map<String, Class> propertyClasses(Object bean) {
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

  public static Map<String, Object> populate(Object bean) {
    try {
      Map<String, Class> properties = BeanUtil.propertyClasses(bean);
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

  public static void copyProperties(Object from, Object to) {
    try {
      PropertyUtils.copyProperties(to, from);
    }
    catch (Exception e) {
      throw new RuntimeException(e);
    }
  }

  public static boolean haveSamePropertiesValues(Object bean1, Object bean2) {
    try {
      Map bean1map = PropertyUtils.describe(bean1);
      Map bean2map = PropertyUtils.describe(bean2);
      for (Object key : bean1map.keySet()) {
        if (!bean2map.containsKey(key)) {
          continue;
        }
        Object value1 = bean1map.get(key);
        Object value2 = bean2map.get(key);
        if (value1 instanceof Date || value1 instanceof Class || !(value1 == null ? value2 != null : !value1.equals(value2))) {
          continue;
        }
        return false;
      }
      return true;
    }
    catch (Exception e) {
      throw new RuntimeException(e);
    }
  }
}
