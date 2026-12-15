/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.test;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The runtime classpath this JVM resolves must be the webapp's
 * dependency set plus test-only jars, i.e. no more stray
 # binary-only jars coming out of Git.
 */
public class ClasspathAuditTest {

  private static final int[] HTTPCORE5_PIN = new int[] { 5, 4, 3 };

  @Test
  void unboundidIsPresent() {
    assertTrue(jarNames().stream().anyMatch(name -> name.startsWith("unboundid-ldapsdk-")),
        "the LDAP SDK must be on the classpath, got: " + jarNames());
  }

  @Test
  void deadLdapLibrariesStayAbsent() {
    List<String> names = jarNames();
    assertFalse(names.stream().anyMatch(name -> name.contains("jldap")),
        "jldap was ejected; it must not return. Classpath: " + names);
    assertFalse(names.stream().anyMatch(name -> name.contains("novell")),
        "the novell LDAP jar was ejected; it must not return. Classpath: " + names);
  }

  @Test
  void httpcore5CarriesTheCvePin() {
    assertVersionAtLeast("httpcore5-", HTTPCORE5_PIN);
    assertVersionAtLeast("httpcore5-h2-", HTTPCORE5_PIN);
  }

  @Test
  void junit4StaysAbsent() {
    List<String> names = jarNames();
    assertFalse(names.stream().anyMatch(name -> name.startsWith("junit-4")),
        "JUnit 4 should not be used (maintenance mode since 2025). Classpath: " + names);
  }

  /** Asserts the newest jar with the given prefix resolves to at least the pinned version. */
  private void assertVersionAtLeast(String prefix, int[] pin) {
    String found = null;
    int[] best = null;
    for (String name : jarNames()) {
      if (!name.startsWith(prefix)) {
        continue;
      }
      int[] version = versionOf(name, prefix);
      if (version == null) {
        continue;
      }
      if (best == null || compare(version, best) > 0) {
        best = version;
        found = name;
      }
    }
    assertNotNull(best, "a " + prefix + " jar must be on the classpath, got: " + jarNames());
    assertTrue(compare(best, pin) >= 0,
        prefix + " must resolve to at least " + pin[0] + "." + pin[1] + "." + pin[2]
            + " (the CVE-2026-54399/54428 pin), got: " + found);
  }

  private static List<String> jarNames() {
    List<String> names = new ArrayList<String>();
    for (String entry : System.getProperty("java.class.path").split(Pattern.quote(File.pathSeparator))) {
      names.add(new File(entry).getName());
    }
    return names;
  }

  private static int[] versionOf(String jarName, String prefix) {
    Matcher matcher = Pattern.compile(Pattern.quote(prefix) + "([0-9.]+)\\.jar$").matcher(jarName);
    if (!matcher.matches()) {
      return null;
    }
    return Arrays.stream(matcher.group(1).split("\\.")).mapToInt(Integer::parseInt).toArray();
  }

  private static int compare(int[] left, int[] right) {
    for (int i = 0; i < Math.max(left.length, right.length); ++i) {
      int l = i < left.length ? left[i] : 0;
      int r = i < right.length ? right[i] : 0;
      if (l != r) {
        return l - r;
      }
    }
    return 0;
  }
}
