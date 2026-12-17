// ==== al-imarat-raqm-al-huwiyah
private static ErrorKind validateCompact(String s) {
    // An Emirates ID number is fifteen digits: 784, a four-digit year, seven digits and a check.
    ErrorKind shape = checkDigits(s, 15);
    if (shape != null) {
        return shape;
    }
    // 784 is the ISO 3166-1 numeric code of the United Arab Emirates; every number starts with
    // it, so any other prefix is Structure.
    if (!s.startsWith("784")) {
        return ErrorKind.STRUCTURE;
    }
    // The fifteenth digit is a Luhn check over the whole number; failure is Checksum.
    return luhnValid(s) ? null : ErrorKind.CHECKSUM;
}
// TESTS
@Test
void coversWorkedCases() {
    expect("084198012345678", ErrorKind.STRUCTURE);
    expect("784098012345678", ErrorKind.CHECKSUM);
}
