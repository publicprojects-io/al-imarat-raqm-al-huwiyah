# PublicProjects.AlImaratRaqmAlHuwiyah

Validate the **Emirates ID Number** of **United Arab Emirates** — رقم الهوية (Raqm Al-Huwiyah) (الإمارات العربية المتحدة (Al-Imārāt Al-ʿArabiyya Al-Muttaḥida)) — in C#.

- No runtime dependencies.
- One function to check a value, one type to carry a checked value.
- Every error names the rule that failed.
- Rules and worked examples are written down in a [specification](spec/index.md).
- The C# twin of the Rust crate [`al-imarat-raqm-al-huwiyah`](https://github.com/publicprojects-io/al-imarat-raqm-al-huwiyah/tree/main/implementations/rust): same rules, same results.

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
dotnet add package PublicProjects.AlImaratRaqmAlHuwiyah
```

The package targets .NET 8 or later. Everything is in the `PublicProjects` namespace, under names unique to this identifier, so it can be used alongside the other identifier packages of this family.

## Quick start

```csharp
using PublicProjects;

// A well-formed value passes.
AlImaratRaqmAlHuwiyah.Validate("784-1980-1234567-8"); // null
AlImaratRaqmAlHuwiyah.IsValid("784-1980-1234567-8"); // true

// A malformed value fails with the rule it broke.
AlImaratRaqmAlHuwiyah.Validate("\u00a784-1980-1234567-8"); // AlImaratRaqmAlHuwiyahError.Characters
```

## Tutorial

### 1. Validate what the user typed

```csharp
using PublicProjects;
using Xunit;

var typed = "784-1980-1234567-8";
if (AlImaratRaqmAlHuwiyah.Validate(typed) is null)
{
    // Accept the value.
}
Assert.True(AlImaratRaqmAlHuwiyah.IsValid(typed));
```

### 2. Tell the user what is wrong

```csharp
using PublicProjects;
using Xunit;

static string Message(AlImaratRaqmAlHuwiyahError error) => error switch
{
        AlImaratRaqmAlHuwiyahError.Characters => "This number contains characters that are not allowed.",
        AlImaratRaqmAlHuwiyahError.Length => "This number has the wrong number of characters.",
        AlImaratRaqmAlHuwiyahError.Checksum => "This number looks mistyped: its check digit does not match.",
        AlImaratRaqmAlHuwiyahError.Date => "The date of birth in this number is not a real date.",
        AlImaratRaqmAlHuwiyahError.Structure => "This number does not follow the issuing rules.",
    _ => "This number is not valid.",
};

var error = AlImaratRaqmAlHuwiyah.Validate("\u00a784-1980-1234567-8");
Assert.Equal("This number contains characters that are not allowed.", error is { } e ? Message(e) : "");
```

### 3. Keep the validated value

```csharp
using PublicProjects;
using Xunit;

static string Record(AlImaratRaqmAlHuwiyah id) => $"stored {id.Value.Length} characters";

var id = AlImaratRaqmAlHuwiyah.Parse("784-1980-1234567-8");
Assert.Equal("784198012345678", id.Value);
Assert.Equal("stored 15 characters", Record(id));
```

### 4. Normalize before storing

```csharp
using PublicProjects;
using Xunit;

Assert.Equal("784198012345678", AlImaratRaqmAlHuwiyah.Compact("784-1980-1234567-8"));
```

### 5. Check many values at once

```csharp
using PublicProjects;
using Xunit;

string[] inputs = ["784-1980-1234567-8", "\u00a784-1980-1234567-8", ""];
var accepted = inputs.Where(AlImaratRaqmAlHuwiyah.IsValid).ToArray();
Assert.Equal(new[] { "784-1980-1234567-8" }, accepted);

var problems = inputs.Select(AlImaratRaqmAlHuwiyah.Validate).Where(error => error is not null).ToArray();
Assert.Equal(2, problems.Length);
```

### 6. Catch an invalid value

```csharp
using PublicProjects;
using Xunit;

