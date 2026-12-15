/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.test.ldap;

import ch.epfl.kis.core.ldap.*;
import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.service.*;
import ch.epfl.kis.polywiki.system.ApplicationResources;
import ch.epfl.kis.polywiki.test.*;
import com.unboundid.ldap.sdk.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;

import java.io.InputStream;
import java.util.Collection;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The LDAP layer against the suite's own seeded OpenLDAP
 * ({@link PolywikiTestLdap}): {@link LdapConnector}'s five read methods,
 * the factory singleton that follows the container, and the LDAP-aware
 * services — {@link LdapGroupService} (lookups, description search, eternal
 * cache) and {@link LdapUserService} (the three-attribute identity filter
 * across all three organizations) — plus the {@link LdapUser} behaviors that
 * ride on top (groups through {@code memberOf}, the guest flag).
 *
 * <p>Everything runs anonymously, exactly like production (empty
 * {@code ldap.username}); the container grants anonymous read and never
 * exposes password hashes. The service layer's static wiring (Constants,
 * the factory singleton) is forced to load first — it aims at the configured
 * production host — and the connector constructed afterwards re-points
 * {@link LdapConnector}'s static configuration at the container for the whole
 * JVM: the last statics write wins, and the singleton-backed services follow
 * it on every connection.</p>
 */
@ExtendWith(NoSevereLogsExtension.class)
class LdapConnectorTest {

  private static final String GROUPS_BASE = "ou=groups,o=epfl,c=ch";
  private static final String USERS_BASE = "ou=users,o=epfl,c=ch";

  private static LdapConnector _connector;
  private static LdapUserService _userService;

  @BeforeAll
  static void pointTheJvmAtTheSeededContainer() throws Exception {
    // The service classes read the application properties in their static
    // initializers; set them as the boot would (the shipped file, exactly
    // what ApplicationInitializer.initialize loads).
    try (InputStream in = LdapConnectorTest.class.getResourceAsStream("/polywiki.application.properties")) {
      Properties properties = new Properties();
      properties.load(in);
      ApplicationResources.setProperties(properties);
    }

    PolywikiTestLdap.ensure();

    // Force the static wiring of the LDAP layer to load first (production
    // target), then aim the whole JVM at the seeded container.
    _userService = new LdapUserService();
    LdapGroupService.instance();
    _connector = new LdapConnector(PolywikiTestLdap.host(), PolywikiTestLdap.port(), 3,
        PolywikiTestLdap.username(), PolywikiTestLdap.password(), PolywikiTestLdap.organizations());
  }

  //
  // LdapConnector
  //

  @Test
  void findFirstBySearchFilterSearchesEveryOrganization() throws LDAPException {
    SearchResultEntry entry = _connector.findFirstBySearchFilter(LdapConnector.SCOPE_SUB, "(uid=ldap-test-user1)", null);

    assertNotNull(entry);
    assertEquals("uid=ldap-test-user1,ou=users,o=epfl,c=ch", entry.getDN());
    assertEquals("111111", entry.getAttributeValue("uniqueIdentifier"));
  }

  @Test
  void findFirstBySearchFilterHonorsTheSearchBase() throws LDAPException {
    SearchResultEntry entry = _connector.findFirstBySearchFilter(LdapConnector.SCOPE_SUB,
        "(uniqueIdentifier=555555)", null, GROUPS_BASE);

    assertNotNull(entry);
    assertEquals("cn=ldap-test-group1,ou=groups,o=epfl,c=ch", entry.getDN());
    assertEquals("ldap-test-group1", entry.getAttributeValue("cn"));
  }

  @Test
  void findFirstBySearchFilterReturnsNullOnMiss() throws LDAPException {
    assertNull(_connector.findFirstBySearchFilter(LdapConnector.SCOPE_SUB, "(uid=no-such-ldap-test-user)", null));
  }

  @Test
  void findByDnReturnsTheRequestedAttributes() throws LDAPException {
    SearchResultEntry entry = _connector.findByDn("uid=ldap-test-user2,ou=users,o=epfl,c=ch",
        new String[]{"uid", "mail"});

    assertNotNull(entry);
    assertEquals("ldap-test-user2", entry.getAttributeValue("uid"));
    assertEquals("ldap-test-user2@epfl.ch", entry.getAttributeValue("mail"));
    assertNull(entry.getAttributeValue("uniqueIdentifier"), "only the requested attributes come back");
  }

