# al-imarat-raqm-al-huwiyah-with-ruby

Validate the **Emirates ID Number** of **United Arab Emirates** — رقم الهوية (Raqm Al-Huwiyah) (الإمارات العربية المتحدة (Al-Imārāt Al-ʿArabiyya Al-Muttaḥida)) — in Ruby.

- No runtime dependencies.
- One function to check a value, one type to carry a checked value.
- Every error names the rule that failed.
- Rules and worked examples are written down in a [specification](spec/index.md).
- The Ruby twin of the Rust crate [`al-imarat-raqm-al-huwiyah`](https://github.com/publicprojects-io/al-imarat-raqm-al-huwiyah/tree/main/implementations/rust): same rules, same results.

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
gem install publicprojects-al-imarat-raqm-al-huwiyah
```

Or in a Gemfile:

```ruby
gem "publicprojects-al-imarat-raqm-al-huwiyah"
```

The gem needs Ruby 3.0 or later and has no dependencies. Load it with `require "publicprojects/al_imarat_raqm_al_huwiyah"`; everything lives in the module `PublicProjects::AlImaratRaqmAlHuwiyah`, so gems of this family can be loaded together.

## Quick start

```ruby
require "publicprojects/al_imarat_raqm_al_huwiyah"

# A well-formed value passes.
PublicProjects::AlImaratRaqmAlHuwiyah.validate("784-1980-1234567-8") # => nil
PublicProjects::AlImaratRaqmAlHuwiyah.valid?("784-1980-1234567-8") # => true

# A malformed value fails with the rule it broke.
PublicProjects::AlImaratRaqmAlHuwiyah.validate("§84-1980-1234567-8") # => :characters
```

## Tutorial

### 1. Validate what the user typed

```ruby
require "publicprojects/al_imarat_raqm_al_huwiyah"

typed = "784-1980-1234567-8"
PublicProjects::AlImaratRaqmAlHuwiyah.validate(typed) # => nil
PublicProjects::AlImaratRaqmAlHuwiyah.valid?(typed) # => true
```

### 2. Tell the user what is wrong

```ruby
require "publicprojects/al_imarat_raqm_al_huwiyah"

messages = {
  characters: "This number contains characters that are not allowed.",
  length: "This number has the wrong number of characters.",
  checksum: "This number looks mistyped: its check digit does not match.",
  date: "The date of birth in this number is not a real date.",
  structure: "This number does not follow the issuing rules."
}

error = PublicProjects::AlImaratRaqmAlHuwiyah.validate("§84-1980-1234567-8")
error # => :characters
messages.fetch(error) # => "This number contains characters that are not allowed."
```

### 3. Keep the validated value

```ruby
require "publicprojects/al_imarat_raqm_al_huwiyah"

number = PublicProjects::AlImaratRaqmAlHuwiyah::Identifier.parse("784-1980-1234567-8")
number.value # => "784198012345678"
number.to_s # => "784198012345678"
"stored #{number.value.length} characters" # => "stored 15 characters"
```

### 4. Normalize before storing

```ruby
require "publicprojects/al_imarat_raqm_al_huwiyah"

PublicProjects::AlImaratRaqmAlHuwiyah.compact("784-1980-1234567-8") # => "784198012345678"
```

### 5. Check many values at once

```ruby
require "publicprojects/al_imarat_raqm_al_huwiyah"

inputs = ["784-1980-1234567-8", "§84-1980-1234567-8", ""]
inputs.select { |value| PublicProjects::AlImaratRaqmAlHuwiyah.valid?(value) } # => ["784-1980-1234567-8"]
inputs.count { |value| PublicProjects::AlImaratRaqmAlHuwiyah.validate(value) } # => 2
```

### 6. Catch an invalid value

```ruby
require "publicprojects/al_imarat_raqm_al_huwiyah"

error =
  begin
    PublicProjects::AlImaratRaqmAlHuwiyah::Identifier.parse("§84-1980-1234567-8")
  rescue PublicProjects::AlImaratRaqmAlHuwiyah::Error => e
    e
  end
error.kind # => :characters
error.message # => "characters that cannot appear in this identifier"
PublicProjects::AlImaratRaqmAlHuwiyah.describe(:characters) # => "characters that cannot appear in this identifier"

PublicProjects::AlImaratRaqmAlHuwiyah::Identifier.try_parse("§84-1980-1234567-8") # => nil
```

## Examples

Every row below is a test in this package.

| Input | Result |
|---|---|
| `784-1980-1234567-8` | `nil` |
| `78419851234567` | `:length` |
| `78419851234567x` | `:characters` |
| `084198012345678` | `:structure` |
| `784098012345678` | `:checksum` |
| `§84-1980-1234567-8` | `:characters` |

## Format

Fifteen digits, written 784-YYYY-NNNNNNN-C: 784 (the country's ISO numeric code), four digits that are usually but not always the year of birth, a seven-digit serial and a check digit. Vendors document a Luhn check over the fifteen digits; the issuer does not publish it, so treat a failure as a warning.

## Validation rules

Fifteen digits beginning 784 (the country code) and a Luhn check. The issuer does not publish the check; vendors document it, so a checksum failure deserves a second look.

The rules run in order, and the first one broken is reported:

| Kind | Meaning for this identifier | Example input |
|---|---|---|
| `:characters` | a character outside the identifier's alphabet, such as a letter where only digits belong, a lower-case letter, or a symbol | `78419851234567x` |
| `:length` | too few or too many characters once separators are removed | `78419851234567` |
| `:structure` | a rule of the scheme is broken, such as an unassigned prefix, a reserved block, a region code that does not exist, or a serial that is never issued | `084198012345678` |
| `:checksum` | the check digit or check letter does not match the rest of the number, which usually means a typing mistake | `784098012345678` |

Nothing is repaired: a value is never trimmed, padded, re-cased or guessed. A value that breaks a
rule is reported, so the person who typed it can correct it.

## API

| Item | Purpose |
|---|---|
| `PublicProjects::AlImaratRaqmAlHuwiyah.validate(value) -> Symbol or nil` | Check a value; on failure, name the rule it broke. |
| `PublicProjects::AlImaratRaqmAlHuwiyah.valid?(value) -> true or false` | Check a value when only yes or no matters. |
| `PublicProjects::AlImaratRaqmAlHuwiyah.compact(value) -> String` | The normalized form that is validated and stored. |
| `PublicProjects::AlImaratRaqmAlHuwiyah.describe(kind) -> String` | A fixed description of an error kind. |
| `PublicProjects::AlImaratRaqmAlHuwiyah::Identifier` | A validated, frozen value: `.parse(value)` or `.new(value)` (raise `Error`), `.try_parse(value)` (returns `nil`), `#value`, `#to_s`; `==`, `eql?`, `hash` and `<=>` use the compact form. |
| `PublicProjects::AlImaratRaqmAlHuwiyah::Error` | Raised by `parse`; `#kind` names the rule (`:characters`, `:length`, `:checksum`, `:date`, `:structure`). Subclass of `ArgumentError`. |
| `PublicProjects::AlImaratRaqmAlHuwiyah::KINDS` | The five error kinds, in order. |

A value that is not a `String` is a programming error, not invalid data: every function raises `TypeError` for it. Input is read as UTF-8: a string in another encoding is converted, and invalid bytes never raise (they are reported as `:characters` like any other character outside the scheme). Full documentation is in the YARD comments (`yard doc`).

## Design

- **Specification first.** [spec/index.md](spec/index.md) is the contract. A change to a rule
  changes the spec, the code, the YARD documentation comments and the tests together.
- **Report, never repair.** Invalid input is reported, not corrected.
- **Total.** Validation returns for every string, including empty strings and any Unicode. A
  test feeds it multi-byte characters at every position.
- **Standalone.** No runtime dependencies, and no code shared with the other identifier
  packages in its family: it carries its own copy of every helper it uses.
- **Strict.** Warning-free under `ruby -w`; frozen string literals; ASCII-only character tests (explicit ranges such as `[0-9]`, never `[[:digit:]]`, which accepts other scripts), as the Rust crate's byte tests.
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
rake test               # unit tests, worked examples and the README examples
ruby -wc lib/**/*.rb     # syntax and warnings
gem build *.gemspec
```

## References

- [Emirates ID](https://en.wikipedia.org/wiki/Emirates_ID)
- [Specification](spec/index.md)
- Lily Design System `al-imarat-raqm-al-huwiyah-input` and `al-imarat-raqm-al-huwiyah-view` components, whose documented format
  and validator this package follows.

## License

MIT, Apache-2.0, BSD-3-Clause, GPL-2.0-only, GPL-3.0-only, OGL-UK-3.0, CC-BY-SA-4.0; see [LICENSE.md](LICENSE.md).
