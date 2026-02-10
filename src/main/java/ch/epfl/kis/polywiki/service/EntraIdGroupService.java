/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2025
 */

package ch.epfl.kis.polywiki.service;

import ch.epfl.kis.polywiki.model.*;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Service for managing EntraID groups.
 * This implementation works with groups from OIDC claims (user's groups only).
 * It does not make external API calls to Microsoft Graph.
 */
public class EntraIdGroupService
{
  private static EntraIdGroupService _instance;

  /**
   * Returns the singleton instance of EntraIdGroupService.
   *
   * @return the singleton instance.
   */
  public static synchronized EntraIdGroupService instance()
  {
    if (_instance == null)
    {
      _instance = new EntraIdGroupService();
    }

    return _instance;
  }

  /**
   * Private constructor for singleton pattern.
   */
  private EntraIdGroupService()
  {
  }

  /**
   * Returns a group by its unique identifier (UUID from Entra ID).
   * Only searches within the current user's groups.
   *
   * @param uniqueIdentifier the group UUID.
   * @return the Group, or null if not found.
   */
  public Group byUniqueIdentifier(String uniqueIdentifier)
  {
    if (uniqueIdentifier == null || uniqueIdentifier.trim().isEmpty())
    {
      return null;
    }

    // Get current user from security context
    User currentUser = SecurityService.getUserIfAny();

    if (currentUser == null)
    {
      return null;
    }

    // Search in user's groups
    List<Group> userGroups = currentUser.getGroups();

    if (userGroups == null || userGroups.isEmpty())
    {
      return null;
    }

    for (Group group : userGroups)
    {
      if (group instanceof EntraIdGroup)
      {
        EntraIdGroup entraIdGroup = (EntraIdGroup) group;
        if (uniqueIdentifier.equals(entraIdGroup.getGroupId()))
        {
          return entraIdGroup;
        }
      }
    }

    return null;
  }

  /**
   * Searches for groups by query string.
   * Only searches within the current user's groups.
   * Matches against group ID (since we don't have display names from claims).
   *
   * @param queryString the query string (can be partial group ID).
   * @return a collection of matching groups.
   */
  public Collection<Group> byQueryString(String queryString)
  {
    List<Group> results = new ArrayList<>();

    if (queryString == null || queryString.trim().isEmpty())
    {
      return results;
    }

    String query = queryString.trim().toLowerCase();

    // Get current user from security context
    User currentUser = SecurityService.getUserIfAny();

    if (currentUser == null)
    {
      return results;
    }

    // Search in user's groups
    List<Group> userGroups = currentUser.getGroups();

    if (userGroups == null || userGroups.isEmpty())
    {
      return results;
    }

    for (Group group : userGroups)
    {
      if (group instanceof EntraIdGroup)
      {
        EntraIdGroup entraIdGroup = (EntraIdGroup) group;
        String groupId = entraIdGroup.getGroupId().toLowerCase();

        // Match if query is contained in group ID
        if (groupId.contains(query))
        {
          results.add(entraIdGroup);
        }
      }
    }

    return results;
  }

  /**
   * Returns all groups of the current user.
   *
   * @return a collection of all user's groups.
   */
  public Collection<Group> getAllUserGroups()
  {
    // Get current user from security context
    User currentUser = SecurityService.getUserIfAny();

    if (currentUser == null)
    {
      return new ArrayList<>();
    }

    List<Group> userGroups = currentUser.getGroups();

    if (userGroups == null)
    {
      return new ArrayList<>();
    }

    return new ArrayList<>(userGroups);
  }
}