  @Test
  void findByDnReturnsNullForAnUnknownDn() throws LDAPException {
    assertNull(_connector.findByDn("uid=no-such-ldap-test-user,ou=users,o=epfl,c=ch", null));
  }

  @Test
  void findReturnsEveryEntryOfTheSubtree() throws LDAPException {
    Collection<SearchResultEntry> entries = _connector.find(USERS_BASE, LdapConnector.SCOPE_SUB,
        "(objectClass=inetOrgPerson)", new String[]{"uid"});

    assertEquals(2, entries.size(), "the two seeded users");
  }

  @Test
  void bySearchFilterReturnsTheCollectionWithAttributes() throws LDAPException {
    Collection<SearchResultEntry> entries = _connector.bySearchFilter(LdapConnector.SCOPE_SUB,
        "(cn=ldap-test-*)", new String[]{"cn", "uniqueIdentifier"}, GROUPS_BASE);

    assertEquals(2, entries.size());
    for (SearchResultEntry entry : entries) {
      assertNotNull(entry.getAttributeValue("cn"));
      assertNotNull(entry.getAttributeValue("uniqueIdentifier"));
    }
  }

  @Test
  void findBySearchFilterIteratesAllOrganizations() throws LDAPException {
    // The seeded tree spreads four ldap-test-* identities over the three
    // organizations: two users, one guest, one service account.
    Collection<SearchResultEntry> entries = _connector.findBySearchFilter(LdapConnector.SCOPE_SUB,
        "(uid=ldap-test-*)", new String[]{"uid"});

    assertEquals(4, entries.size());
  }

  //
  // LdapConnectorFactory
  //

  @Test
  void factorySingletonFollowsTheContainer() throws LDAPException {
    // The factory built its connector from Constants (the production host);
    // the static configuration re-pointed in BeforeAll must have taken it
    // along — the singleton now talks to the seeded container.
    SearchResultEntry entry = LdapConnectorFactory.getLdapConnector().findFirstBySearchFilter(
        LdapConnector.SCOPE_SUB, "(uniqueIdentifier=666666)", null, GROUPS_BASE);

    assertNotNull(entry);
    assertEquals("cn=ldap-test-group2,ou=groups,o=epfl,c=ch", entry.getDN());
  }

  //
  // LdapGroupService
  //

  @Test
  void groupByUniqueIdentifierMapsTheEntry() {
    LdapGroup group = (LdapGroup) LdapGroupService.instance().byUniqueIdentifier("555555");

    assertNotNull(group);
    assertEquals("555555", group.getName(), "the principal name is the uniqueIdentifier");
    assertEquals("ldap-test-group1", group.getGroupname());
    assertEquals("Test group one (polywiki test suite)", group.getLabel());
    assertEquals("cn=ldap-test-group1,ou=groups,o=epfl,c=ch", group.getDn());
  }

  @Test
  void groupByUniqueIdentifierFullAttachesTheRawEntry() {
    LdapGroup group = (LdapGroup) LdapGroupService.instance().byUniqueIdentifierFull("666666");

    assertNotNull(group);
    assertEquals("ldap-test-group2", group.getGroupname());
    assertNotNull(group.getLdapEntry());
    assertEquals("cn=ldap-test-group2,ou=groups,o=epfl,c=ch", group.getLdapEntry().getDN());
  }

  @Test
  void groupCacheHandsOutTheSameInstance() {
    LdapGroupService service = LdapGroupService.instance();

    Group first = service.byUniqueIdentifier("555555");
    Group second = service.byUniqueIdentifier("555555");

    assertSame(first, second, "the group cache is eternal within the JVM");
  }

  @Test
  void groupByUniqueIdentifierReturnsNullOnMiss() {
    assertNull(LdapGroupService.instance().byUniqueIdentifier("999999"));
  }

  @Test
  void groupByQueryStringMatchesTheCommonName() {
    Collection<Group> groups = LdapGroupService.instance().byQueryString("ldap-test-group1");

    assertEquals(1, groups.size());
    assertEquals("ldap-test-group1", groups.iterator().next().getGroupname());
  }

