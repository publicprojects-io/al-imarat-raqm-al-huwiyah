# ==== al-imarat-raqm-al-huwiyah
def _validate_compact(s: str) -> ErrorKind | None:
    # An Emirates ID number is fifteen digits: 784, a four-digit year, seven digits and a check.
    shape = _check_digits(s, 15)
    if shape is not None:
        return shape
    # 784 is the ISO 3166-1 numeric code of the United Arab Emirates; every number starts with
    # it, so any other prefix is Structure.
    if not s.startswith("784"):
        return ErrorKind.STRUCTURE
    # The fifteenth digit is a Luhn check over the whole number; failure is Checksum.
    return None if _luhn_valid(s) else ErrorKind.CHECKSUM
# TESTS
def test_covers_worked_cases() -> None:
    expect("084198012345678", ErrorKind.STRUCTURE)
    expect("784098012345678", ErrorKind.CHECKSUM)
