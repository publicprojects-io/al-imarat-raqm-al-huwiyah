// ==== al-imarat-raqm-al-huwiyah
private static E? ValidateCompact(string s)
{
    // An Emirates ID number is fifteen digits: 784, a four-digit year, seven digits and a check.
    if (CheckDigits(s, 15) is { } shape)
    {
        return shape;
    }
    // 784 is the ISO 3166-1 numeric code of the United Arab Emirates; every number starts with
    // it, so any other prefix is Structure.
    if (!s.StartsWith("784", StringComparison.Ordinal))
    {
        return E.Structure;
    }
    // The fifteenth digit is a Luhn check over the whole number; failure is Checksum.
    return LuhnValid(s) ? null : E.Checksum;
}
// TESTS
/// <summary>Covers worked cases.</summary>
[Fact]
public void CoversWorkedCases()
{
    Assert.Equal(E.Structure, Id.Validate("084198012345678"));
    Assert.Equal(E.Checksum, Id.Validate("784098012345678"));
}
