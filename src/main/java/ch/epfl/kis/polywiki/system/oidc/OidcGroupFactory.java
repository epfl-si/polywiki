/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2025
 */

package ch.epfl.kis.polywiki.system.oidc;

import ch.epfl.kis.polywiki.model.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Factory pour créer des groupes OIDC (EntraIdGroup ou EduIdGroup)
 * en fonction de la configuration du provider.
 */
public class OidcGroupFactory
{
  /**
   * Crée un groupe à partir d'un ID de groupe et de la configuration du provider.
   *
   * @param config la configuration du provider OIDC.
   * @param groupId l'identifiant du groupe.
   * @return le groupe créé (EntraIdGroup ou EduIdGroup).
   */
  public static Group createGroup(OidcProviderConfig config, String groupId)
  {
    switch (config.getProviderType())
    {
      case ENTRA_ID:
        return new EntraIdGroup(groupId);
      case EDU_ID:
        return new EduIdGroup(groupId);
      default:
        throw new IllegalArgumentException("Unknown provider type: " + config.getProviderType());
    }
  }

  /**
   * Crée une liste de groupes à partir d'une liste d'IDs de groupes.
   *
   * @param config la configuration du provider OIDC.
   * @param groupIds la liste des identifiants de groupes.
   * @return la liste des groupes créés.
   */
  public static List<Group> createGroups(OidcProviderConfig config, List<String> groupIds)
  {
    List<Group> groups = new ArrayList<>();
    
    if (groupIds == null)
    {
      return groups;
    }
    
    for (String groupId : groupIds)
    {
      // Filtrer les IDs null ou vides
      if (groupId != null && !groupId.trim().isEmpty())
      {
        Group group = createGroup(config, groupId);
        groups.add(group);
      }
    }
    
    return groups;
  }
}


