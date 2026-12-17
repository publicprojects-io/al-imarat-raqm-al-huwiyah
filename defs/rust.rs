// ==== al-imarat-raqm-al-huwiyah
// EXAMPLE: "784-1980-1234567-8"
/// Fifteen digits beginning 784 (the country code) and a Luhn check. The issuer does not
/// publish the check; vendors document it, so a checksum failure deserves a second look.
fn validate_compact(s: &str) -> Result<(), E> {
    // An Emirates ID number is fifteen digits: 784, a four-digit year, seven digits and a check.
    check_digits(s, &[15])?;
    // 784 is the ISO 3166-1 numeric code of the United Arab Emirates; every number starts with
    // it, so any other prefix is Structure.
    if !s.starts_with("784") {
        return Err(E::Structure);
    }
    // The fifteenth digit is a Luhn check over the whole number; failure is Checksum.
    if luhn_valid(s) { Ok(()) } else { Err(E::Checksum) }
}
// TESTS
#[test]
fn covers_worked_cases() {
    assert_eq!(validate("084198012345678"), Err(E::Structure));
    assert_eq!(validate("784098012345678"), Err(E::Checksum));
}
