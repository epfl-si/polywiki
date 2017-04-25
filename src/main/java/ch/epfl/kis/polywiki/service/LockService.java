/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.service;

import ch.epfl.kis.polywiki.model.*;

import java.util.*;

/**
 * LockService
 */
public class LockService
{
  private int _counter;

  private static final Timer TIMER = new Timer();

  private static final LockService _instance = new LockService();

  private static final Map<Long, Lock> _byPage = new Hashtable<>();
  private static final Map<String, List<Lock>> _byUser = new Hashtable<>();
  private static final List<Lock> _all = new Vector<>();

  /**
   * The number of milliseconds after which the lock will be timed out.
   */
  private static final int LOCK_TIMEOUT = 1000 * 60 * 45;

  /**
   * Private constructor, use instance() instead.
   */
  private LockService()
  {
    TIMER.schedule(new PurgeTask(), 0, LOCK_TIMEOUT);
  }

  /**
   * Returns the instance of the LockService (singleton).
   *
   * @return the instance of the LockService (singleton).
   */
  public static LockService instance()
  {
    return _instance;
  }

  /**
   * Adds a Lock on the given Page.
   *
   * @param page the Page to add the Lock on.
   * @return the Lock.
   */
  public synchronized Lock addLock(Page page)
  {
    assert (page != null);

    User user = SecurityService.getUser();

    Lock lock = new Lock();

    lock.setId(++_counter);
    lock.setDate(new Date());
    lock.setPage(page);
    lock.setUser(user);

    List<Lock> userLocks = byUser(user);

    if (userLocks == null)
    {
      userLocks = new Vector<>();

      _byUser.put(user.getName(), userLocks);
    }

    userLocks.add(lock);

    _byPage.put(page.getId(), lock);

    _all.add(lock);

    return lock;
  }

  /**
   * Releases the Lock on the given Page.
   *
   * @param page the Page to release the Lock on.
   */
  public synchronized void releaseLock(Page page)
  {
    releaseLock(byPage(page));
  }

  /**
   * Releases the given Lock.
   *
   * @param lock the Lock to release.
   */
  public synchronized void releaseLock(Lock lock)
  {
    if (lock == null)
    {
      return;
    }

    _all.remove(lock);
    _byPage.remove(lock.getPage().getId());
    _byUser.remove(lock.getUser().getName());

    EmailService.sendLockReleasedNotification(lock);
  }

  /**
   * Releases the Locks of the given User.
   *
   * @param user the User.
   */
  public synchronized void releaseLock(User user)
  {
    if (user == null)
    {
      return;
    }

    List<Lock> byUser = _byUser.get(user.getName());

    if (byUser == null)
    {
      return;
    }

    List<Lock> byUserCopy = new ArrayList<>(byUser);

    for (Lock lock : byUserCopy)
    {
      releaseLock(lock);
    }
  }

  /**
   * Returns true if the given Page has a Lock, false otherwise.
   *
   * @param page the Page.
   * @return true if the given Page has a Lock, false otherwise.
   */
  public boolean hasLock(Page page)
  {
    return _byPage.containsKey(page.getId());
  }

  /**
   * Returns the Locks belonging to the given User.
   *
   * @param user the User.
   * @return the Locks belonging to the given User.
   */
  protected List<Lock> byUser(User user)
  {
    return _byUser.get(user.getName());
  }

  /**
   * Returns the Locks belonging to the given Page.
   *
   * @param page the Page.
   * @return the Locks belonging to the given Page.
   */
  public Lock byPage(Page page)
  {
    return _byPage.get(page.getId());
  }

  /**
   * Returns the number of Locks.
   *
   * @return the number of Locks.
   */
  public int count()
  {
    return _all.size();
  }

  /**
   * Adds the given email as a watcher of the given Lock.
   *
   * @param lock the Lock.
   * @param email the email.
   * @param locale the email's Locale.
   */
  public void addWatcher(Lock lock, String email, Locale locale)
  {
    lock.addWatcher(email, locale);
  }

  /**
   * Purges the lock having timed out.
   */
  protected void purgeExpired()
  {
    List<Lock> allCopy = new ArrayList<>(_all);

    for (Lock lock : allCopy)
    {
      long elapsed = System.currentTimeMillis() - lock.getDate().getTime();

      if (elapsed >= LOCK_TIMEOUT)
      {
        releaseLock(lock);
      }
    }
  }

  /**
   * Purges all the locks
   */
  protected void purgeAll()
  {
    List<Lock> allCopy = new ArrayList<>(_all);

    for (Lock lock : allCopy)
    {
      releaseLock(lock);
    }
  }

  /**
   * Task for purging the timed out Locks.
   */
  class PurgeTask extends TimerTask
  {
    public void run()
    {
      purgeExpired();
    }
  }
}