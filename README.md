# Emirates ID Number (United Arab Emirates)

Validate the **Emirates ID Number** of **United Arab Emirates** — رقم الهوية (Raqm Al-Huwiyah) (الإمارات العربية المتحدة (Al-Imārāt Al-ʿArabiyya Al-Muttaḥida)) across
15 programming languages, backed by a single language-neutral specification.

## At a glance

| | |
|---|---|
| Country | United Arab Emirates (الإمارات العربية المتحدة (Al-Imārāt Al-ʿArabiyya Al-Muttaḥida)), ISO 3166 code `AE` |
| Identifier | Emirates ID Number |
| Native name | رقم الهوية (Raqm Al-Huwiyah) |
| Example | `784-1980-1234567-8` (compact form `784198012345678`) |
| Check digit | yes, verified by every package |
| Error kinds reported | `Characters`, `Length`, `Structure`, `Checksum` |

Fifteen digits, written 784-YYYY-NNNNNNN-C: 784 (the country's ISO numeric code), four digits that are usually but not always the year of birth, a seven-digit serial and a check digit. Vendors document a Luhn check over the fifteen digits; the issuer does not publish it, so treat a failure as a warning.

**Where to find it:** Printed on the Emirates ID card issued by the Federal Authority for Identity, Citizenship, Customs and Port Security (ICP), and used as the patient identifier in UAE health records.

## Format and validation rules

**Format:** Fifteen digits, written 784-YYYY-NNNNNNN-C: 784 (the country's ISO numeric code), four digits that are usually but not always the year of birth, a seven-digit serial and a check digit. Vendors document a Luhn check over the fifteen digits; the issuer does not publish it, so treat a failure as a warning.

**Rules:** Fifteen digits beginning 784 (the country code) and a Luhn check. The issuer does not publish the check; vendors document it, so a checksum failure deserves a second look.

Validation is not verification: a valid value is well formed, not proof that the identifier was
issued or belongs to a particular person.

## Specification

- [Language-neutral specification](../specifications/al-imarat-raqm-al-huwiyah-with-specifications/spec/index.md)
- [Algorithm (pseudocode)](../specifications/al-imarat-raqm-al-huwiyah-with-specifications/spec/algorithm.md)
- [Test vectors (JSON)](../specifications/al-imarat-raqm-al-huwiyah-with-specifications/test-vectors.json)
- [Emirates ID](https://en.wikipedia.org/wiki/Emirates_ID)

## Implementations

Every package is standalone, has zero runtime dependencies, and agrees with the Rust reference
crate on every input:

| Language | Package | Documentation | Package spec |
|---|---|---|---|
| C | [`al-imarat-raqm-al-huwiyah-c`](al-imarat-raqm-al-huwiyah-c/) | [README](al-imarat-raqm-al-huwiyah-c/README.md) | [spec](al-imarat-raqm-al-huwiyah-c/spec/index.md) |
| C++ | [`al-imarat-raqm-al-huwiyah-cpp`](al-imarat-raqm-al-huwiyah-cpp/) | [README](al-imarat-raqm-al-huwiyah-cpp/README.md) | [spec](al-imarat-raqm-al-huwiyah-cpp/spec/index.md) |
| C# | [`al-imarat-raqm-al-huwiyah-csharp`](al-imarat-raqm-al-huwiyah-csharp/) | [README](al-imarat-raqm-al-huwiyah-csharp/README.md) | [spec](al-imarat-raqm-al-huwiyah-csharp/spec/index.md) |
| Elixir | [`al-imarat-raqm-al-huwiyah-elixir`](al-imarat-raqm-al-huwiyah-elixir/) | [README](al-imarat-raqm-al-huwiyah-elixir/README.md) | [spec](al-imarat-raqm-al-huwiyah-elixir/spec/index.md) |
| Go | [`al-imarat-raqm-al-huwiyah-go`](al-imarat-raqm-al-huwiyah-go/) | [README](al-imarat-raqm-al-huwiyah-go/README.md) | [spec](al-imarat-raqm-al-huwiyah-go/spec/index.md) |
| Java | [`al-imarat-raqm-al-huwiyah-java`](al-imarat-raqm-al-huwiyah-java/) | [README](al-imarat-raqm-al-huwiyah-java/README.md) | [spec](al-imarat-raqm-al-huwiyah-java/spec/index.md) |
| JavaScript | [`al-imarat-raqm-al-huwiyah-javascript`](al-imarat-raqm-al-huwiyah-javascript/) | [README](al-imarat-raqm-al-huwiyah-javascript/README.md) | [spec](al-imarat-raqm-al-huwiyah-javascript/spec/index.md) |
| Kotlin | [`al-imarat-raqm-al-huwiyah-kotlin`](al-imarat-raqm-al-huwiyah-kotlin/) | [README](al-imarat-raqm-al-huwiyah-kotlin/README.md) | [spec](al-imarat-raqm-al-huwiyah-kotlin/spec/index.md) |
| PHP | [`al-imarat-raqm-al-huwiyah-php`](al-imarat-raqm-al-huwiyah-php/) | [README](al-imarat-raqm-al-huwiyah-php/README.md) | [spec](al-imarat-raqm-al-huwiyah-php/spec/index.md) |
| Python | [`al-imarat-raqm-al-huwiyah-python`](al-imarat-raqm-al-huwiyah-python/) | [README](al-imarat-raqm-al-huwiyah-python/README.md) | [spec](al-imarat-raqm-al-huwiyah-python/spec/index.md) |
| Ruby | [`al-imarat-raqm-al-huwiyah-ruby`](al-imarat-raqm-al-huwiyah-ruby/) | [README](al-imarat-raqm-al-huwiyah-ruby/README.md) | [spec](al-imarat-raqm-al-huwiyah-ruby/spec/index.md) |
| Rust | [`al-imarat-raqm-al-huwiyah-rust`](al-imarat-raqm-al-huwiyah-rust/) | [README](al-imarat-raqm-al-huwiyah-rust/README.md) | [spec](al-imarat-raqm-al-huwiyah-rust/spec/index.md) |
| Swift | [`al-imarat-raqm-al-huwiyah-swift`](al-imarat-raqm-al-huwiyah-swift/) | [README](al-imarat-raqm-al-huwiyah-swift/README.md) | [spec](al-imarat-raqm-al-huwiyah-swift/spec/index.md) |
| TypeScript | [`al-imarat-raqm-al-huwiyah-typescript`](al-imarat-raqm-al-huwiyah-typescript/) | [README](al-imarat-raqm-al-huwiyah-typescript/README.md) | [spec](al-imarat-raqm-al-huwiyah-typescript/spec/index.md) |
| Zig | [`al-imarat-raqm-al-huwiyah-zig`](al-imarat-raqm-al-huwiyah-zig/) | [README](al-imarat-raqm-al-huwiyah-zig/README.md) | [spec](al-imarat-raqm-al-huwiyah-zig/spec/index.md) |

## Privacy and security

A national identifier is personal data. Validate it at the point of entry, store it only where
needed, and keep it out of logs, URLs, analytics, and error messages. None of these packages log,
store, or transmit input, and their errors carry no part of the rejected value.

## License

MIT, Apache-2.0, BSD-3-Clause, GPL-2.0-only, GPL-3.0-only, OGL-UK-3.0, CC-BY-SA-4.0; see [LICENSE.md](../LICENSE.md).
