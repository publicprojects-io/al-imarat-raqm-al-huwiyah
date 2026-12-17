// ==== al-imarat-raqm-al-huwiyah
/// The longest compact form a valid value can have.
const max_compact_length: usize = 15;

fn validateCompact(s: []const u8) ?ErrorKind {
    // An Emirates ID number is fifteen digits: 784, a four-digit year, seven digits and a check.
    if (checkDigits(s, &.{15})) |e| return e;
    // 784 is the ISO 3166-1 numeric code of the United Arab Emirates; every number starts with
    // it, so any other prefix is Structure.
    if (!startsWith(s, "784")) return .structure;
    // The fifteenth digit is a Luhn check over the whole number; failure is Checksum.
    if (luhnValid(s)) return null;
    return .checksum;
}
// TESTS
test "covers_worked_cases" {
    try expect("084198012345678", .structure);
    try expect("784098012345678", .checksum);
}
