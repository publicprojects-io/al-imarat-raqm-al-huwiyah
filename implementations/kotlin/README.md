# al-imarat-raqm-al-huwiyah-with-kotlin

Validate the **Emirates ID Number** of **United Arab Emirates** — رقم الهوية (Raqm Al-Huwiyah) (الإمارات العربية المتحدة (Al-Imārāt Al-ʿArabiyya Al-Muttaḥida)) — in Kotlin.

- No runtime dependencies.
- One function to check a value, one type to carry a checked value.
- Every error names the rule that failed.
- Rules and worked examples are written down in a [specification](spec/index.md).
- The Kotlin twin of the Rust crate [`al-imarat-raqm-al-huwiyah`](https://github.com/publicprojects-io/al-imarat-raqm-al-huwiyah/tree/main/implementations/rust): same rules, same results.

## Introduction

Fifteen digits, written 784-YYYY-NNNNNNN-C: 784 (the country's ISO numeric code), four digits that are usually but not always the year of birth, a seven-digit serial and a check digit. Vendors document a Luhn check over the fifteen digits; the issuer does not publish it, so treat a failure as a warning.

**Where to find it:** Printed on the Emirates ID card issued by the Federal Authority for Identity, Citizenship, Customs and Port Security (ICP), and used as the patient identifier in UAE health records.

| | |
|---|---|
| Country | United Arab Emirates (الإمارات العربية المتحدة (Al-Imārāt Al-ʿArabiyya Al-Muttaḥida)), ISO 3166 code `AE` |
| Identifier | Emirates ID Number |
| Native name | رقم الهوية (Raqm Al-Huwiyah) |
| Check digit | yes, verified by this package |

People mistype identifiers. A check digit, where the scheme has one, catches most single-digit
mistakes and swapped neighbours; format and date rules catch much of the rest. Validating at
the point of entry turns a silent data-quality problem into an immediate, specific message.

Validation is not verification. A valid value is well formed; only the issuing authority can say
whether it was issued, and to whom.

## Installation

Gradle (Kotlin DSL):

```kotlin
implementation("io.publicprojects:al-imarat-raqm-al-huwiyah-with-kotlin:0.1.1")
```

Maven:

```xml
<dependency>
  <groupId>io.publicprojects</groupId>
  <artifactId>al-imarat-raqm-al-huwiyah-with-kotlin</artifactId>
  <version>0.1.1</version>
</dependency>
```

The package targets the JVM, Java 17 or later, and its only runtime dependency is the Kotlin standard library. Its Kotlin package is `io.publicprojects.al_imarat_raqm_al_huwiyah`, so it can be used alongside the other identifier packages of this family. It is usable from Java too: the companion functions are `@JvmStatic`.

## Quick start

```kotlin
import io.publicprojects.al_imarat_raqm_al_huwiyah.AlImaratRaqmAlHuwiyah

// A well-formed value passes.
AlImaratRaqmAlHuwiyah.validate("784-1980-1234567-8") // null
AlImaratRaqmAlHuwiyah.isValid("784-1980-1234567-8") // true

// A malformed value fails with the rule it broke.
AlImaratRaqmAlHuwiyah.validate("\u00a784-1980-1234567-8") // ErrorKind.CHARACTERS
```

## Tutorial

### 1. Validate what the user typed

```kotlin
import io.publicprojects.al_imarat_raqm_al_huwiyah.AlImaratRaqmAlHuwiyah
import io.publicprojects.al_imarat_raqm_al_huwiyah.ErrorKind
import io.publicprojects.al_imarat_raqm_al_huwiyah.IdentifierException
import kotlin.test.*

val typed = "784-1980-1234567-8"
if (AlImaratRaqmAlHuwiyah.validate(typed) == null) {
    // Accept the value.
}
assertTrue(AlImaratRaqmAlHuwiyah.isValid(typed))
```

### 2. Tell the user what is wrong

```kotlin
import io.publicprojects.al_imarat_raqm_al_huwiyah.AlImaratRaqmAlHuwiyah
import io.publicprojects.al_imarat_raqm_al_huwiyah.ErrorKind
import io.publicprojects.al_imarat_raqm_al_huwiyah.IdentifierException
import kotlin.test.*

fun message(error: ErrorKind): String = when (error) {
    ErrorKind.CHARACTERS -> "This number contains characters that are not allowed."
    ErrorKind.LENGTH -> "This number has the wrong number of characters."
    ErrorKind.CHECKSUM -> "This number looks mistyped: its check digit does not match."
    ErrorKind.DATE -> "The date of birth in this number is not a real date."
    ErrorKind.STRUCTURE -> "This number does not follow the issuing rules."
}

val error = AlImaratRaqmAlHuwiyah.validate("\u00a784-1980-1234567-8")
assertEquals("This number contains characters that are not allowed.", error?.let { message(it) })
```

### 3. Keep the validated value

```kotlin
import io.publicprojects.al_imarat_raqm_al_huwiyah.AlImaratRaqmAlHuwiyah
import io.publicprojects.al_imarat_raqm_al_huwiyah.ErrorKind
import io.publicprojects.al_imarat_raqm_al_huwiyah.IdentifierException
import kotlin.test.*

val id = AlImaratRaqmAlHuwiyah.parse("784-1980-1234567-8")
assertEquals("784198012345678", id.value)
assertEquals("stored 15 characters", "stored ${id.value.length} characters")
```

### 4. Normalize before storing

```kotlin
import io.publicprojects.al_imarat_raqm_al_huwiyah.AlImaratRaqmAlHuwiyah
import io.publicprojects.al_imarat_raqm_al_huwiyah.ErrorKind
import io.publicprojects.al_imarat_raqm_al_huwiyah.IdentifierException
import kotlin.test.*

assertEquals("784198012345678", AlImaratRaqmAlHuwiyah.compact("784-1980-1234567-8"))
```

### 5. Check many values at once

```kotlin
import io.publicprojects.al_imarat_raqm_al_huwiyah.AlImaratRaqmAlHuwiyah
import io.publicprojects.al_imarat_raqm_al_huwiyah.ErrorKind
import io.publicprojects.al_imarat_raqm_al_huwiyah.IdentifierException
import kotlin.test.*

val inputs = listOf("784-1980-1234567-8", "\u00a784-1980-1234567-8", "")
val accepted = inputs.filter { AlImaratRaqmAlHuwiyah.isValid(it) }
assertEquals(listOf("784-1980-1234567-8"), accepted)

val problems = inputs.mapNotNull { AlImaratRaqmAlHuwiyah.validate(it) }
assertEquals(2, problems.size)
```

### 6. Catch an invalid value

```kotlin
import io.publicprojects.al_imarat_raqm_al_huwiyah.AlImaratRaqmAlHuwiyah
import io.publicprojects.al_imarat_raqm_al_huwiyah.ErrorKind
import io.publicprojects.al_imarat_raqm_al_huwiyah.IdentifierException
import kotlin.test.*

val thrown = assertFailsWith<IdentifierException> { AlImaratRaqmAlHuwiyah.parse("\u00a784-1980-1234567-8") }
assertEquals(ErrorKind.CHARACTERS, thrown.kind)
assertNull(AlImaratRaqmAlHuwiyah.parseOrNull("\u00a784-1980-1234567-8"))
```

## Examples

Every row below is a test in this package.

| Input | Result |
|---|---|
| `784-1980-1234567-8` | `null` |
| `78419851234567` | `ErrorKind.LENGTH` |
| `78419851234567x` | `ErrorKind.CHARACTERS` |
| `084198012345678` | `ErrorKind.STRUCTURE` |
| `784098012345678` | `ErrorKind.CHECKSUM` |
| `§84-1980-1234567-8` | `ErrorKind.CHARACTERS` |

## Format

Fifteen digits, written 784-YYYY-NNNNNNN-C: 784 (the country's ISO numeric code), four digits that are usually but not always the year of birth, a seven-digit serial and a check digit. Vendors document a Luhn check over the fifteen digits; the issuer does not publish it, so treat a failure as a warning.

## Validation rules

Fifteen digits beginning 784 (the country code) and a Luhn check. The issuer does not publish the check; vendors document it, so a checksum failure deserves a second look.

The rules run in order, and the first one broken is reported:

| Kind | Meaning for this identifier | Example input |
|---|---|---|
| `ErrorKind.CHARACTERS` | a character outside the identifier's alphabet, such as a letter where only digits belong, a lower-case letter, or a symbol | `78419851234567x` |
| `ErrorKind.LENGTH` | too few or too many characters once separators are removed | `78419851234567` |
| `ErrorKind.STRUCTURE` | a rule of the scheme is broken, such as an unassigned prefix, a reserved block, a region code that does not exist, or a serial that is never issued | `084198012345678` |
| `ErrorKind.CHECKSUM` | the check digit or check letter does not match the rest of the number, which usually means a typing mistake | `784098012345678` |

Nothing is repaired: a value is never trimmed, padded, re-cased or guessed. A value that breaks a
rule is reported, so the person who typed it can correct it.

## API

| Item | Purpose |
|---|---|
| `AlImaratRaqmAlHuwiyah.validate(value: String): ErrorKind?` | Check a value; on failure, name the rule it broke (`null` means valid). |
| `AlImaratRaqmAlHuwiyah.isValid(value: String): Boolean` | Check a value when only yes or no matters. |
| `AlImaratRaqmAlHuwiyah.compact(value: String): String` | The normalized form that is validated and stored. |
| `AlImaratRaqmAlHuwiyah` | A validated value: `parse` (throws), `parseOrNull`, `value`, `toString`, `equals`, `hashCode`, `compareTo`. |
| `ErrorKind` | `CHARACTERS`, `LENGTH`, `CHECKSUM`, `DATE`, `STRUCTURE`; `description` gives a fixed description. |
| `IdentifierException` | Thrown by `parse`; `kind` names the rule. Extends `IllegalArgumentException`. |

Parameters are non-null `String`s; a Java caller passing null gets a `NullPointerException`, a programming error rather than invalid data. Full documentation is in the KDoc.

## Design

- **Specification first.** [spec/index.md](spec/index.md) is the contract. A change to a rule
  changes the spec, the code, the KDoc and the tests together.
- **Report, never repair.** Invalid input is reported, not corrected.
- **Total.** Validation returns for every string, including empty strings and any Unicode. A
  test feeds it multi-byte characters at every position.
- **Standalone.** No runtime dependencies, and no code shared with the other identifier
  packages in its family: it carries its own copy of every helper it uses.
- **Strict.** Compiled with all warnings as errors; `AlImaratRaqmAlHuwiyah` is a final, immutable class (a plain class rather than a value class, so that Java callers see ordinary, unmangled method names).
- **Same as Rust.** Results match the Rust crate `al-imarat-raqm-al-huwiyah` for every input.

## Privacy and security

A national identifier is personal data, and in many countries a sensitive one. Validate it where
it is entered; store it only where it is needed; keep it out of logs, URLs, analytics and error
messages. This package never logs, stores or transmits anything, and its errors carry no part
of the input.

## Limitations

- A valid value is well formed, not necessarily issued, current or belonging to the person who
  presents it. Only the issuing authority can confirm that.
- Only published rules are applied. The check digit is verified.
- Rules follow the scheme as documented in the references below; issuing practice can change.

## Development

```sh
mvn verify        # compile with all warnings (and -Wextra checks) as errors, then run the tests
```

## References

- [Emirates ID](https://en.wikipedia.org/wiki/Emirates_ID)
- [Specification](spec/index.md)
- Lily Design System `al-imarat-raqm-al-huwiyah-input` and `al-imarat-raqm-al-huwiyah-view` components, whose documented format
  and validator this package follows.

## License

MIT, Apache-2.0, BSD-3-Clause, GPL-2.0-only, GPL-3.0-only, OGL-UK-3.0, CC-BY-SA-4.0; see [LICENSE.md](LICENSE.md).
