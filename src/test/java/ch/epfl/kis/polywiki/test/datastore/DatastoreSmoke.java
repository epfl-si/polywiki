/*
 * (c) All rights reserved. ECOLE POLYTECHNique FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.test.datastore;

import java.util.Date;
import java.util.List;
import java.util.Properties;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ch.epfl.kis.polywiki.datastore.impl.hibernate.HibernateDatastoreService;
import ch.epfl.kis.polywiki.model.Wiki;
import ch.epfl.kis.polywiki.system.ApplicationResources;
import ch.epfl.kis.polywiki.test.PolywikiTestDb;

/**
 * Write-path smoke test for the datastore. Not a JUnit test: it runs as a
 * plain main() against a real MySQL (the e2e database), because the 35 util
 * tests never touch the datastore and booting the app alone only exercises
 * read paths.
 *
 * <p>Boots the real SessionFactory (the static block in
 * {@link HibernateDatastoreService}) from the hibernate.cfg.xml found on the
 * classpath — the classpath must carry a copy whose @DB_*@ tokens
 * were resolved first (mimicking docker/app/init.sh). It then round-trips a
 * scratch Wiki through insert/get/update/count/query/delete and deletes it in
 * a finally block. Exits non-zero if any check fails.</p>
 *
 * <pre>
 * java -cp "templated-cfg:$TEST_RUNTIME_CP" ch.epfl.kis.polywiki.test.datastore.DatastoreSmoke
 * </pre>
 */
public class DatastoreSmoke {

  private static final Logger _log = LoggerFactory.getLogger(DatastoreSmoke.class);

  public static void main(String[] args) throws Exception {
    // Same hermetic database as the JUnit suite (see BaseTest).
    PolywikiTestDb.ensure();

    // Bootstrap the application properties the way ApplicationInitializer
    // does before any service can exist: BaseDatastoreService's static field
    // Factory.cache() reads Config on first use.
    Properties properties = new Properties();
    properties.load(DatastoreSmoke.class.getResourceAsStream("/polywiki.application.properties"));
    ApplicationResources.setProperties(properties);

    String name = "hib7-smoke-" + Long.toHexString(System.currentTimeMillis());
    HibernateDatastoreService db = new HibernateDatastoreService();
    boolean ok = false;
    try {
      // Janitor: sweep scratch rows a previously failed smoke run may have
      // left behind (its own finally-cleanup could not run then).
      for (Object stale : db.byAttributeLike(Wiki.class, "name", "hib7-smoke-", null, 0, 20)) {
        System.out.println("[smoke] removing leftover scratch wiki " + ((Wiki) stale).getName());
        db.delete(stale);
      }

      // read paths against existing data
      long wikiCount = db.count(Wiki.class);
      System.out.println("[smoke] count(wiki) = " + wikiCount);

      // insert: native id generation + the full type mapping set
      Wiki w = new Wiki();
      w.setName(name);
      w.setBaseUrl(name);
      w.setLabel("datastore smoke");
      w.setDescription("scratch row created by DatastoreSmoke, safe to delete");
      w.setUserId("smoke");
      w.setUserLabel("smoke");
      w.setFootprint("smoke");
      w.setCreated(new Date());
      w.setIsPublic(false);
      w.setLanguages("en");
      db.insert(w);
      System.out.println("[smoke] inserted wiki id=" + w.getId());

      // get + update round-trip
      Wiki reread = db.get(Wiki.class, w.getId());
      check("get by id", reread != null && name.equals(reread.getName()));
      reread.setLabel("datastore smoke (updated)");
      db.update(reread);
      check("update persisted", "datastore smoke (updated)".equals(db.get(Wiki.class, w.getId()).getLabel()));

      // HQL query paths (JDBC-style positional parameters + sort + limit)
      check("firstByAttribute", db.firstByAttribute(Wiki.class, "name", name) != null);
      check("countByAttribute", db.countByAttribute(Wiki.class, "name", name) == 1);
      List<Wiki> byAttrs = db.byAttributes(Wiki.class, new String[] { "name" }, new Object[] { name }, "name", 0, 10);
      check("byAttributes + sort + limit", byAttrs.size() == 1);

      // native SQL paths (createNativeQuery + addEntity)
      long viaSql = db.countByQuery("SELECT COUNT(*) FROM wiki WHERE name = ?", new Object[] { name });
      check("countByQuery (native scalar)", viaSql == 1);
      List byQuery = db.byQuery(Wiki.class, "SELECT * FROM wiki WHERE name = ?", new Object[] { name });
      check("byQuery (native + addEntity)", byQuery.size() == 1);

      // delete + confirm
      db.delete(w);
      check("delete", db.get(Wiki.class, w.getId()) == null);

      ok = true;
      System.out.println("[smoke] ALL CHECKS PASSED");
    }
    finally {
      // best-effort cleanup if a check threw midway
      try {
        Wiki stray = db.firstByAttribute(Wiki.class, "name", name);
        if (stray != null) {
          db.delete(stray);
          System.out.println("[smoke] cleaned up stray scratch row");
        }
      }
      catch (Throwable t) {
        _log.error("[smoke] cleanup failed for {}", name, t);
      }
    }
    if (!ok) {
      System.exit(1);
    }
  }

  private static void check(String what, boolean condition) {
    System.out.println("[smoke] " + (condition ? "ok  - " : "FAIL - ") + what);
    if (!condition) {
      throw new AssertionError(what);
    }
  }
}
