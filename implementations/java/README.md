# al-imarat-raqm-al-huwiyah-with-java

Validate the **Emirates ID Number** of **United Arab Emirates** — رقم الهوية (Raqm Al-Huwiyah) (الإمارات العربية المتحدة (Al-Imārāt Al-ʿArabiyya Al-Muttaḥida)) — in Java.

- No runtime dependencies.
- One function to check a value, one type to carry a checked value.
- Every error names the rule that failed.
- Rules and worked examples are written down in a [specification](spec/index.md).
- The Java twin of the Rust crate [`al-imarat-raqm-al-huwiyah`](https://github.com/publicprojects-io/al-imarat-raqm-al-huwiyah/tree/main/implementations/rust): same rules, same results.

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

Maven:

```xml
<dependency>
  <groupId>io.publicprojects</groupId>
  <artifactId>al-imarat-raqm-al-huwiyah-with-java</artifactId>
  <version>0.1.0</version>
</dependency>
```

Gradle:

```kotlin
implementation("io.publicprojects:al-imarat-raqm-al-huwiyah-with-java:0.1.0")
```

The package needs Java 17 or later. Its Java package is `io.publicprojects.al_imarat_raqm_al_huwiyah` (the JPMS module has the same name), so it can be used alongside the other identifier packages of this family.

## Quick start

```java
import io.publicprojects.al_imarat_raqm_al_huwiyah.AlImaratRaqmAlHuwiyah;

// A well-formed value passes.
AlImaratRaqmAlHuwiyah.validate("784-1980-1234567-8"); // Optional.empty
AlImaratRaqmAlHuwiyah.isValid("784-1980-1234567-8"); // true

// A malformed value fails with the rule it broke.
AlImaratRaqmAlHuwiyah.validate("\u00a784-1980-1234567-8"); // Optional[CHARACTERS]
```

## Tutorial

### 1. Validate what the user typed

```java
import io.publicprojects.al_imarat_raqm_al_huwiyah.AlImaratRaqmAlHuwiyah;
import io.publicprojects.al_imarat_raqm_al_huwiyah.ErrorKind;
import io.publicprojects.al_imarat_raqm_al_huwiyah.IdentifierException;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;

String typed = "784-1980-1234567-8";
if (AlImaratRaqmAlHuwiyah.validate(typed).isEmpty()) {
    // Accept the value.
}
assertTrue(AlImaratRaqmAlHuwiyah.isValid(typed));
```

### 2. Tell the user what is wrong

```java
import io.publicprojects.al_imarat_raqm_al_huwiyah.AlImaratRaqmAlHuwiyah;
import io.publicprojects.al_imarat_raqm_al_huwiyah.ErrorKind;
import io.publicprojects.al_imarat_raqm_al_huwiyah.IdentifierException;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;

java.util.function.Function<ErrorKind, String> message = error -> switch (error) {
        case CHARACTERS -> "This number contains characters that are not allowed.";
        case LENGTH -> "This number has the wrong number of characters.";
        case CHECKSUM -> "This number looks mistyped: its check digit does not match.";
        case DATE -> "The date of birth in this number is not a real date.";
        case STRUCTURE -> "This number does not follow the issuing rules.";
};

Optional<ErrorKind> error = AlImaratRaqmAlHuwiyah.validate("\u00a784-1980-1234567-8");
assertEquals("This number contains characters that are not allowed.", error.map(message).orElse(""));
```

### 3. Keep the validated value

```java
import io.publicprojects.al_imarat_raqm_al_huwiyah.AlImaratRaqmAlHuwiyah;
import io.publicprojects.al_imarat_raqm_al_huwiyah.ErrorKind;
import io.publicprojects.al_imarat_raqm_al_huwiyah.IdentifierException;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;

AlImaratRaqmAlHuwiyah id = AlImaratRaqmAlHuwiyah.parse("784-1980-1234567-8");
assertEquals("784198012345678", id.value());
assertEquals("stored 15 characters", "stored " + id.value().length() + " characters");
```

### 4. Normalize before storing

```java
import io.publicprojects.al_imarat_raqm_al_huwiyah.AlImaratRaqmAlHuwiyah;
import io.publicprojects.al_imarat_raqm_al_huwiyah.ErrorKind;
import io.publicprojects.al_imarat_raqm_al_huwiyah.IdentifierException;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;

assertEquals("784198012345678", AlImaratRaqmAlHuwiyah.compact("784-1980-1234567-8"));
```

### 5. Check many values at once

```java
import io.publicprojects.al_imarat_raqm_al_huwiyah.AlImaratRaqmAlHuwiyah;
import io.publicprojects.al_imarat_raqm_al_huwiyah.ErrorKind;
import io.publicprojects.al_imarat_raqm_al_huwiyah.IdentifierException;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;

List<String> inputs = List.of("784-1980-1234567-8", "\u00a784-1980-1234567-8", "");
List<String> accepted = inputs.stream().filter(AlImaratRaqmAlHuwiyah::isValid).toList();
assertEquals(List.of("784-1980-1234567-8"), accepted);

long problems = inputs.stream().map(AlImaratRaqmAlHuwiyah::validate).filter(Optional::isPresent).count();
assertEquals(2, problems);
```

### 6. Catch an invalid value

```java
import io.publicprojects.al_imarat_raqm_al_huwiyah.AlImaratRaqmAlHuwiyah;
import io.publicprojects.al_imarat_raqm_al_huwiyah.ErrorKind;
import io.publicprojects.al_imarat_raqm_al_huwiyah.IdentifierException;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;

IdentifierException thrown = assertThrows(IdentifierException.class, () -> AlImaratRaqmAlHuwiyah.parse("\u00a784-1980-1234567-8"));
assertEquals(ErrorKind.CHARACTERS, thrown.kind());
assertTrue(AlImaratRaqmAlHuwiyah.tryParse("\u00a784-1980-1234567-8").isEmpty());
```

## Examples

Every row below is a test in this package.

| Input | Result |
|---|---|
| `784-1980-1234567-8` | `Optional.empty()` |
| `78419851234567` | `Optional.of(ErrorKind.LENGTH)` |
| `78419851234567x` | `Optional.of(ErrorKind.CHARACTERS)` |
| `084198012345678` | `Optional.of(ErrorKind.STRUCTURE)` |
| `784098012345678` | `Optional.of(ErrorKind.CHECKSUM)` |
| `§84-1980-1234567-8` | `Optional.of(ErrorKind.CHARACTERS)` |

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
| `AlImaratRaqmAlHuwiyah.validate(String) : Optional<ErrorKind>` | Check a value; on failure, name the rule it broke. |
| `AlImaratRaqmAlHuwiyah.isValid(String) : boolean` | Check a value when only yes or no matters. |
| `AlImaratRaqmAlHuwiyah.compact(String) : String` | The normalized form that is validated and stored. |
| `AlImaratRaqmAlHuwiyah` | A validated value: `parse` (throws), `tryParse` (returns `Optional`), `value`, `toString`, `equals`, `hashCode`, `compareTo`. |
| `ErrorKind` | `CHARACTERS`, `LENGTH`, `CHECKSUM`, `DATE`, `STRUCTURE`; `description()` gives a fixed description. |
| `IdentifierException` | Thrown by `parse`; `kind()` names the rule. Extends `IllegalArgumentException`. |

A null string is a programming error, not invalid data: every method throws `NullPointerException` for it. Full documentation is in the Javadoc.

## Design

- **Specification first.** [spec/index.md](spec/index.md) is the contract. A change to a rule
  changes the spec, the code, the Javadoc and the tests together.
- **Report, never repair.** Invalid input is reported, not corrected.
- **Total.** Validation returns for every string, including empty strings and any Unicode. A
  test feeds it multi-byte characters at every position.
- **Standalone.** No runtime dependencies, and no code shared with the other identifier
  packages in its family: it carries its own copy of every helper it uses.
- **Strict.** Compiled with `-Xlint:all -Werror`; the class is final and immutable.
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
mvn verify        # compile with all lint warnings as errors, then run the tests
mvn javadoc:javadoc
```

## References

- [Emirates ID](https://en.wikipedia.org/wiki/Emirates_ID)
- [Specification](spec/index.md)
- Lily Design System `al-imarat-raqm-al-huwiyah-input` and `al-imarat-raqm-al-huwiyah-view` components, whose documented format
  and validator this package follows.

## License

MIT, Apache-2.0, BSD-3-Clause, GPL-2.0-only, GPL-3.0-only, OGL-UK-3.0, CC-BY-SA-4.0; see [LICENSE.md](LICENSE.md).
