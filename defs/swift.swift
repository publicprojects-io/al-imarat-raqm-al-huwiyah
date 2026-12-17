// ==== al-imarat-raqm-al-huwiyah
private func validateCompact(_ s: [UInt8]) -> ErrorKind? {
    // An Emirates ID number is fifteen digits: 784, a four-digit year, seven digits and a check.
    if let e = checkDigits(s, 15) {
        return e
    }
    // 784 is the ISO 3166-1 numeric code of the United Arab Emirates; every number starts with
    // it, so any other prefix is Structure.
    if !s[0..<3].elementsEqual("784".utf8) {
        return .structure
    }
    // The fifteenth digit is a Luhn check over the whole number; failure is Checksum.
    return luhnValid(s) ? nil : .checksum
}
// TESTS
func testCoversWorkedCases() {
    expect("084198012345678", .structure)
    expect("784098012345678", .checksum)
}