  @Test
  void groupByQueryStringMatchesTheDescription() {
    // "polywiki" appears in both groups' description but in no common name.
    Collection<Group> groups = LdapGroupService.instance().byQueryString("polywiki");

    assertEquals(2, groups.size());
  }

  @Test
  void groupByQueryStringReturnsEmptyWithoutMatch() {
    assertTrue(LdapGroupService.instance().byQueryString("zzz-no-such-group").isEmpty());
  }

  @Test
  void groupServiceIsASingleton() {
    assertSame(LdapGroupService.instance(), LdapGroupService.instance());
  }

  //
  // LdapUserService
  //

  @Test
  void userGetByUsername() {
    LdapUser user = (LdapUser) _userService.get("ldap-test-user1");

    assertNotNull(user);
    assertEquals("111111", user.getName(), "the principal name is the uniqueIdentifier");
    assertEquals("ldap-test-user1", user.getUsername());
    assertEquals(111111, user.getId(), "the numeric uniqueIdentifier becomes the user id");
    assertEquals("ldap-test-user1@epfl.ch", user.getEmail());
    assertEquals("Test", user.getFirstName());
    assertEquals("One", user.getLastName());
    assertEquals("uid=ldap-test-user1,ou=users,o=epfl,c=ch", user.getDn());
  }

  @Test
  void userGetByMailResolvesTheSameIdentity() {
    LdapUser byUid = (LdapUser) _userService.get("ldap-test-user1");
    LdapUser byMail = (LdapUser) _userService.get("ldap-test-user1@epfl.ch");

    assertNotNull(byMail);
    assertEquals(byUid.getDn(), byMail.getDn());
  }

  @Test
  void userGetByUniqueIdentifierResolvesTheSameIdentity() {
    LdapUser byUid = (LdapUser) _userService.get("ldap-test-user1");
    LdapUser byId = (LdapUser) _userService.get("111111");

    assertNotNull(byId);
    assertEquals(byUid.getDn(), byId.getDn());
  }

  @Test
  void userGetReachesTheGuestAndServiceOrganizations() {
    LdapUser guest = (LdapUser) _userService.get("ldap-test-guest1");
    LdapUser service = (LdapUser) _userService.get("ldap-test-service1");

    assertNotNull(guest, "the second organization is searched");
    assertEquals("uid=ldap-test-guest1,ou=guests,o=epfl,c=ch", guest.getDn());
    assertNotNull(service, "the third organization is searched");
    assertEquals("uid=ldap-test-service1,ou=services,o=epfl,c=ch", service.getDn());
  }

  @Test
  void userGetReturnsNullOnMiss() {
    assertNull(_userService.get("no-such-ldap-test-user"));
  }

  @Test
  void userServiceDescribesItself() {
    LdapUserService service = _userService;

    assertEquals("ldap", service.getName());
    assertEquals(LdapUser.class, service.getUserClass());
  }

  //
  // LdapUser
  //

  @Test
  void userGroupsResolveThroughMemberOf() throws LDAPException {
    // memberOf is an operational attribute: it comes back only when requested
    // explicitly (a get()-fetched entry never carries it — getAttributeValues
    // then returns null and LdapUser.getGroups() NPEs; see the report). Fetch
    // the entry with the attribute requested, as getGroups() expects.
    SearchResultEntry entry = _connector.findByDn("uid=ldap-test-user1,ou=users,o=epfl,c=ch",
        new String[]{"*", "memberOf"});

    LdapUser user = new LdapUser("111111", entry);
    Collection<Group> groups = user.getGroups();

    assertEquals(2, groups.size(), "the memberof overlay published both group DNs");
    for (Group group : groups) {
      assertTrue(group.getGroupname().equals("ldap-test-group1") || group.getGroupname().equals("ldap-test-group2"),
              "unexpected group " + group.getGroupname());
    }
  }

  @Test
  void guestUserIsFlaggedByItsOrganizationalUnit() {
    LdapUser guest = (LdapUser) _userService.get("ldap-test-guest1");
    LdapUser user = (LdapUser) _userService.get("ldap-test-user1");

    assertTrue(guest.isGuest());
    assertFalse(user.isGuest());
  }
}
