/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2025
 */

package ch.epfl.kis.polywiki.service;

import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.role.IObjectRoleService;
import ch.epfl.kis.polywiki.role.ObjectRole;
import ch.epfl.kis.polywiki.role.impl.datastore.DatastoreObjectRoleService;
import com.appilis.core.service.*;
import ch.epfl.kis.polywiki.system.Factory;
import ch.epfl.kis.polywiki.system.*;

import java.util.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Service for reconciling user identities during migration from Tequila to EntraID/EduID.
 * 
 * This service reconciles newly added wiki permissions for EduID and EntraID users.
 * When an administrator adds a user to a wiki via their email (before first authentication),
 * the objectRole entry contains principalName = email. After authentication, this service
 * replaces the email with the actual uniqueId/sub claim.
 */
public class IdentityReconciliationService extends BusinessObjectService
{
  private static final Logger _log = LogManager.getLogger(IdentityReconciliationService.class.getName());
  
  private static final IObjectRoleService _objectRoleService = Factory.get(DatastoreObjectRoleService.class);
  
  // New user class names
  private static final String NEW_USER_CLASS_EDUID = "ch.epfl.kis.polywiki.model.EduIdUser";
  private static final String NEW_USER_CLASS_ENTRAID = "ch.epfl.kis.polywiki.model.EntraIdUser";

  // Old user class name (Tequila/LDAP)
  private static final String OLD_USER_CLASS_LDAP = "ch.epfl.kis.polywiki.model.LdapUser";
  
  /**
   * Reconciles newly added wiki permissions for an EduID user.
   *
   * When an administrator ajoute un utilisateur guest à un wiki via son email, l'entrée
   * `objectRole` contient `principalName = email` et `principalClassName = EduIdUser`.
   * Après authentification, nous remplaçons ces valeurs par le sub EduID et un label propre.
   *
   * @param user the authenticated EduID user (contains sub + claims informations)
   * @param emailFromClaims the email retrieved from the ID token
   * @return number of `objectRole` rows mis à jour
   */
  public int reconcileNewWikiAccess(EduIdUser user, String emailFromClaims)
  {
    if (user == null || emailFromClaims == null || emailFromClaims.trim().isEmpty())
    {
      return 0;
    }

    int total = 0;

    // 1. Reconcile email-based objectRole (admin added user by email)
    total += reconcileNewWikiAccessInternal(user, emailFromClaims, NEW_USER_CLASS_EDUID);

    // 2. Reconcile old Tequila/LDAP users via subscription email matching
    total += reconcileTequilaUserViaSubscription(user, emailFromClaims, NEW_USER_CLASS_EDUID);

    return total;
  }

  /**
   * Reconciles wiki permissions for an EntraID user.
   *
   * Handles two cases:
   * 1. Admin added user by email: objectRole.principalName = email → replaced by sciper
   * 2. Migration from Tequila: objectRole.principalClassName = LdapUser → updated to EntraIdUser
   *
   * @param user the authenticated EntraID user (contains uniqueId + claims informations)
   * @param emailFromClaims the email retrieved from the ID token
   * @return number of `objectRole` rows mis à jour
   */
  public int reconcileNewWikiAccess(EntraIdUser user, String emailFromClaims)
  {
    if (user == null || emailFromClaims == null || emailFromClaims.trim().isEmpty())
    {
      return 0;
    }

    int total = 0;

    // 1. Reconcile email-based objectRole (admin added user by email)
    total += reconcileNewWikiAccessInternal(user, emailFromClaims, NEW_USER_CLASS_ENTRAID);

    // 2. Reconcile LdapUser → EntraIdUser (same sciper, different class)
    total += reconcileLdapUserToEntraId(user);

    return total;
  }

