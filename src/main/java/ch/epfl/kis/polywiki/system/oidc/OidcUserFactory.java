/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2025
 */

package ch.epfl.kis.polywiki.system.oidc;

import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.service.*;
import ch.epfl.kis.polywiki.system.Factory;
import com.nimbusds.openid.connect.sdk.claims.IDTokenClaimsSet;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Factory to create OIDC users (EntraIdUser or EduIdUser)
 * based on the provider configuration.
 */
public class OidcUserFactory
{
  private static final Logger _log = LogManager.getLogger(OidcUserFactory.class.getName());

  /**
   * Creates a user from OIDC claims and provider configuration.
   *
   * @param config the OIDC provider configuration.
   * @param claims the ID token claims.
   * @return the created user (EntraIdUser or EduIdUser).
   * @throws Exception if required claims are missing or invalid.
   */
  public static User createUser(OidcProviderConfig config, IDTokenClaimsSet claims) throws Exception
  {
    // Extract the unique identifier
    String uniqueId = extractUniqueId(config, claims);

    // Validate that the ID is not empty
    if (uniqueId == null || uniqueId.trim().isEmpty())
    {
      throw new Exception("Missing required claim: " + config.getClaimUniqueId());
    }

    // Extract groups (try LDAP first, then fallback to OIDC claims)
    List<Group> groups = extractGroups(config, claims, uniqueId);

    _log.debug("Creating user with " + groups.size() + " groups for uniqueId: " + uniqueId);

    // Create the user according to the provider type
    User user;
    switch (config.getProviderType())
    {
      case ENTRA_ID:
        EntraIdUser entraIdUser = new EntraIdUser(uniqueId);
        entraIdUser.setGroups(groups);
        user = entraIdUser;
        _log.debug("Created EntraIdUser: " + uniqueId + " with " + groups.size() + " groups");
        break;
      case EDU_ID:
        EduIdUser eduIdUser = new EduIdUser(uniqueId);
        eduIdUser.setGroups(groups);
        user = eduIdUser;
        _log.debug("Created EduIdUser: " + uniqueId + " with " + groups.size() + " groups");
        break;
      default:
        throw new Exception("Unknown provider type: " + config.getProviderType());
    }
    
    // Log final groups summary
    if (!groups.isEmpty())
    {
      _log.debug("Final groups for user " + uniqueId + ":");
      for (Group group : groups)
      {
        _log.debug("  - " + (group.getGroupname() != null ? group.getGroupname() : "null") + 
                 " (id: " + (group.getName() != null ? group.getName() : "null") + ")");
      }
    }
    else
    {
      _log.debug("No groups assigned to user: " + uniqueId);
    }

    // Parse the numeric ID if possible (for Entra ID)
    if (config.getProviderType() == OidcProviderType.ENTRA_ID)
    {
      try
      {
        user.setId(Integer.parseInt(uniqueId));
      }
      catch (NumberFormatException e)
      {
        _log.debug("uniqueId is not numeric: " + uniqueId);
      }
    }

    // Extraire et setter les attributs de l'utilisateur
    setUserAttributes(config, user, claims);

    return user;
  }

  /**
   * Extracts the unique user identifier from claims.
   */
  private static String extractUniqueId(OidcProviderConfig config, IDTokenClaimsSet claims) throws Exception
  {
    String claimName = config.getClaimUniqueId();
    
    // For edu-ID which uses "sub", we use the subject directly
    if ("sub".equals(claimName))
    {
      return claims.getSubject().getValue();
    }
    
    // For other claims (like uniqueid for Entra ID)
    return (String) claims.getClaim(claimName);
  }

  /**
   * Sets user attributes from claims.
   */
  private static void setUserAttributes(OidcProviderConfig config, User user, IDTokenClaimsSet claims)
  {
    try
    {
      // Username
      String username = extractUsername(config, claims);
      if (username != null)
      {
        user.setUsername(username);
      }

      // Email
      String email = (String) claims.getClaim("email");
      if (email != null)
      {
        user.setEmail(email);
      }

      // First name
      String givenName = (String) claims.getClaim("given_name");
      if (givenName != null)
      {
        user.setFirstName(givenName);
      }

      // Last name
      String familyName = (String) claims.getClaim("family_name");
      if (familyName != null)
      {
        user.setLastName(familyName);
      }
    }
    catch (Exception e)
    {
      _log.warn("Error setting user attributes", e);
    }
  }

