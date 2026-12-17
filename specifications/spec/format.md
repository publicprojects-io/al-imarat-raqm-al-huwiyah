---
title: "Format: Emirates ID Number (United Arab Emirates)"
identifier: al-imarat-raqm-al-huwiyah
version: 0.1.0
status: accepted
---

# Format: Emirates ID Number (United Arab Emirates)

## Written format

Fifteen digits, written 784-YYYY-NNNNNNN-C: 784 (the country's ISO numeric code), four digits that are usually but not always the year of birth, a seven-digit serial and a check digit. Vendors document a Luhn check over the fifteen digits; the issuer does not publish it, so treat a failure as a warning.

## Rules in brief

Fifteen digits beginning 784 (the country code) and a Luhn check. The issuer does not publish the check; vendors document it, so a checksum failure deserves a second look.

The rules are defined exactly, and in order, in [algorithm.md](algorithm.md).

## Normalization

`compact(value)` returns the form that is validated and stored.

The identifier with its separators (space, dot, dash, slash) removed; nothing else is touched.

Precisely: every space (U+0020), full stop `.`, hyphen-minus `-` and solidus `/` is removed, wherever it appears; every other character, including other whitespace, letters of any case and non-ASCII characters, is kept in order. See [`strip_separators`](algorithm.md#strip_separators).

`compact` is total (it returns for every string and never fails) and idempotent
(`compact(compact(x)) == compact(x)`). It decides nothing: whether the value is acceptable is
decided by `validate`, which reads `compact(value)`.

| Example | Input | `compact(input)` |
|---|---|---|
| [CV-1](test-vectors.md#cv-1) | `784-1980-1234567-8` | `784198012345678` |

## Example

`784-1980-1234567-8` is valid; its compact form is `784198012345678`.
