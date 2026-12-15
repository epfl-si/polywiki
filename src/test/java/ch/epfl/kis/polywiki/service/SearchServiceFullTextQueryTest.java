/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.service;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Full-text search regression / injection probes.
 *
 * The generated full-text SQL must be immune to hostile search terms.
 *
 * <p>The invariant that makes that true (SearchService's javadoc says it):
 * the SQL literal can only ever contain the Base64 alphabet, so no input
 * byte can alter the statement — the clause is always the armored
 * MATCH ... AGAINST (CONVERT(FROM_BASE64('...') USING utf8mb4) ...) shape.
 * The decoded armor is the boolean-mode expression itself, where the search
 * terms travel wrapped in quotes; there the cleanup's own allowed set
 * (Constants.QUERY: letters, digits, space, ', -, ., _, @) plus the +/&
 * wrappers is the ceiling — weirdness there can only change what matches,
 * never the statement.</p>
 */
public class SearchServiceFullTextQueryTest {

  /** The armored literal inside the clause: Base64 alphabet only, non-empty. */
  private static final Pattern ARMORED_LITERAL =
      Pattern.compile("MATCH \\(title,content\\) AGAINST \\(CONVERT\\(FROM_BASE64\\('([A-Za-z0-9+/=]+)'\\) USING utf8mb4\\) IN BOOLEAN MODE\\)");

  /** Letters, digits and Constants.QUERY, plus the builder's own wrappers. */
  private static final Pattern SAFE_DECODED = Pattern.compile("^[\\p{L}\\p{Digit} '+\\\"._@-]*$");

  /** The probes from the e2e session (hostile encodings, an armored-looking
   * string, a directory-style term), plus plain single- and multi-word. */
  private static final String[] TERMS = {
      "Lorem",
      "%27",
      "%22%5C%27%29%3B--",
      "KyJ0ZXN0Ig==",
      "test",
      "lorem ipsum dolor",
  };

  @Test
  void clauseIsAlwaysTheArmoredShape() {
    for (String term : TERMS) {
      String query = fullTextQuery(term);
      Matcher matcher = ARMORED_LITERAL.matcher(query);
      assertTrue(matcher.find(),
          "the clause must be the armored MATCH ... AGAINST shape for input <" + term + ">, got: " + query);

      String armor = decodedArmor(matcher);
      assertTrue(SAFE_DECODED.matcher(armor).matches(),
          "the decoded expression must stay within the cleanup's alphabet for input <" + term + ">, got: " + armor);
    }
  }

  @Test
  void plainWordsRoundTripThroughTheArmor() {
    // The armor is lossless for clean input: unwrapped, the decoded
    // expression is exactly the words the user searched for.
    Matcher matcher = ARMORED_LITERAL.matcher(fullTextQuery("lorem ipsum"));
    assertTrue(matcher.find(), "the armored clause");
    assertEquals("+" + '"' + "lorem" + '"' + " +" + '"' + "ipsum" + '"', decodedArmor(matcher),
        "the boolean-mode expression wraps each word in a quoted + term");
  }

  private String decodedArmor(Matcher matcher) {
    return new String(Base64.getDecoder().decode(matcher.group(1)), StandardCharsets.UTF_8);
  }

  private String fullTextQuery(String words) {
    Map<String, String> parameters = new HashMap<String, String>();
    parameters.put(SearchService.PARAMETER_WORDS, words);
    parameters.put(SearchService.PARAMETER_WIKI_ID, "42");
    return SearchService.fullTextQuery(parameters, false);
  }
}