  /**
   * Migrates objectRole entries from LdapUser to EntraIdUser for EPFL users.
   * The sciper (principalName) stays the same, only the class changes.
   *
   * @param user the authenticated EntraID user
   * @return number of objectRole rows updated
   */
  private int reconcileLdapUserToEntraId(EntraIdUser user)
  {
    String sciper = user.getName();
    String newUserLabel = buildPrincipalLabel(user);
    int totalUpdated = 0;

    try
    {
      // Find objectRole entries with same sciper but old LdapUser class
      String query = "SELECT * FROM objectRole WHERE principalName = ? AND principalClassName = ?";
      List<ObjectRole> ldapRoles = _datastore.byQuery(ObjectRole.class, query,
          new Object[]{sciper, OLD_USER_CLASS_LDAP});

      for (ObjectRole objectRole : ldapRoles)
      {
        objectRole.setPrincipalClassName(NEW_USER_CLASS_ENTRAID);
        objectRole.setPrincipalLabel(newUserLabel);

        _objectRoleService.update(objectRole);
        totalUpdated++;

        _log.debug(String.format("Migrated LdapUser to EntraIdUser: sciper %s (objectRole #%d)",
            sciper, objectRole.getId()));
      }

      return totalUpdated;
    }
    catch (Exception e)
    {
      _log.warn("Error while migrating LdapUser to EntraIdUser for sciper " + sciper, e);
      return 0;
    }
  }

  /**
   * Internal method that performs the actual reconciliation.
   */
  private int reconcileNewWikiAccessInternal(User user, String emailFromClaims, String userClassName)
  {
    String trimmedEmail = emailFromClaims.trim();
    
    try
    {
      List<ObjectRole> pendingRoles = findObjectRolesByEmail(trimmedEmail, userClassName);

      if (pendingRoles.isEmpty())
      {
        return 0;
      }

      String newPrincipalName = user.getName();
      String principalLabel = buildPrincipalLabel(user);
      int updated = 0;

      for (ObjectRole objectRole : pendingRoles)
      {
        if (newPrincipalName.equals(objectRole.getPrincipalName()))
        {
          continue; // Already reconciled
        }

        objectRole.setPrincipalName(newPrincipalName);
        objectRole.setPrincipalClassName(userClassName);
        objectRole.setPrincipalLabel(principalLabel);

        _objectRoleService.update(objectRole);
        updated++;

        _log.debug(String.format("Reconciled wiki access: email %s -> %s %s (objectRole #%d)",
            trimmedEmail, userClassName, newPrincipalName, objectRole.getId()));
      }

      return updated;
    }
    catch (Exception e)
    {
      _log.warn("Error while reconciling wiki access for email " + trimmedEmail, e);
      return 0;
    }
  }

  /**
   * Finds objectRole entries created via email for a specific user class.
   */
  private List<ObjectRole> findObjectRolesByEmail(String email, String userClassName) throws Exception
  {
    String query = "SELECT * FROM objectRole WHERE principalName = ? AND principalClassName = ?";
    return _datastore.byQuery(ObjectRole.class, query,
        new Object[]{email, userClassName});
  }

