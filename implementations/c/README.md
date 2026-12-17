# al-imarat-raqm-al-huwiyah-with-c

Validate the **Emirates ID Number** of **United Arab Emirates** — رقم الهوية (Raqm Al-Huwiyah) (الإمارات العربية المتحدة (Al-Imārāt Al-ʿArabiyya Al-Muttaḥida)) — in C.

- No runtime dependencies.
- One function to check a value, one type to carry a checked value.
- Every error names the rule that failed.
- Rules and worked examples are written down in a [specification](spec/index.md).
- The C twin of the Rust crate [`al-imarat-raqm-al-huwiyah`](https://github.com/publicprojects-io/al-imarat-raqm-al-huwiyah/tree/main/implementations/rust): same rules, same results.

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

Copy `include/al_imarat_raqm_al_huwiyah.h` and `src/al_imarat_raqm_al_huwiyah.c` into your project, or build the static library:

```sh
make            # build/libal_imarat_raqm_al_huwiyah.a
make test       # unit tests, worked examples, README examples, and a sanitizer run
```

or with CMake:

```sh
cmake -S . -B build/cmake && cmake --build build/cmake && ctest --test-dir build/cmake
```

The library needs a C11 compiler and nothing else: no allocation in the common case, no global state, no locale. Include it as `#include "al_imarat_raqm_al_huwiyah.h"`.

## Quick start

```c
#include "al_imarat_raqm_al_huwiyah.h"

/* A well-formed value passes. */
al_imarat_raqm_al_huwiyah_validate("784-1980-1234567-8"); /* AL_IMARAT_RAQM_AL_HUWIYAH_OK */
al_imarat_raqm_al_huwiyah_is_valid("784-1980-1234567-8"); /* true */

/* A malformed value fails with the rule it broke. */
al_imarat_raqm_al_huwiyah_validate("§84-1980-1234567-8"); /* AL_IMARAT_RAQM_AL_HUWIYAH_CHARACTERS */
```

## Tutorial

### 1. Validate what the user typed

```c
#include <assert.h>
#include "al_imarat_raqm_al_huwiyah.h"

void example_validate(void) {
    const char *typed = "784-1980-1234567-8";
    if (al_imarat_raqm_al_huwiyah_validate(typed) == AL_IMARAT_RAQM_AL_HUWIYAH_OK) {
        /* Accept the value. */
    }
    assert(al_imarat_raqm_al_huwiyah_is_valid(typed));
}
```

### 2. Tell the user what is wrong

```c
#include <assert.h>
#include <string.h>
#include "al_imarat_raqm_al_huwiyah.h"

static const char *message(al_imarat_raqm_al_huwiyah_result result) {
    switch (result) {
    case AL_IMARAT_RAQM_AL_HUWIYAH_OK:
        return "";
    case AL_IMARAT_RAQM_AL_HUWIYAH_CHARACTERS:
        return "This number contains characters that are not allowed.";
    case AL_IMARAT_RAQM_AL_HUWIYAH_LENGTH:
        return "This number has the wrong number of characters.";
    case AL_IMARAT_RAQM_AL_HUWIYAH_CHECKSUM:
        return "This number looks mistyped: its check digit does not match.";
    case AL_IMARAT_RAQM_AL_HUWIYAH_DATE:
        return "The date of birth in this number is not a real date.";
    case AL_IMARAT_RAQM_AL_HUWIYAH_STRUCTURE:
        return "This number does not follow the issuing rules.";
    }
    return "This number is not valid.";
}

void example_message(void) {
    assert(strcmp(message(al_imarat_raqm_al_huwiyah_validate("§84-1980-1234567-8")), "This number contains characters that are not allowed.") == 0);
}
```

### 3. Keep the validated value

```c
#include <assert.h>
#include <string.h>
#include "al_imarat_raqm_al_huwiyah.h"

void example_parse(void) {
    al_imarat_raqm_al_huwiyah_value id;
    if (al_imarat_raqm_al_huwiyah_parse("784-1980-1234567-8", &id) == AL_IMARAT_RAQM_AL_HUWIYAH_OK) {
        /* id.compact holds the compact form, ready to store. */
        assert(strcmp(id.compact, "784198012345678") == 0);
    }
}
```

### 4. Normalize before storing

```c
#include <assert.h>
#include <string.h>
#include "al_imarat_raqm_al_huwiyah.h"

void example_compact(void) {
    char out[64];
    /* Returns the length the compact form needs, like snprintf. */
    size_t needed = al_imarat_raqm_al_huwiyah_compact("784-1980-1234567-8", out, sizeof out);
    assert(needed < sizeof out);
    assert(strcmp(out, "784198012345678") == 0);
}
```

### 5. Check many values at once

```c
#include <assert.h>
#include "al_imarat_raqm_al_huwiyah.h"

void example_many(void) {
    const char *inputs[] = {"784-1980-1234567-8", "§84-1980-1234567-8", ""};
    size_t accepted = 0;
    size_t problems = 0;
    for (size_t i = 0; i < sizeof inputs / sizeof inputs[0]; i++) {
        if (al_imarat_raqm_al_huwiyah_is_valid(inputs[i])) {
            accepted++;
        } else {
            problems++;
        }
    }
    assert(accepted == 1 && problems == 2);
}
```

### 6. Describe an invalid value

```c
#include <assert.h>
#include <string.h>
#include "al_imarat_raqm_al_huwiyah.h"

void example_describe(void) {
    al_imarat_raqm_al_huwiyah_result result = al_imarat_raqm_al_huwiyah_validate("§84-1980-1234567-8");
    assert(result == AL_IMARAT_RAQM_AL_HUWIYAH_CHARACTERS);
    /* The description names the rule; it never contains any part of the input. */
    assert(strcmp(al_imarat_raqm_al_huwiyah_describe(result), "characters that cannot appear in this identifier") == 0);
}
```

## Examples

Every row below is a test in this package.

| Input | Result |
|---|---|
| `784-1980-1234567-8` | `AL_IMARAT_RAQM_AL_HUWIYAH_OK` |
| `78419851234567` | `AL_IMARAT_RAQM_AL_HUWIYAH_LENGTH` |
| `78419851234567x` | `AL_IMARAT_RAQM_AL_HUWIYAH_CHARACTERS` |
| `084198012345678` | `AL_IMARAT_RAQM_AL_HUWIYAH_STRUCTURE` |
| `784098012345678` | `AL_IMARAT_RAQM_AL_HUWIYAH_CHECKSUM` |
| `§84-1980-1234567-8` | `AL_IMARAT_RAQM_AL_HUWIYAH_CHARACTERS` |

## Format

Fifteen digits, written 784-YYYY-NNNNNNN-C: 784 (the country's ISO numeric code), four digits that are usually but not always the year of birth, a seven-digit serial and a check digit. Vendors document a Luhn check over the fifteen digits; the issuer does not publish it, so treat a failure as a warning.

## Validation rules

Fifteen digits beginning 784 (the country code) and a Luhn check. The issuer does not publish the check; vendors document it, so a checksum failure deserves a second look.

The rules run in order, and the first one broken is reported:

| Kind | Meaning for this identifier | Example input |
|---|---|---|
| `AL_IMARAT_RAQM_AL_HUWIYAH_CHARACTERS` | a character outside the identifier's alphabet, such as a letter where only digits belong, a lower-case letter, or a symbol | `78419851234567x` |
| `AL_IMARAT_RAQM_AL_HUWIYAH_LENGTH` | too few or too many characters once separators are removed | `78419851234567` |
| `AL_IMARAT_RAQM_AL_HUWIYAH_STRUCTURE` | a rule of the scheme is broken, such as an unassigned prefix, a reserved block, a region code that does not exist, or a serial that is never issued | `084198012345678` |
| `AL_IMARAT_RAQM_AL_HUWIYAH_CHECKSUM` | the check digit or check letter does not match the rest of the number, which usually means a typing mistake | `784098012345678` |

Nothing is repaired: a value is never trimmed, padded, re-cased or guessed. A value that breaks a
rule is reported, so the person who typed it can correct it.

## API

| Item | Purpose |
|---|---|
| `al_imarat_raqm_al_huwiyah_result al_imarat_raqm_al_huwiyah_validate(const char *value)` | Check a value: `AL_IMARAT_RAQM_AL_HUWIYAH_OK`, or the kind of the first rule it broke. |
| `bool al_imarat_raqm_al_huwiyah_is_valid(const char *value)` | Check a value when only yes or no matters. |
| `size_t al_imarat_raqm_al_huwiyah_compact(const char *value, char *out, size_t out_size)` | Write the normalized form that is validated and stored; returns the length it needs, like `snprintf`. |
| `al_imarat_raqm_al_huwiyah_validate_n`, `al_imarat_raqm_al_huwiyah_is_valid_n`, `al_imarat_raqm_al_huwiyah_compact_n` | The same, for a string given by pointer and length (which may hold NUL bytes). |
| `al_imarat_raqm_al_huwiyah_result al_imarat_raqm_al_huwiyah_parse(const char *value, al_imarat_raqm_al_huwiyah_value *out)` | Validate and keep the compact form in a `al_imarat_raqm_al_huwiyah_value`. |
| `const char *al_imarat_raqm_al_huwiyah_describe(al_imarat_raqm_al_huwiyah_result result)` | A short description of the rule, which never contains any part of the input. |
| `al_imarat_raqm_al_huwiyah_result` | `AL_IMARAT_RAQM_AL_HUWIYAH_OK` (0), `AL_IMARAT_RAQM_AL_HUWIYAH_CHARACTERS`, `AL_IMARAT_RAQM_AL_HUWIYAH_LENGTH`, `AL_IMARAT_RAQM_AL_HUWIYAH_CHECKSUM`, `AL_IMARAT_RAQM_AL_HUWIYAH_DATE`, `AL_IMARAT_RAQM_AL_HUWIYAH_STRUCTURE`. |

Every function is total over NUL-terminated strings, of any length and any bytes, and never reads or writes out of bounds. A `NULL` value is rejected as `AL_IMARAT_RAQM_AL_HUWIYAH_CHARACTERS` (and compacts to the empty string). Every public symbol starts with `al_imarat_raqm_al_huwiyah_` or `AL_IMARAT_RAQM_AL_HUWIYAH_`, so this library links together with the other libraries of its family. Full documentation is in the Doxygen comments of `include/al_imarat_raqm_al_huwiyah.h`.

## Design

- **Specification first.** [spec/index.md](spec/index.md) is the contract. A change to a rule
  changes the spec, the code, the Doxygen comments and the tests together.
- **Report, never repair.** Invalid input is reported, not corrected.
- **Total.** Validation returns for every string, including empty strings and any Unicode. A
  test feeds it multi-byte characters at every position.
- **Standalone.** No runtime dependencies, and no code shared with the other identifier
  packages in its family: it carries its own copy of every helper it uses.
- **Strict.** Built with `-std=c11 -Wall -Wextra -Wpedantic -Werror -Wconversion -Wsign-conversion`, and tested under AddressSanitizer and UndefinedBehaviorSanitizer; byte-level ASCII tests, as the Rust crate's.
- **No allocation in the common case.** The compact form is built in a 256-byte stack buffer; only a compact form longer than that (far beyond any identifier) is built on the heap, so even a very long string gets exactly the Rust crate's answer.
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
make test    # unit tests, worked examples, README examples, sanitizer run
make clean
```

## References

- [Emirates ID](https://en.wikipedia.org/wiki/Emirates_ID)
- [Specification](spec/index.md)
- Lily Design System `al-imarat-raqm-al-huwiyah-input` and `al-imarat-raqm-al-huwiyah-view` components, whose documented format
  and validator this package follows.

## License

MIT, Apache-2.0, BSD-3-Clause, GPL-2.0-only, GPL-3.0-only, OGL-UK-3.0, CC-BY-SA-4.0; see [LICENSE.md](LICENSE.md).
