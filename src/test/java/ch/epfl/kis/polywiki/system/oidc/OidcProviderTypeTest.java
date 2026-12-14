/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2025
 */

package ch.epfl.kis.polywiki.system.oidc;

import ch.epfl.kis.polywiki.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests unitaires pour OidcProviderType.
 * Vérifie l'enum des types de providers OIDC.
 */
public class OidcProviderTypeTest extends BaseWikiTest
{
  /**
   * Test que l'enum contient les valeurs attendues.
   */
  @Test
  public void testEnumValues()
  {
    OidcProviderType[] values = OidcProviderType.values();
    assertNotNull(values);
    assertEquals(2, values.length);
    
    boolean hasEntraId = false;
    boolean hasEduId = false;
    
    for (OidcProviderType type : values)
    {
      if (type == OidcProviderType.ENTRA_ID)
      {
        hasEntraId = true;
      }
      else if (type == OidcProviderType.EDU_ID)
      {
        hasEduId = true;
      }
    }
    
    assertTrue("ENTRA_ID doit être présent", hasEntraId);
    assertTrue("EDU_ID doit être présent", hasEduId);
  }

  /**
   * Test que valueOf fonctionne correctement.
   */
  @Test
  public void testValueOf()
  {
    assertEquals(OidcProviderType.ENTRA_ID, OidcProviderType.valueOf("ENTRA_ID"));
    assertEquals(OidcProviderType.EDU_ID, OidcProviderType.valueOf("EDU_ID"));
  }

  /**
   * Test qu'on peut utiliser les valeurs dans un switch.
   */
  @Test
  public void testSwitchStatement()
  {
    OidcProviderType type = OidcProviderType.ENTRA_ID;
    
    String result;
    switch (type)
    {
      case ENTRA_ID:
        result = "EntraID";
        break;
      case EDU_ID:
        result = "EduID";
        break;
      default:
        result = "Unknown";
    }
    
    assertEquals("EntraID", result);
  }
}