  /**
   * Reconciles old Tequila/LDAP users by matching their email via LDAP lookup.
   *
   * Flow:
   * 1. Find old user in LDAP by email
   * 2. Get old_id (GXXXXX or sciper) from LDAP uniqueIdentifier
   * 3. Find all objectRole entries with principalName = old_id and principalClassName = LdapUser
   * 4. Update those objectRole entries with the new EduID/EntraID sub
   * 5. Update metadata tables (wiki, page, comment, pageArchive, deletedPage, maskedWiki)
   *
   * @param user the authenticated user
   * @param email the user's email from claims
   * @param newUserClassName the new user class name (EduIdUser or EntraIdUser)
   * @return number of rows updated (objectRole + metadata)
   */
  private int reconcileTequilaUserViaSubscription(User user, String email, String newUserClassName)
  {
    String trimmedEmail = email.trim().toLowerCase();
    int totalUpdated = 0;

    try
    {
      // Find old user in LDAP by email
      LdapUserService ldapUserService = new LdapUserService();
      User ldapUser = ldapUserService.get(trimmedEmail);

      if (ldapUser == null)
      {
        _log.debug("No LDAP user found for email " + trimmedEmail + " - skipping Tequila reconciliation");
        return 0;
      }

      String oldUserId = ldapUser.getName(); // uniqueIdentifier (GXXXXX or sciper)
      String newUserId = user.getName();
      String newUserLabel = buildPrincipalLabel(user);

      _log.debug("Found LDAP user for email " + trimmedEmail + ": old_id = " + oldUserId + " - starting reconciliation");

      // Find all objectRole entries with this old_id
      String objectRoleQuery = "SELECT * FROM objectRole WHERE principalName = ? AND principalClassName = ?";
      List<ObjectRole> ldapRoles = _datastore.byQuery(ObjectRole.class, objectRoleQuery,
          new Object[]{oldUserId, OLD_USER_CLASS_LDAP});

      // Collect wiki IDs for metadata reconciliation
      Set<Long> wikiIds = new HashSet<>();

      for (ObjectRole objectRole : ldapRoles)
      {
        if (newUserId.equals(objectRole.getPrincipalName()))
        {
          continue; // Already reconciled
        }

        // Extract wikiId from businessObjectId (assuming it's a Wiki)
        if ("ch.epfl.kis.polywiki.model.Wiki".equals(objectRole.getBusinessObjectClassName()))
        {
          wikiIds.add(objectRole.getBusinessObjectId());
        }

        objectRole.setPrincipalName(newUserId);
        objectRole.setPrincipalClassName(newUserClassName);
        objectRole.setPrincipalLabel(newUserLabel);

        _objectRoleService.update(objectRole);
        totalUpdated++;

        _log.debug(String.format("Reconciled Tequila objectRole: %s (LdapUser) -> %s (%s) (objectRole #%d)",
            oldUserId, newUserId, newUserClassName, objectRole.getId()));
      }

      // Reconcile metadata tables
      if (!wikiIds.isEmpty())
      {
        totalUpdated += reconcileMetadataTables(oldUserId, newUserId, newUserLabel, wikiIds);
      }

      // Also reconcile metadata in ALL wikis where this user has data (not just permissions)
      totalUpdated += reconcileAllMetadataForUser(oldUserId, newUserId, newUserLabel);

      return totalUpdated;
    }
    catch (Exception e)
    {
      _log.warn("Error while reconciling Tequila user via LDAP for email " + trimmedEmail, e);
      return 0;
    }
  }

  /**
   * Reconciles all metadata tables for a user across ALL wikis (not limited to permissions).
   * This catches cases where a user created content but no longer has permissions.
   */
  private int reconcileAllMetadataForUser(String oldUserId, String newUserId, String newUserLabel)
  {
    int totalUpdated = 0;

    try
    {
      // Reconcile wiki table (user created wikis)
      List<Wiki> wikis = _datastore.byQuery(Wiki.class, "SELECT * FROM wiki WHERE userId = ?", new Object[]{oldUserId});
      for (Wiki wiki : wikis)
      {
        wiki.setUserId(newUserId);
        wiki.setUserLabel(newUserLabel);
        _datastore.update(wiki);
        totalUpdated++;
        _log.debug(String.format("Reconciled wiki #%d: userId %s -> %s", wiki.getId(), oldUserId, newUserId));
      }

      // Reconcile page table
      List<Page> pages = _datastore.byQuery(Page.class, "SELECT * FROM page WHERE userId = ?", new Object[]{oldUserId});
      for (Page page : pages)
      {
        page.setUserId(newUserId);
        page.setUserLabel(newUserLabel);
        _datastore.update(page);
        totalUpdated++;
      }
      if (!pages.isEmpty())
      {
        _log.debug(String.format("Reconciled %d page(s): userId %s -> %s", pages.size(), oldUserId, newUserId));
      }

      // Reconcile comment table
      List<Comment> comments = _datastore.byQuery(Comment.class, "SELECT * FROM comment WHERE userId = ?", new Object[]{oldUserId});
      for (Comment comment : comments)
      {
        comment.setUserId(newUserId);
        comment.setUserLabel(newUserLabel);
        _datastore.update(comment);
        totalUpdated++;
      }
      if (!comments.isEmpty())
      {
        _log.debug(String.format("Reconciled %d comment(s): userId %s -> %s", comments.size(), oldUserId, newUserId));
      }

      // Reconcile pageArchive table
      List<PageArchive> archives = _datastore.byQuery(PageArchive.class, "SELECT * FROM pageArchive WHERE userId = ?", new Object[]{oldUserId});
      for (PageArchive archive : archives)
      {
        archive.setUserId(newUserId);
        archive.setUserLabel(newUserLabel);
        _datastore.update(archive);
        totalUpdated++;
      }
      if (!archives.isEmpty())
      {
        _log.debug(String.format("Reconciled %d pageArchive(s): userId %s -> %s", archives.size(), oldUserId, newUserId));
      }

      // Reconcile deletedPage table
      List<DeletedPage> deletedPages = _datastore.byQuery(DeletedPage.class, "SELECT * FROM deletedPage WHERE userId = ?", new Object[]{oldUserId});
      for (DeletedPage deletedPage : deletedPages)
      {
        deletedPage.setUserId(newUserId);
        deletedPage.setUserLabel(newUserLabel);
        _datastore.update(deletedPage);
        totalUpdated++;
      }
      if (!deletedPages.isEmpty())
      {
        _log.debug(String.format("Reconciled %d deletedPage(s): userId %s -> %s", deletedPages.size(), oldUserId, newUserId));
      }

      // Reconcile maskedWiki table
      List<MaskedWiki> maskedWikis = _datastore.byQuery(MaskedWiki.class, "SELECT * FROM maskedWiki WHERE userId = ?", new Object[]{oldUserId});
      for (MaskedWiki maskedWiki : maskedWikis)
      {
        maskedWiki.setUserId(newUserId);
        maskedWiki.setUserLabel(newUserLabel);
        _datastore.update(maskedWiki);
        totalUpdated++;
      }
      if (!maskedWikis.isEmpty())
      {
        _log.debug(String.format("Reconciled %d maskedWiki(s): userId %s -> %s", maskedWikis.size(), oldUserId, newUserId));
      }
    }
    catch (Exception e)
    {
      _log.warn("Error while reconciling all metadata for oldUserId " + oldUserId, e);
    }

    return totalUpdated;
  }

