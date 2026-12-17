// ==== al-imarat-raqm-al-huwiyah
static E validate_compact(const char *s, size_t n) {
    // An Emirates ID number is fifteen digits: 784, a four-digit year, seven digits and a check.
    E r = check_digits(s, n, (const size_t[]){15}, 1);
    if (r != E_OK) {
        return r;
    }
    // 784 is the ISO 3166-1 numeric code of the United Arab Emirates; every number starts with
    // it, so any other prefix is Structure.
    if (!starts_with(s, n, "784")) {
        return E_STRUCTURE;
    }
    // The fifteenth digit is a Luhn check over the whole number; failure is Checksum.
    return luhn_valid(s, n) ? E_OK : E_CHECKSUM;
}
// TESTS
static void test_covers_worked_cases(void) {
    expect("084198012345678", E_STRUCTURE);
    expect("784098012345678", E_CHECKSUM);
}
