# ==== al-imarat-raqm-al-huwiyah
defp validate_compact(s) do
  # An Emirates ID number is fifteen digits: 784, a four-digit year, seven digits and a check.
  with :ok <- check_digits(s, [15]) do
    cond do
      # 784 is the ISO 3166-1 numeric code of the United Arab Emirates; every number starts with
      # it, so any other prefix is Structure.
      not String.starts_with?(s, "784") -> {:error, :structure}
      # The fifteenth digit is a Luhn check over the whole number; failure is Checksum.
      luhn_valid(s) -> :ok
      true -> {:error, :checksum}
    end
  end
end
# TESTS
test "covers worked cases" do
  expect("084198012345678", :structure)
  expect("784098012345678", :checksum)
end
