# al-imarat-raqm-al-huwiyah-with-php

Validate the **Emirates ID Number** of **United Arab Emirates** — رقم الهوية (Raqm Al-Huwiyah) (الإمارات العربية المتحدة (Al-Imārāt Al-ʿArabiyya Al-Muttaḥida)) — in PHP.

- No runtime dependencies.
- One function to check a value, one type to carry a checked value.
- Every error names the rule that failed.
- Rules and worked examples are written down in a [specification](spec/index.md).
- The PHP twin of the Rust crate [`al-imarat-raqm-al-huwiyah`](https://github.com/publicprojects-io/al-imarat-raqm-al-huwiyah/tree/main/implementations/rust): same rules, same results.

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

```sh
composer require publicprojects/al-imarat-raqm-al-huwiyah-with-php
```

The package needs PHP 8.1 or later and no extension beyond the core. Its namespace is `PublicProjects\AlImaratRaqmAlHuwiyah`, so it can be used alongside the other identifier packages of this family.

## Quick start

```php
use PublicProjects\AlImaratRaqmAlHuwiyah\AlImaratRaqmAlHuwiyah;

// A well-formed value passes.
AlImaratRaqmAlHuwiyah::validate('784-1980-1234567-8'); // null
AlImaratRaqmAlHuwiyah::isValid('784-1980-1234567-8'); // true

// A malformed value fails with the rule it broke.
AlImaratRaqmAlHuwiyah::validate('§84-1980-1234567-8'); // ErrorKind::Characters
```

## Tutorial

### 1. Validate what the user typed

```php
use PublicProjects\AlImaratRaqmAlHuwiyah\AlImaratRaqmAlHuwiyah;

$typed = '784-1980-1234567-8';
if (AlImaratRaqmAlHuwiyah::validate($typed) === null) {
    // Accept the value.
    echo "accepted\n";
}

// Prints:
// accepted
```

### 2. Tell the user what is wrong

```php
use PublicProjects\AlImaratRaqmAlHuwiyah\AlImaratRaqmAlHuwiyah;
use PublicProjects\AlImaratRaqmAlHuwiyah\ErrorKind;

$message = fn (ErrorKind $error): string => match ($error) {
    ErrorKind::Characters => 'This number contains characters that are not allowed.',
    ErrorKind::Length => 'This number has the wrong number of characters.',
    ErrorKind::Checksum => 'This number looks mistyped: its check digit does not match.',
    ErrorKind::Date => 'The date of birth in this number is not a real date.',
    ErrorKind::Structure => 'This number does not follow the issuing rules.',
};

$error = AlImaratRaqmAlHuwiyah::validate('§84-1980-1234567-8');
if ($error !== null) {
    echo $message($error), "\n";
}

// Prints:
// This number contains characters that are not allowed.
```

### 3. Keep the validated value

```php
use PublicProjects\AlImaratRaqmAlHuwiyah\AlImaratRaqmAlHuwiyah;

$id = AlImaratRaqmAlHuwiyah::parse('784-1980-1234567-8');
echo $id, "\n";
echo 'stored ', strlen($id->value()), " characters\n";

// Prints:
// 784198012345678
// stored 15 characters
```

### 4. Normalize before storing

```php
use PublicProjects\AlImaratRaqmAlHuwiyah\AlImaratRaqmAlHuwiyah;

echo AlImaratRaqmAlHuwiyah::compact('784-1980-1234567-8'), "\n";

// Prints:
// 784198012345678
```

### 5. Check many values at once

```php
use PublicProjects\AlImaratRaqmAlHuwiyah\AlImaratRaqmAlHuwiyah;

$inputs = ['784-1980-1234567-8', '§84-1980-1234567-8', ''];
$accepted = array_values(array_filter($inputs, AlImaratRaqmAlHuwiyah::isValid(...)));
$problems = count($inputs) - count($accepted);
echo count($accepted), ' ', $problems, "\n";

// Prints:
// 1 2
```

### 6. Catch an invalid value

```php
use PublicProjects\AlImaratRaqmAlHuwiyah\AlImaratRaqmAlHuwiyah;
use PublicProjects\AlImaratRaqmAlHuwiyah\IdentifierException;

try {
    AlImaratRaqmAlHuwiyah::parse('§84-1980-1234567-8');
} catch (IdentifierException $e) {
    echo $e->kind()->name, "\n";
    echo $e->getMessage(), "\n";
}
echo AlImaratRaqmAlHuwiyah::tryParse('§84-1980-1234567-8') === null ? 'null' : 'parsed', "\n";

// Prints:
// Characters
// characters that cannot appear in this identifier
// null
```

## Examples

Every row below is a test in this package.

| Input | Result |
|---|---|
| `784-1980-1234567-8` | `null` |
| `78419851234567` | `ErrorKind::Length` |
| `78419851234567x` | `ErrorKind::Characters` |
| `084198012345678` | `ErrorKind::Structure` |
| `784098012345678` | `ErrorKind::Checksum` |
| `§84-1980-1234567-8` | `ErrorKind::Characters` |

## Format

Fifteen digits, written 784-YYYY-NNNNNNN-C: 784 (the country's ISO numeric code), four digits that are usually but not always the year of birth, a seven-digit serial and a check digit. Vendors document a Luhn check over the fifteen digits; the issuer does not publish it, so treat a failure as a warning.

## Validation rules

Fifteen digits beginning 784 (the country code) and a Luhn check. The issuer does not publish the check; vendors document it, so a checksum failure deserves a second look.

The rules run in order, and the first one broken is reported:

| Kind | Meaning for this identifier | Example input |
|---|---|---|
| `ErrorKind::Characters` | a character outside the identifier's alphabet, such as a letter where only digits belong, a lower-case letter, or a symbol | `78419851234567x` |
| `ErrorKind::Length` | too few or too many characters once separators are removed | `78419851234567` |
| `ErrorKind::Structure` | a rule of the scheme is broken, such as an unassigned prefix, a reserved block, a region code that does not exist, or a serial that is never issued | `084198012345678` |
| `ErrorKind::Checksum` | the check digit or check letter does not match the rest of the number, which usually means a typing mistake | `784098012345678` |

Nothing is repaired: a value is never trimmed, padded, re-cased or guessed. A value that breaks a
rule is reported, so the person who typed it can correct it.

## API

| Item | Purpose |
|---|---|
| `AlImaratRaqmAlHuwiyah::validate(string $value): ?ErrorKind` | Check a value; on failure, name the rule it broke. |
| `AlImaratRaqmAlHuwiyah::isValid(string $value): bool` | Check a value when only yes or no matters. |
| `AlImaratRaqmAlHuwiyah::compact(string $value): string` | The normalized form that is validated and stored. |
| `AlImaratRaqmAlHuwiyah` | A validated value: `parse` (throws), `tryParse` (returns `null`), `value`, `__toString`, `equals`, `jsonSerialize`. |
| `ErrorKind` | A string-backed enum: `Characters`, `Length`, `Checksum`, `Date`, `Structure`; `description()` gives a fixed description. |
| `IdentifierException` | Thrown by `parse`; `kind()` names the rule. Extends `InvalidArgumentException`. |

Every method takes a `string` under `declare(strict_types=1)`; a non-string is a `TypeError`, not invalid data. Full documentation is in the PHPDoc comments.

## Design

- **Specification first.** [spec/index.md](spec/index.md) is the contract. A change to a rule
  changes the spec, the code, the PHPDoc and the tests together.
- **Report, never repair.** Invalid input is reported, not corrected.
- **Total.** Validation returns for every string, including empty strings and any Unicode. A
  test feeds it multi-byte characters at every position.
- **Standalone.** No runtime dependencies, and no code shared with the other identifier
  packages in its family: it carries its own copy of every helper it uses.
- **Strict.** `declare(strict_types=1)` in every file; checked by PHPStan at its highest level; the class is final and immutable.
- **Bytes, like Rust.** PHP strings are bytes, as Rust's are, so the validator reads them byte by byte with ASCII-only tests; no `mbstring` needed.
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
composer install
vendor/bin/phpunit   # unit tests, worked examples and the README examples
```

## References

- [Emirates ID](https://en.wikipedia.org/wiki/Emirates_ID)
- [Specification](spec/index.md)
- Lily Design System `al-imarat-raqm-al-huwiyah-input` and `al-imarat-raqm-al-huwiyah-view` components, whose documented format
  and validator this package follows.

## License

MIT, Apache-2.0, BSD-3-Clause, GPL-2.0-only, GPL-3.0-only, OGL-UK-3.0, CC-BY-SA-4.0; see [LICENSE.md](LICENSE.md).
