# ==== al-imarat-raqm-al-huwiyah
def validate_compact(s)
  # An Emirates ID number is fifteen digits: 784, a four-digit year, seven digits and a check.
  shape = check_digits(s, 15)
  return shape if shape
  # 784 is the ISO 3166-1 numeric code of the United Arab Emirates; every number starts with
  # it, so any other prefix is Structure.
  return :structure unless s.start_with?("784")

  # The fifteenth digit is a Luhn check over the whole number; failure is Checksum.
  luhn_valid(s) ? nil : :checksum
end
# TESTS
def test_covers_worked_cases
  assert_kind "084198012345678", :structure
  assert_kind "784098012345678", :checksum
end