var thrown = Assert.Throws<AlImaratRaqmAlHuwiyahException>(() => AlImaratRaqmAlHuwiyah.Parse("\u00a784-1980-1234567-8"));
Assert.Equal(AlImaratRaqmAlHuwiyahError.Characters, thrown.Error);
Assert.False(AlImaratRaqmAlHuwiyah.TryParse("\u00a784-1980-1234567-8", out _));
```

## Examples

Every row below is a test in this package.

| Input | Result |
|---|---|
| `784-1980-1234567-8` | `null` |
| `78419851234567` | `AlImaratRaqmAlHuwiyahError.Length` |
| `78419851234567x` | `AlImaratRaqmAlHuwiyahError.Characters` |
| `084198012345678` | `AlImaratRaqmAlHuwiyahError.Structure` |
| `784098012345678` | `AlImaratRaqmAlHuwiyahError.Checksum` |
| `§84-1980-1234567-8` | `AlImaratRaqmAlHuwiyahError.Characters` |

## Format

Fifteen digits, written 784-YYYY-NNNNNNN-C: 784 (the country's ISO numeric code), four digits that are usually but not always the year of birth, a seven-digit serial and a check digit. Vendors document a Luhn check over the fifteen digits; the issuer does not publish it, so treat a failure as a warning.

## Validation rules

Fifteen digits beginning 784 (the country code) and a Luhn check. The issuer does not publish the check; vendors document it, so a checksum failure deserves a second look.

The rules run in order, and the first one broken is reported:

| Kind | Meaning for this identifier | Example input |
|---|---|---|
| `AlImaratRaqmAlHuwiyahError.Characters` | a character outside the identifier's alphabet, such as a letter where only digits belong, a lower-case letter, or a symbol | `78419851234567x` |
| `AlImaratRaqmAlHuwiyahError.Length` | too few or too many characters once separators are removed | `78419851234567` |
| `AlImaratRaqmAlHuwiyahError.Structure` | a rule of the scheme is broken, such as an unassigned prefix, a reserved block, a region code that does not exist, or a serial that is never issued | `084198012345678` |
| `AlImaratRaqmAlHuwiyahError.Checksum` | the check digit or check letter does not match the rest of the number, which usually means a typing mistake | `784098012345678` |

Nothing is repaired: a value is never trimmed, padded, re-cased or guessed. A value that breaks a
rule is reported, so the person who typed it can correct it.

## API

| Item | Purpose |
|---|---|
| `AlImaratRaqmAlHuwiyah.Validate(string) : AlImaratRaqmAlHuwiyahError?` | Check a value; on failure, name the rule it broke. |
| `AlImaratRaqmAlHuwiyah.IsValid(string?) : bool` | Check a value when only yes or no matters. |
| `AlImaratRaqmAlHuwiyah.Compact(string) : string` | The normalized form that is validated and stored. |
| `AlImaratRaqmAlHuwiyah` | A validated value: `Parse` (throws), `TryParse`, `Value`, `ToString`, equality; implements `IParsable`. |
| `AlImaratRaqmAlHuwiyahError` | `Characters`, `Length`, `Checksum`, `Date`, `Structure`. |
| `AlImaratRaqmAlHuwiyah.Describe(AlImaratRaqmAlHuwiyahError) : string` | A fixed description of each error kind. |
| `AlImaratRaqmAlHuwiyahException` | Thrown by `Parse`; `Error` names the rule. Extends `FormatException`. |

A null string is a programming error, not invalid data: `Validate`, `Compact` and `Parse` throw `ArgumentNullException`, while `IsValid` and `TryParse` return false. Full documentation is in the XML documentation comments.

## Design

- **Specification first.** [spec/index.md](spec/index.md) is the contract. A change to a rule
  changes the spec, the code, the XML documentation and the tests together.
- **Report, never repair.** Invalid input is reported, not corrected.
- **Total.** Validation returns for every string, including empty strings and any Unicode. A
  test feeds it multi-byte characters at every position.
- **Standalone.** No runtime dependencies, and no code shared with the other identifier
  packages in its family: it carries its own copy of every helper it uses.
- **Strict.** Nullable reference types, warnings as errors, and the recommended .NET analyzers; trimming- and AOT-compatible.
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
dotnet test     # unit tests, worked examples and the README examples
dotnet pack -c Release
```

## References

- [Emirates ID](https://en.wikipedia.org/wiki/Emirates_ID)
- [Specification](spec/index.md)
- Lily Design System `al-imarat-raqm-al-huwiyah-input` and `al-imarat-raqm-al-huwiyah-view` components, whose documented format
  and validator this package follows.

## License

MIT, Apache-2.0, BSD-3-Clause, GPL-2.0-only, GPL-3.0-only, OGL-UK-3.0, CC-BY-SA-4.0; see [LICENSE.md](LICENSE.md).
