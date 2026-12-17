// ==== al-imarat-raqm-al-huwiyah
function validateCompact(s: string): ErrorKind | null {
    // An Emirates ID number is fifteen digits: 784, a four-digit year, seven digits and a check.
    const e = checkDigits(s, [15]);
    if (e) return e;
    // 784 is the ISO 3166-1 numeric code of the United Arab Emirates; every number starts with
    // it, so any other prefix is Structure.
    if (!s.startsWith("784")) return "Structure";
    // The fifteenth digit is a Luhn check over the whole number; failure is Checksum.
    return luhnValid(s) ? null : "Checksum";
}
// TESTS
test("covers worked cases", () => {
    expect(validate("084198012345678")).toEqual({ valid: false, error: "Structure" });
    expect(validate("784098012345678")).toEqual({ valid: false, error: "Checksum" });
});
