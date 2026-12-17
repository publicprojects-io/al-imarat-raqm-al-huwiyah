// ==== al-imarat-raqm-al-huwiyah
private static function validateCompact(string $s): ?ErrorKind
{
    // An Emirates ID number is fifteen digits: 784, a four-digit year, seven digits and a check.
    $e = self::checkDigits($s, [15]);
    if ($e !== null) {
        return $e;
    }
    // 784 is the ISO 3166-1 numeric code of the United Arab Emirates; every number starts with
    // it, so any other prefix is Structure.
    if (!str_starts_with($s, '784')) {
        return ErrorKind::Structure;
    }
    // The fifteenth digit is a Luhn check over the whole number; failure is Checksum.
    return self::luhnValid($s) ? null : ErrorKind::Checksum;
}
// TESTS
public function testCoversWorkedCases(): void
{
    $this->expect('084198012345678', ErrorKind::Structure);
    $this->expect('784098012345678', ErrorKind::Checksum);
}
