# Spec: Emirates ID Number (United Arab Emirates) — C#

- **Package**: `PublicProjects.AlImaratRaqmAlHuwiyah`
- **Source**: [`src/PublicProjects.AlImaratRaqmAlHuwiyah/AlImaratRaqmAlHuwiyah.cs`](../src/PublicProjects.AlImaratRaqmAlHuwiyah/AlImaratRaqmAlHuwiyah.cs)
- **Status**: implemented
- **Twin**: the Rust crate `al-imarat-raqm-al-huwiyah`, whose spec has the same rules and worked examples
- **Rules source**: Lily Design System `al-imarat-raqm-al-huwiyah` components and validator; [Emirates ID](https://en.wikipedia.org/wiki/Emirates_ID)

This file is the contract for the package and the source of truth. Where the code, the
XML documentation, the README or the tests disagree with it, this file wins: fix the other file, or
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

### `AlImaratRaqmAlHuwiyah.Compact(string value) : string`

- The identifier with its separators (space, dot, dash, slash) removed; nothing else is touched.
- Total over strings; throws `ArgumentNullException` only for null.
- Idempotent: `Compact(Compact(x)) == Compact(x)`.

| Input | `compact` |
|---|---|
| `784-1980-1234567-8` | `784198012345678` |

## Contract

### `AlImaratRaqmAlHuwiyah.Validate(string value) : AlImaratRaqmAlHuwiyahError?`

- Validates the compact form; therefore validating `x` and validating `compact(x)` agree.
- Rules: Fifteen digits beginning 784 (the country code) and a Luhn check. The issuer does not publish the check; vendors document it, so a checksum failure deserves a second look.
- The rules are tried in this order and the first broken is returned:

1. `AlImaratRaqmAlHuwiyahError.Characters`: a character outside the identifier's alphabet, such as a letter where only digits belong, a lower-case letter, or a symbol.
2. `AlImaratRaqmAlHuwiyahError.Length`: too few or too many characters once separators are removed.
3. `AlImaratRaqmAlHuwiyahError.Structure`: a rule of the scheme is broken, such as an unassigned prefix, a reserved block, a region code that does not exist, or a serial that is never issued.
4. `AlImaratRaqmAlHuwiyahError.Checksum`: the check digit or check letter does not match the rest of the number, which usually means a typing mistake.

- Nothing is repaired: no trimming to length, padding, re-casing or guessing.
- `null` means well formed, not issued.
- For every string, the result is the same as the Rust crate's `validate`
  (`Ok(())` ↔ `null`, `Err(Error::K)` ↔ `AlImaratRaqmAlHuwiyahError.K`).

- `AlImaratRaqmAlHuwiyah.IsValid(x)` is true exactly when `Validate(x)` is null; it is false for null.
- `AlImaratRaqmAlHuwiyah.Parse(x)` throws `AlImaratRaqmAlHuwiyahException` with `Error == e` exactly when `Validate(x) == e`; otherwise it holds `Compact(x)`.
- `AlImaratRaqmAlHuwiyah.TryParse(x, out id)` returns false exactly when `Parse` would throw.
- `Value` and `ToString()` give the compact form; equality and hashing compare it.
- The constructor is private; `default` holds an empty string and was never validated.

### Error kinds

| Kind | Description | Reachable in this package |
|---|---|---|
| `AlImaratRaqmAlHuwiyahError.Characters` | `characters that cannot appear in this identifier` | yes |
| `AlImaratRaqmAlHuwiyahError.Length` | `the wrong number of characters` | yes |
| `AlImaratRaqmAlHuwiyahError.Checksum` | `the check digit or check letter does not match` | yes |
| `AlImaratRaqmAlHuwiyahError.Date` | `an embedded date that is not a real calendar date` | no |
| `AlImaratRaqmAlHuwiyahError.Structure` | `a structural rule of the scheme is broken` | yes |

No error carries any part of the input.

## Worked examples

Each row is asserted by the package's tests, and by the Rust twin's.

| Input | Result |
|---|---|
| `784-1980-1234567-8` | `null` |
| `78419851234567` | `AlImaratRaqmAlHuwiyahError.Length` |
| `78419851234567x` | `AlImaratRaqmAlHuwiyahError.Characters` |
| `084198012345678` | `AlImaratRaqmAlHuwiyahError.Structure` |
| `784098012345678` | `AlImaratRaqmAlHuwiyahError.Checksum` |
| `§84-1980-1234567-8` | `AlImaratRaqmAlHuwiyahError.Characters` |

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
2. the code in `src/PublicProjects.AlImaratRaqmAlHuwiyah/AlImaratRaqmAlHuwiyah.cs`, and the Rust twin's;
3. the XML documentation and the README;
4. the tests, including the worked examples table above.

## References

- [Emirates ID](https://en.wikipedia.org/wiki/Emirates_ID)
- Lily Design System `al-imarat-raqm-al-huwiyah-input` and `al-imarat-raqm-al-huwiyah-view` component documentation.
