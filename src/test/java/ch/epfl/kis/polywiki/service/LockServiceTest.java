/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.service;

import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.util.*;
import ch.epfl.kis.polywiki.system.*;
import ch.epfl.kis.polywiki.test.*;
import org.junit.*;

import java.util.*;

/**
 * LockServiceTestCase
 */
public class LockServiceTest extends BaseTest
{
  PageService _pageService;
  WikiService _wikiService;
  LockService _lockService;

  @Before
  public void setUp() throws Exception
  {
    super.setUp();

    _pageService = Factory.get(PageService.class);
    _wikiService = Factory.get(WikiService.class);
    _lockService = LockService.instance();
    _lockService.purgeAll();
  }

  // TODO
  public void addLock() throws Exception
  {
    _lockService.purgeAll();

    User user = SecurityService.setValidUserContext();

    Page page = new Page();
    page.setId(_random.nextInt(1000000));

    assertEquals(0, _lockService.count());

    Lock lock = _lockService.addLock(page);

    assertEquals(1, _lockService.count());

    assertEquals(1, lock.getId());
    assertEquals(lock.getDate(), new Date());
    assertEquals(lock.getPage(), page);
    assertEquals(lock.getUser(), user);
    assertTrue(lock.getWatchingEmails().isEmpty());

    assertTrue(_lockService.hasLock(page));

    List<Lock> byUser = _lockService.byUser(user);

    assertEquals(byUser.size(), 1);

    assertEquals(lock, byUser.get(0));

    Page page2 = new Page();
    page2.setId(_random.nextInt(1000000));

    Lock lock2 = _lockService.addLock(page);

    assertEquals(2, _lockService.count());

    assertEquals(2, lock2.getId());
  }

  @Test
  public void releaseByPage() throws Exception
  {
    _lockService.purgeAll();

    User user = SecurityService.setValidUserContext();

    Page page = new Page();
    page.setId(_random.nextInt(1000000));

    assertEquals(0, _lockService.count());

    Lock lock = _lockService.addLock(page);

    assertTrue(_lockService.hasLock(page));
    assertEquals(1, _lockService.byUser(user).size());
    assertEquals(lock, _lockService.byUser(user).get(0));
    assertEquals(1, _lockService.count());

    _lockService.releaseLock(page);

    assertFalse(_lockService.hasLock(page));
    assertNull(_lockService.byUser(user));
    assertEquals(0, _lockService.count());
  }

  @Test
  public void releaseByUser() throws Exception
  {
    _lockService.purgeAll();

    User user = SecurityService.setValidUserContext();

    Page page = new Page();
    page.setId(_random.nextInt(1000000));

    assertEquals(0, _lockService.count());

    Lock lock = _lockService.addLock(page);

    assertTrue(_lockService.hasLock(page));
    assertEquals(1, _lockService.byUser(user).size());
    assertEquals(lock, _lockService.byUser(user).get(0));
    assertEquals(1, _lockService.count());

    _lockService.releaseLock(user);

    assertFalse(_lockService.hasLock(page));
    assertNull(_lockService.byUser(user));
    assertEquals(0, _lockService.count());
  }

  @Test
  public void purge() throws Exception
  {
    _lockService.purgeAll();

    User user = SecurityService.setValidUserContext();

    Page page1 = DataGenerator.page();
    Page page2 = DataGenerator.page();

    assertEquals(0, _lockService.count());

    Lock lock1 = _lockService.addLock(page1);
    Lock lock2 = _lockService.addLock(page2);

    assertEquals(2, _lockService.count());

    _lockService.purgeExpired();

    assertEquals(2, _lockService.count());

    Calendar calendar = new GregorianCalendar();
    calendar.add(Calendar.HOUR, -5);
    lock1.setDate(calendar.getTime());

    _lockService.purgeExpired();

    assertEquals(1, _lockService.count());

    assertFalse(_lockService.hasLock(page1));
  }

  /**
   * testReleaseLock
   *
   * @throws Exception on error.
   */
  @Test
  public void addWatcher() throws Exception
  {
    _lockService.purgeAll();

    User user = SecurityService.setValidUserContext();

    Page page = new Page();
    page.setId(_random.nextInt(1000000));

    assertEquals(0, _lockService.count());

    Lock lock = _lockService.addLock(page);

    _lockService.addWatcher(lock, "toto@host.com", Locale.ENGLISH);
  }
}