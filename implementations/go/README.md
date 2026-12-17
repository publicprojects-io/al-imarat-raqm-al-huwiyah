# al-imarat-raqm-al-huwiyah-with-go

Validate the **Emirates ID Number** of **United Arab Emirates** — رقم الهوية (Raqm Al-Huwiyah) (الإمارات العربية المتحدة (Al-Imārāt Al-ʿArabiyya Al-Muttaḥida)) — in Go.

- No runtime dependencies.
- One function to check a value, one type to carry a checked value.
- Every error names the rule that failed.
- Rules and worked examples are written down in a [specification](spec/index.md).
- The Go twin of the Rust crate [`al-imarat-raqm-al-huwiyah`](https://github.com/publicprojects-io/al-imarat-raqm-al-huwiyah/tree/main/implementations/rust): same rules, same results.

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
go get github.com/publicprojects-io/al-imarat-raqm-al-huwiyah/implementations/go
```

The module needs Go 1.22 or later. Import it as `al_imarat_raqm_al_huwiyah "github.com/publicprojects-io/al-imarat-raqm-al-huwiyah/implementations/go"`.

## Quick start

```go
// A well-formed value passes.
al_imarat_raqm_al_huwiyah.Validate("784-1980-1234567-8") // nil
al_imarat_raqm_al_huwiyah.IsValid("784-1980-1234567-8") // true

// A malformed value fails with the rule it broke.
errors.Is(al_imarat_raqm_al_huwiyah.Validate("§84-1980-1234567-8"), al_imarat_raqm_al_huwiyah.Characters) // true
```

## Tutorial

### 1. Validate what the user typed

```go
package main

import (
	"fmt"

	al_imarat_raqm_al_huwiyah "github.com/publicprojects-io/al-imarat-raqm-al-huwiyah/implementations/go"
)

func main() {
	typed := "784-1980-1234567-8"
	if err := al_imarat_raqm_al_huwiyah.Validate(typed); err == nil {
		// Accept the value.
		fmt.Println("accepted")
	}
	// Output:
	// accepted
}
```

### 2. Tell the user what is wrong

```go
package main

import (
	"errors"
	"fmt"

	al_imarat_raqm_al_huwiyah "github.com/publicprojects-io/al-imarat-raqm-al-huwiyah/implementations/go"
)

func main() {
	message := func(err error) string {
		switch {
		case errors.Is(err, al_imarat_raqm_al_huwiyah.Characters):
			return "This number contains characters that are not allowed."
		case errors.Is(err, al_imarat_raqm_al_huwiyah.Length):
			return "This number has the wrong number of characters."
		case errors.Is(err, al_imarat_raqm_al_huwiyah.Checksum):
			return "This number looks mistyped: its check digit does not match."
		case errors.Is(err, al_imarat_raqm_al_huwiyah.Date):
			return "The date of birth in this number is not a real date."
		case errors.Is(err, al_imarat_raqm_al_huwiyah.Structure):
			return "This number does not follow the issuing rules."
		}
		return "This number is not valid."
	}

	fmt.Println(message(al_imarat_raqm_al_huwiyah.Validate("§84-1980-1234567-8")))
	// Output:
	// This number contains characters that are not allowed.
}
```

### 3. Keep the validated value

```go
package main

import (
	"fmt"

	al_imarat_raqm_al_huwiyah "github.com/publicprojects-io/al-imarat-raqm-al-huwiyah/implementations/go"
)

func main() {
	id, err := al_imarat_raqm_al_huwiyah.Parse("784-1980-1234567-8")
	if err != nil {
		panic(err)
	}
	fmt.Println(id)
	fmt.Printf("stored %d characters\n", len(id.String()))
	// Output:
	// 784198012345678
	// stored 15 characters
}
```

### 4. Normalize before storing

```go
package main

import (
	"fmt"

	al_imarat_raqm_al_huwiyah "github.com/publicprojects-io/al-imarat-raqm-al-huwiyah/implementations/go"
)

func main() {
	fmt.Println(al_imarat_raqm_al_huwiyah.Compact("784-1980-1234567-8"))
	// Output:
	// 784198012345678
}
```

### 5. Check many values at once

```go
package main

import (
	"fmt"

	al_imarat_raqm_al_huwiyah "github.com/publicprojects-io/al-imarat-raqm-al-huwiyah/implementations/go"
)

func main() {
	inputs := []string{"784-1980-1234567-8", "§84-1980-1234567-8", ""}
	var accepted []string
	problems := 0
	for _, value := range inputs {
		if al_imarat_raqm_al_huwiyah.IsValid(value) {
			accepted = append(accepted, value)
		} else {
			problems++
		}
	}
	fmt.Println(len(accepted), problems)
	// Output:
	// 1 2
}
```

### 6. Catch an invalid value

```go
package main

import (
	"errors"
	"fmt"

	al_imarat_raqm_al_huwiyah "github.com/publicprojects-io/al-imarat-raqm-al-huwiyah/implementations/go"
)

func main() {
	_, err := al_imarat_raqm_al_huwiyah.Parse("§84-1980-1234567-8")
	var kind al_imarat_raqm_al_huwiyah.ErrorKind
	fmt.Println(errors.As(err, &kind), kind == al_imarat_raqm_al_huwiyah.Characters)
	fmt.Println(err)
	// Output:
	// true true
	// characters that cannot appear in this identifier
}
```

## Examples

Every row below is a test in this package.

| Input | Result |
|---|---|
| `784-1980-1234567-8` | `nil` |
| `78419851234567` | `al_imarat_raqm_al_huwiyah.Length` |
| `78419851234567x` | `al_imarat_raqm_al_huwiyah.Characters` |
| `084198012345678` | `al_imarat_raqm_al_huwiyah.Structure` |
| `784098012345678` | `al_imarat_raqm_al_huwiyah.Checksum` |
| `§84-1980-1234567-8` | `al_imarat_raqm_al_huwiyah.Characters` |

## Format

Fifteen digits, written 784-YYYY-NNNNNNN-C: 784 (the country's ISO numeric code), four digits that are usually but not always the year of birth, a seven-digit serial and a check digit. Vendors document a Luhn check over the fifteen digits; the issuer does not publish it, so treat a failure as a warning.

## Validation rules

Fifteen digits beginning 784 (the country code) and a Luhn check. The issuer does not publish the check; vendors document it, so a checksum failure deserves a second look.

The rules run in order, and the first one broken is reported:

| Kind | Meaning for this identifier | Example input |
|---|---|---|
| `Characters` | a character outside the identifier's alphabet, such as a letter where only digits belong, a lower-case letter, or a symbol | `78419851234567x` |
| `Length` | too few or too many characters once separators are removed | `78419851234567` |
| `Structure` | a rule of the scheme is broken, such as an unassigned prefix, a reserved block, a region code that does not exist, or a serial that is never issued | `084198012345678` |
| `Checksum` | the check digit or check letter does not match the rest of the number, which usually means a typing mistake | `784098012345678` |

Nothing is repaired: a value is never trimmed, padded, re-cased or guessed. A value that breaks a
rule is reported, so the person who typed it can correct it.

## API

| Item | Purpose |
|---|---|
| `Validate(value string) error` | Check a value; on failure, return the `ErrorKind` of the rule it broke. |
| `IsValid(value string) bool` | Check a value when only yes or no matters. |
| `Compact(value string) string` | The normalized form that is validated and stored. |
| `AlImaratRaqmAlHuwiyah` | A validated value: `Parse` (returns an error), `String`, `MarshalText`, `UnmarshalText`; comparable with `==`. |
| `ErrorKind` | `Characters`, `Length`, `Checksum`, `Date`, `Structure`; implements `error`, so `errors.Is` and `errors.As` work. |

Every exported function is total over strings: none panics. Full documentation is in the Go doc comments (`go doc`).

## Design

- **Specification first.** [spec/index.md](spec/index.md) is the contract. A change to a rule
  changes the spec, the code, the Go doc comments and the tests together.
- **Report, never repair.** Invalid input is reported, not corrected.
- **Total.** Validation returns for every string, including empty strings and any Unicode. A
  test feeds it multi-byte characters at every position.
- **Standalone.** No runtime dependencies, and no code shared with the other identifier
  packages in its family: it carries its own copy of every helper it uses.
- **Strict.** `go vet` clean; byte-level ASCII tests, as the Rust crate's.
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
go test ./...   # unit tests, worked examples and the README examples
go vet ./...
```

## References

- [Emirates ID](https://en.wikipedia.org/wiki/Emirates_ID)
- [Specification](spec/index.md)
- Lily Design System `al-imarat-raqm-al-huwiyah-input` and `al-imarat-raqm-al-huwiyah-view` components, whose documented format
  and validator this package follows.

## License

MIT, Apache-2.0, BSD-3-Clause, GPL-2.0-only, GPL-3.0-only, OGL-UK-3.0, CC-BY-SA-4.0; see [LICENSE.md](LICENSE.md).
