// A second translation unit that includes the header. The test program links it with
// test_al_imarat_raqm_al_huwiyah.cpp, which proves that every function in the header is inline: a function that
// is not would be defined twice and fail to link.

#include <publicprojects/al_imarat_raqm_al_huwiyah.hpp>

#include <string_view>

bool second_unit_is_valid(std::string_view value);

bool second_unit_is_valid(std::string_view value) {
    return publicprojects::al_imarat_raqm_al_huwiyah::is_valid(value);
}
