// ==== al-imarat-raqm-al-huwiyah
inline std::optional<error_kind> validate_compact(std::string_view s) {
    // An Emirates ID number is fifteen digits: 784, a four-digit year, seven digits and a check.
    if (auto e = check_digits(s, {15})) {
        return e;
    }
    // 784 is the ISO 3166-1 numeric code of the United Arab Emirates; every number starts with
    // it, so any other prefix is Structure.
    if (s.substr(0, 3) != "784") {
        return error_kind::structure;
    }
    // The fifteenth digit is a Luhn check over the whole number; failure is Checksum.
    if (luhn_valid(s)) {
        return std::nullopt;
    }
    return error_kind::checksum;
}
// TESTS
void test_covers_worked_cases() {
    expect("084198012345678", error_kind::structure);
    expect("784098012345678", error_kind::checksum);
}
