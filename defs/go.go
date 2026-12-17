// ==== al-imarat-raqm-al-huwiyah
func validateCompact(s string) ErrorKind {
	// An Emirates ID number is fifteen digits: 784, a four-digit year, seven digits and a check.
	if e := checkDigits(s, 15); e != none {
		return e
	}
	// 784 is the ISO 3166-1 numeric code of the United Arab Emirates; every number starts with
	// it, so any other prefix is Structure.
	if s[:3] != "784" {
		return Structure
	}
	// The fifteenth digit is a Luhn check over the whole number; failure is Checksum.
	if luhnValid(s) {
		return none
	}
	return Checksum
}
// TESTS
func TestCoversWorkedCases(t *testing.T) {
	expect(t, "084198012345678", Structure)
	expect(t, "784098012345678", Checksum)
}