  /**
   * Extracts the username from claims.
   * For edu-ID, uses "guest" as default username if preferred_username is not available.
   * For Entra ID, uses preferred_username (gaspar) as configured.
   * 
   * Note: For edu-ID users, the display name in the UI uses getName() (the sub/uniqueid),
   * not the username. The username is mainly used for internal purposes.
   */
  private static String extractUsername(OidcProviderConfig config, IDTokenClaimsSet claims)
  {
    try
    {
      String claimName = config.getClaimUsername();
      String username = (String) claims.getClaim(claimName);
      
      // For edu-ID, use "guest" as fallback if preferred_username is not present
      if ((username == null || username.trim().isEmpty()) && 
          config.getProviderType() == OidcProviderType.EDU_ID)
      {
        username = "guest";
        _log.debug("Using 'guest' as username for edu-ID user (preferred_username not available)");
      }
      
      return username;
    }
    catch (Exception e)
    {
      _log.warn("Error extracting username", e);
      // For edu-ID, return "guest" even in case of error
      if (config.getProviderType() == OidcProviderType.EDU_ID)
      {
        return "guest";
      }
      return null;
    }
  }

  /**
   * Extracts groups from LDAP first, then falls back to OIDC claims if LDAP lookup fails.
   * This restores the LDAP group lookup functionality that was present before the migration.
   */
  private static List<Group> extractGroups(OidcProviderConfig config, IDTokenClaimsSet claims, String uniqueId)
  {
    List<Group> groups = new ArrayList<>();
    
    _log.debug("Extracting groups for user: " + uniqueId);
    
    // Try to get groups from LDAP first
    try
    {
      _log.debug("Attempting LDAP lookup for user: " + uniqueId);
      UserService userService = Factory.get(UserService.class);
      User ldapUser = userService.get(uniqueId, LdapUser.class);
      
      if (ldapUser != null && ldapUser instanceof LdapUser)
      {
        _log.debug("LDAP user found: " + uniqueId);
        List<Group> ldapGroups = ldapUser.getGroups();
        if (ldapGroups != null && !ldapGroups.isEmpty())
        {
          _log.debug("Retrieved " + ldapGroups.size() + " groups from LDAP for user: " + uniqueId);
          for (Group group : ldapGroups)
          {
            _log.debug("  - LDAP Group: " + (group.getGroupname() != null ? group.getGroupname() : "null") + 
                     " (id: " + (group.getName() != null ? group.getName() : "null") + ")");
          }
          return ldapGroups;
        }
        else
        {
          _log.debug("No groups found in LDAP for user: " + uniqueId);
        }
      }
      else
      {
        _log.debug("LDAP user not found for user: " + uniqueId);
      }
    }
    catch (Exception e)
    {
      _log.warn("LDAP lookup failed for user " + uniqueId + ", falling back to OIDC claims: " + e.getMessage(), e);
    }
    
    // Fallback to OIDC claims if LDAP lookup failed or returned no groups
    _log.debug("Falling back to OIDC claims for user: " + uniqueId);
    try
    {
      Object groupsClaim = claims.getClaim("groups");
      
      if (groupsClaim == null)
      {
        _log.debug("No 'groups' claim found in ID token for user: " + uniqueId);
        return groups;
      }

      _log.debug("Found 'groups' claim in ID token for user: " + uniqueId);
      List<String> groupIds = convertToGroupIdList(groupsClaim);
      
      if (groupIds != null)
      {
        _log.debug("Extracted " + groupIds.size() + " group IDs from OIDC claims");
        for (String groupId : groupIds)
        {
          if (groupId != null && !groupId.trim().isEmpty())
          {
            _log.debug("  - Processing OIDC group ID: " + groupId);
            Group group = OidcGroupFactory.createGroup(config, groupId);
            if (group != null)
            {
              groups.add(group);
              _log.debug("    Created group: " + (group.getGroupname() != null ? group.getGroupname() : "null") + 
                       " (id: " + (group.getName() != null ? group.getName() : "null") + ")");
            }
            else
            {
              _log.warn("    Failed to create group from ID: " + groupId);
            }
          }
        }
      }
      else
      {
        _log.debug("Could not convert groups claim to list for user: " + uniqueId);
      }
    }
    catch (Exception e)
    {
      _log.warn("Error extracting groups from OIDC claims for user: " + uniqueId, e);
    }
    
    _log.debug("Final groups count for user " + uniqueId + ": " + groups.size());
    
    return groups;
  }

  /**
   * Defensively convert the "groups" claim to a list of Strings.
   */
  private static List<String> convertToGroupIdList(Object groupsClaim)
  {
    if (groupsClaim instanceof List)
    {
      List<String> groupIds = new ArrayList<String>();
      for (Object groupId : (List<?>) groupsClaim)
      {
        if (groupId instanceof String)
        {
          groupIds.add((String) groupId);
        }
        else
        {
          _log.debug("Skipping non-String entry in the groups claim: " + groupId);
        }
      }
      return groupIds;
    }
    else if (groupsClaim instanceof String[])
    {
      return Arrays.asList((String[]) groupsClaim);
    }
    else if (groupsClaim instanceof String)
    {
      return Arrays.asList((String) groupsClaim);
    }

    return null;
  }
}