  /**
   * Reconciles metadata tables (wiki, page, comment, pageArchive, deletedPage, maskedWiki)
   * by replacing old userId with new userId.
   *
   * @param oldUserId the old user ID to replace
   * @param newUserId the new user ID
   * @param newUserLabel the new user label
   * @param wikiIds the set of wiki IDs to reconcile (scope limitation)
   * @return number of rows updated
   */
  private int reconcileMetadataTables(String oldUserId, String newUserId, String newUserLabel, Set<Long> wikiIds)
  {
    int totalUpdated = 0;

    try
    {
      for (Long wikiId : wikiIds)
      {
        // Reconcile wiki table
        totalUpdated += reconcileWiki(oldUserId, newUserId, newUserLabel, wikiId);

        // Reconcile page table
        totalUpdated += reconcilePages(oldUserId, newUserId, newUserLabel, wikiId);

        // Reconcile comment table
        totalUpdated += reconcileComments(oldUserId, newUserId, newUserLabel, wikiId);

        // Reconcile pageArchive table
        totalUpdated += reconcilePageArchive(oldUserId, newUserId, newUserLabel, wikiId);

        // Reconcile deletedPage table
        totalUpdated += reconcileDeletedPages(oldUserId, newUserId, newUserLabel, wikiId);

        // Reconcile maskedWiki table
        totalUpdated += reconcileMaskedWiki(oldUserId, newUserId, newUserLabel, wikiId);
      }
    }
    catch (Exception e)
    {
      _log.warn("Error while reconciling metadata tables for oldUserId " + oldUserId, e);
    }

    return totalUpdated;
  }

  private int reconcileWiki(String oldUserId, String newUserId, String newUserLabel, Long wikiId) throws Exception
  {
    List<Wiki> wikis = _datastore.byQuery(Wiki.class,
        "SELECT * FROM wiki WHERE id = ? AND userId = ?",
        new Object[]{wikiId, oldUserId});

    int updated = 0;
    for (Wiki wiki : wikis)
    {
      wiki.setUserId(newUserId);
      wiki.setUserLabel(newUserLabel);
      _datastore.update(wiki);
      updated++;
      _log.debug(String.format("Reconciled wiki #%d: userId %s -> %s", wiki.getId(), oldUserId, newUserId));
    }
    return updated;
  }

  private int reconcilePages(String oldUserId, String newUserId, String newUserLabel, Long wikiId) throws Exception
  {
    List<Page> pages = _datastore.byQuery(Page.class,
        "SELECT * FROM page WHERE wikiId = ? AND userId = ?",
        new Object[]{wikiId, oldUserId});

    int updated = 0;
    for (Page page : pages)
    {
      page.setUserId(newUserId);
      page.setUserLabel(newUserLabel);
      _datastore.update(page);
      updated++;
    }
    if (updated > 0)
    {
      _log.debug(String.format("Reconciled %d page(s) in wiki #%d: userId %s -> %s", updated, wikiId, oldUserId, newUserId));
    }
    return updated;
  }

