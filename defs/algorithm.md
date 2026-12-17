## Steps

The input `s` is the compact form of the value (see [Normalization](format.md#normalization)).

1. **Characters and length.** `check_digits(s, [15])`: every character of `s` must be an ASCII
   digit (an empty `s` fails too), else report `Characters`; `len(s)` must be 15, else report
   `Length`.
2. **Country prefix.** `s` must start with `784` (the ISO 3166-1 numeric code of the United Arab
   Emirates), else report `Structure`.
3. **Luhn check.** `luhn_valid(s)` over all fifteen digits must hold, else report `Checksum`.
4. Accept.

## Pseudocode

```text
function validate_compact(s):
    check_digits(s, [15])                      # Characters, Length
    if s[0..3] != "784":
        report Structure                       # Structure
    if not luhn_valid(s):
        report Checksum                        # Checksum
    accept
```

## Notes

- Non-ASCII input: a non-ASCII character is never a digit, so it fails step 1 and is always
  reported as `Characters`.
- The year digits (positions 3-6) are not checked. The issuer does not publish the check digit
  algorithm; the Luhn rule follows vendor documentation, so a `Checksum` result deserves a second
  look.
