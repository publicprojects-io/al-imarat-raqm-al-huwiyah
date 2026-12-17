---
title: "Test vectors: Emirates ID Number (United Arab Emirates)"
identifier: al-imarat-raqm-al-huwiyah
version: 0.1.0
status: accepted
---

# Test vectors: Emirates ID Number (United Arab Emirates)

Every row is a test that an implementation MUST pass ([REQ-30](requirements.md#req-30),
[REQ-31](requirements.md#req-31)). The same vectors are in
[test-vectors.json](../test-vectors.json). Each comes from the reference implementation's
documentation and tests and is checked against it. Inputs are shown in backticks;
"(empty string)" is the empty string, and `\|` stands for a vertical bar.

## Worked examples

`Expected` is `Ok` (valid) or the error kind `validate(input)` reports. `Compact form` is
`compact(input)`.

| ID | Input | Expected | Compact form |
|---|---|---|---|
| <a id="tv-1"></a>TV-1 | `784-1980-1234567-8` | `Ok` | `784198012345678` |
| <a id="tv-2"></a>TV-2 | `78419851234567` | `Length` | `78419851234567` |
| <a id="tv-3"></a>TV-3 | `78419851234567x` | `Characters` | `78419851234567x` |
| <a id="tv-4"></a>TV-4 | `084198012345678` | `Structure` | `084198012345678` |
| <a id="tv-5"></a>TV-5 | `784098012345678` | `Checksum` | `784098012345678` |
| <a id="tv-6"></a>TV-6 | `§84-1980-1234567-8` | `Characters` | `§84198012345678` |

## Compact examples

| ID | Input | `compact(input)` |
|---|---|---|
| <a id="cv-1"></a>CV-1 | `784-1980-1234567-8` | `784198012345678` |