  private int reconcileComments(String oldUserId, String newUserId, String newUserLabel, Long wikiId) throws Exception
  {
    List<Comment> comments = _datastore.byQuery(Comment.class,
        "SELECT * FROM comment WHERE wikiId = ? AND userId = ?",
        new Object[]{wikiId, oldUserId});

    int updated = 0;
    for (Comment comment : comments)
    {
      comment.setUserId(newUserId);
      comment.setUserLabel(newUserLabel);
      _datastore.update(comment);
      updated++;
    }
    if (updated > 0)
    {
      _log.debug(String.format("Reconciled %d comment(s) in wiki #%d: userId %s -> %s", updated, wikiId, oldUserId, newUserId));
    }
    return updated;
  }

  private int reconcilePageArchive(String oldUserId, String newUserId, String newUserLabel, Long wikiId) throws Exception
  {
    List<PageArchive> archives = _datastore.byQuery(PageArchive.class,
        "SELECT * FROM pageArchive WHERE wikiId = ? AND userId = ?",
        new Object[]{wikiId, oldUserId});

    int updated = 0;
    for (PageArchive archive : archives)
    {
      archive.setUserId(newUserId);
      archive.setUserLabel(newUserLabel);
      _datastore.update(archive);
      updated++;
    }
    if (updated > 0)
    {
      _log.debug(String.format("Reconciled %d pageArchive(s) in wiki #%d: userId %s -> %s", updated, wikiId, oldUserId, newUserId));
    }
    return updated;
  }

  private int reconcileDeletedPages(String oldUserId, String newUserId, String newUserLabel, Long wikiId) throws Exception
  {
    List<DeletedPage> deletedPages = _datastore.byQuery(DeletedPage.class,
        "SELECT * FROM deletedPage WHERE wikiId = ? AND userId = ?",
        new Object[]{wikiId, oldUserId});

    int updated = 0;
    for (DeletedPage deletedPage : deletedPages)
    {
      deletedPage.setUserId(newUserId);
      deletedPage.setUserLabel(newUserLabel);
      _datastore.update(deletedPage);
      updated++;
    }
    if (updated > 0)
    {
      _log.debug(String.format("Reconciled %d deletedPage(s) in wiki #%d: userId %s -> %s", updated, wikiId, oldUserId, newUserId));
    }
    return updated;
  }

  private int reconcileMaskedWiki(String oldUserId, String newUserId, String newUserLabel, Long wikiId) throws Exception
  {
    List<MaskedWiki> maskedWikis = _datastore.byQuery(MaskedWiki.class,
        "SELECT * FROM maskedWiki WHERE wikiId = ? AND userId = ?",
        new Object[]{wikiId, oldUserId});

    int updated = 0;
    for (MaskedWiki maskedWiki : maskedWikis)
    {
      maskedWiki.setUserId(newUserId);
      maskedWiki.setUserLabel(newUserLabel);
      _datastore.update(maskedWiki);
      updated++;
    }
    if (updated > 0)
    {
      _log.debug(String.format("Reconciled %d maskedWiki(s) for wiki #%d: userId %s -> %s", updated, wikiId, oldUserId, newUserId));
    }
    return updated;
  }

  /**
   * Builds a human readable label using the information coming from OIDC claims.
   */
  private String buildPrincipalLabel(User user)
  {
    String firstName = user.getFirstName();
    String lastName = user.getLastName();

    if ((firstName != null && !firstName.trim().isEmpty()) ||
        (lastName != null && !lastName.trim().isEmpty()))
    {
      StringBuilder builder = new StringBuilder();

      if (lastName != null && !lastName.trim().isEmpty())
      {
        builder.append(lastName.trim());
      }

      if (firstName != null && !firstName.trim().isEmpty())
      {
        if (builder.length() > 0)
        {
          builder.append(" ");
        }
        builder.append(firstName.trim());
      }

      return builder.toString();
    }

    if (user.getEmail() != null && !user.getEmail().trim().isEmpty())
    {
      return user.getEmail().trim();
    }

    return user.getName();
  }
}

