# Spec: Emirates ID Number (United Arab Emirates) — C

- **Package**: `al-imarat-raqm-al-huwiyah-with-c`
- **Source**: [`src/al_imarat_raqm_al_huwiyah.c`](../src/al_imarat_raqm_al_huwiyah.c)
- **Status**: implemented
- **Twin**: the Rust crate `al-imarat-raqm-al-huwiyah`, whose spec has the same rules and worked examples
- **Rules source**: Lily Design System `al-imarat-raqm-al-huwiyah` components and validator; [Emirates ID](https://en.wikipedia.org/wiki/Emirates_ID)

This file is the contract for the package and the source of truth. Where the code, the
Doxygen comments, the README or the tests disagree with it, this file wins: fix the other file, or
change this spec on purpose and bring the others, and the Rust twin, into line in the same change.

## Identifier

| | |
|---|---|
| Country | United Arab Emirates (الإمارات العربية المتحدة (Al-Imārāt Al-ʿArabiyya Al-Muttaḥida)) |
| ISO 3166 code | `AE` |
| Identifier | Emirates ID Number |
| Native name | رقم الهوية (Raqm Al-Huwiyah) |
| Check digit | yes |

Fifteen digits, written 784-YYYY-NNNNNNN-C: 784 (the country's ISO numeric code), four digits that are usually but not always the year of birth, a seven-digit serial and a check digit. Vendors document a Luhn check over the fifteen digits; the issuer does not publish it, so treat a failure as a warning.

Where a person finds it: Printed on the Emirates ID card issued by the Federal Authority for Identity, Citizenship, Customs and Port Security (ICP), and used as the patient identifier in UAE health records.

## Format

Fifteen digits, written 784-YYYY-NNNNNNN-C: 784 (the country's ISO numeric code), four digits that are usually but not always the year of birth, a seven-digit serial and a check digit. Vendors document a Luhn check over the fifteen digits; the issuer does not publish it, so treat a failure as a warning.

## Normalization

### `size_t al_imarat_raqm_al_huwiyah_compact(const char *value, char *out, size_t out_size)`

- The identifier with its separators (space, dot, dash, slash) removed; nothing else is touched.
- Total over strings; `NULL` compacts to the empty string; returns the full length and writes at most `out_size` bytes, NUL included.
- Idempotent: `compact(compact(x)) == compact(x)`.

| Input | `compact` |
|---|---|
| `784-1980-1234567-8` | `784198012345678` |

## Contract

### `al_imarat_raqm_al_huwiyah_result al_imarat_raqm_al_huwiyah_validate(const char *value)`

- Validates the compact form; therefore validating `x` and validating `compact(x)` agree.
- Rules: Fifteen digits beginning 784 (the country code) and a Luhn check. The issuer does not publish the check; vendors document it, so a checksum failure deserves a second look.
- The rules are tried in this order and the first broken is returned:

1. `AL_IMARAT_RAQM_AL_HUWIYAH_CHARACTERS`: a character outside the identifier's alphabet, such as a letter where only digits belong, a lower-case letter, or a symbol.
2. `AL_IMARAT_RAQM_AL_HUWIYAH_LENGTH`: too few or too many characters once separators are removed.
3. `AL_IMARAT_RAQM_AL_HUWIYAH_STRUCTURE`: a rule of the scheme is broken, such as an unassigned prefix, a reserved block, a region code that does not exist, or a serial that is never issued.
4. `AL_IMARAT_RAQM_AL_HUWIYAH_CHECKSUM`: the check digit or check letter does not match the rest of the number, which usually means a typing mistake.

- Nothing is repaired: no trimming to length, padding, re-casing or guessing.
- `AL_IMARAT_RAQM_AL_HUWIYAH_OK` means well formed, not issued.
- For every string, the result is the same as the Rust crate's `validate`
  (`Ok(())` ↔ `AL_IMARAT_RAQM_AL_HUWIYAH_OK`, `Err(Error::K)` ↔ `AL_IMARAT_RAQM_AL_HUWIYAH_K`).

- `al_imarat_raqm_al_huwiyah_validate` returns `AL_IMARAT_RAQM_AL_HUWIYAH_OK` (zero) or exactly one of the five error kinds; `NULL` gives `AL_IMARAT_RAQM_AL_HUWIYAH_CHARACTERS`.
- `al_imarat_raqm_al_huwiyah_is_valid(x)` is true exactly when `al_imarat_raqm_al_huwiyah_validate(x)` is `AL_IMARAT_RAQM_AL_HUWIYAH_OK`.
- `al_imarat_raqm_al_huwiyah_compact(x, out, size)` returns the length of the compact form and, when `out` is not `NULL` and `size` is not zero, writes as much of it as fits followed by a NUL (as `snprintf` does); `out` may be `NULL` (then nothing is written).
- `al_imarat_raqm_al_huwiyah_parse(x, &v)` returns what `al_imarat_raqm_al_huwiyah_validate(x)` returns; on `AL_IMARAT_RAQM_AL_HUWIYAH_OK`, `v.compact` holds the compact form, otherwise the empty string.
- `al_imarat_raqm_al_huwiyah_describe(k)` returns the fixed description of `k`, the same text as the Rust crate's `Display`.

### Error kinds

| Kind | Description | Reachable in this package |
|---|---|---|
| `AL_IMARAT_RAQM_AL_HUWIYAH_CHARACTERS` | `characters that cannot appear in this identifier` | yes |
| `AL_IMARAT_RAQM_AL_HUWIYAH_LENGTH` | `the wrong number of characters` | yes |
| `AL_IMARAT_RAQM_AL_HUWIYAH_CHECKSUM` | `the check digit or check letter does not match` | yes |
| `AL_IMARAT_RAQM_AL_HUWIYAH_DATE` | `an embedded date that is not a real calendar date` | no |
| `AL_IMARAT_RAQM_AL_HUWIYAH_STRUCTURE` | `a structural rule of the scheme is broken` | yes |

No error carries any part of the input.

## Worked examples

Each row is asserted by the package's tests, and by the Rust twin's.

| Input | Result |
|---|---|
| `784-1980-1234567-8` | `AL_IMARAT_RAQM_AL_HUWIYAH_OK` |
| `78419851234567` | `AL_IMARAT_RAQM_AL_HUWIYAH_LENGTH` |
| `78419851234567x` | `AL_IMARAT_RAQM_AL_HUWIYAH_CHARACTERS` |
| `084198012345678` | `AL_IMARAT_RAQM_AL_HUWIYAH_STRUCTURE` |
| `784098012345678` | `AL_IMARAT_RAQM_AL_HUWIYAH_CHECKSUM` |
| `§84-1980-1234567-8` | `AL_IMARAT_RAQM_AL_HUWIYAH_CHARACTERS` |

## Invariants

- Pure: no I/O, no global state, no locale; the same input always gives the same result.
- Total: no string makes validation fail with anything other than an error kind, including empty
  strings, multi-byte characters at any position and strings of any length.
- No runtime dependencies, no code shared with other packages.
- Errors never echo the input.

## Out of scope

- Whether the identifier was issued, is current, or belongs to a particular person.
- Formatting an identifier for display with separators.
- Other identifiers issued by the same authority with a different shape.

## Change workflow

A change to a rule, a signature or an error condition updates, together and in the same change:

1. this file, and the Rust twin's spec;
2. the code in `src/al_imarat_raqm_al_huwiyah.c`, and the Rust twin's;
3. the Doxygen comments and the README;
4. the tests, including the worked examples table above.

## References

- [Emirates ID](https://en.wikipedia.org/wiki/Emirates_ID)
- Lily Design System `al-imarat-raqm-al-huwiyah-input` and `al-imarat-raqm-al-huwiyah-view` component documentation.
