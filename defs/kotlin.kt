// ==== al-imarat-raqm-al-huwiyah
private fun validateCompact(s: String): ErrorKind? {
    // An Emirates ID number is fifteen digits: 784, a four-digit year, seven digits and a check.
    checkDigits(s, 15)?.let { return it }
    // 784 is the ISO 3166-1 numeric code of the United Arab Emirates; every number starts with
    // it, so any other prefix is Structure.
    if (!s.startsWith("784")) {
        return ErrorKind.STRUCTURE
    }
    // The fifteenth digit is a Luhn check over the whole number; failure is Checksum.
    return if (luhnValid(s)) null else ErrorKind.CHECKSUM
}
// TESTS
@Test
fun coversWorkedCases() {
    expect("084198012345678", ErrorKind.STRUCTURE)
    expect("784098012345678", ErrorKind.CHECKSUM)
}
