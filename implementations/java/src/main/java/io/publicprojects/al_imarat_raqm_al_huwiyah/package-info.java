/**
 * Validate the Emirates ID Number of United Arab Emirates (رقم الهوية (Raqm Al-Huwiyah)).
 *
 * <p>Fifteen digits, written 784-YYYY-NNNNNNN-C: 784 (the country's ISO numeric code), four digits
 * that are usually but not always the year of birth, a seven-digit serial and a check digit.
 * Vendors document a Luhn check over the fifteen digits; the issuer does not publish it, so treat a
 * failure as a warning.
 *
 * <p>Fifteen digits beginning 784 (the country code) and a Luhn check. The issuer does not publish the
 * check; vendors document it, so a checksum failure deserves a second look.
 *
 * <p>The rules are tried in order and the first one broken is reported:
 *
 * <ul>
 *   <li>{@link ErrorKind#CHARACTERS}: a character outside the identifier's alphabet, such as a letter where only digits belong, a lower-case letter, or a symbol.</li>
 *   <li>{@link ErrorKind#LENGTH}: too few or too many characters once separators are removed.</li>
 *   <li>{@link ErrorKind#STRUCTURE}: a rule of the scheme is broken, such as an unassigned prefix, a reserved block, a region code that does not exist, or a serial that is never issued.</li>
 *   <li>{@link ErrorKind#CHECKSUM}: the check digit or check letter does not match the rest of the number, which usually means a typing mistake.</li>
 * </ul>
 *
 * <p>Nothing is repaired: a value is never trimmed to length, padded, re-cased or guessed. A
 * value that passes is well formed; it does not prove that the identifier was issued.
 *
 * <p>This package is the Java twin of the Rust crate {@code al-imarat-raqm-al-huwiyah}: same rules, same error
 * kinds, same worked examples. The contract is in {@code spec/index.md}.
 */
package io.publicprojects.al_imarat_raqm_al_huwiyah;
