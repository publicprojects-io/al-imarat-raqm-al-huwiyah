cmake_minimum_required(VERSION 3.16)

project(al_imarat_raqm_al_huwiyah
  VERSION 0.1.1
  DESCRIPTION "Validate the Emirates ID Number of United Arab Emirates"
  HOMEPAGE_URL "https://github.com/publicprojects-io/al-imarat-raqm-al-huwiyah/tree/main/implementations/cpp"
  LANGUAGES CXX)

include(GNUInstallDirs)

# The header-only library: link publicprojects::al_imarat_raqm_al_huwiyah to get the include path and C++17.
add_library(al_imarat_raqm_al_huwiyah INTERFACE)
add_library(publicprojects::al_imarat_raqm_al_huwiyah ALIAS al_imarat_raqm_al_huwiyah)
target_include_directories(al_imarat_raqm_al_huwiyah INTERFACE
  $<BUILD_INTERFACE:${CMAKE_CURRENT_SOURCE_DIR}/include>
  $<INSTALL_INTERFACE:${CMAKE_INSTALL_INCLUDEDIR}>)
target_compile_features(al_imarat_raqm_al_huwiyah INTERFACE cxx_std_17)

# cmake --install puts the header and a package configuration in place, so that
# find_package(al_imarat_raqm_al_huwiyah CONFIG REQUIRED) provides publicprojects::al_imarat_raqm_al_huwiyah.
install(TARGETS al_imarat_raqm_al_huwiyah EXPORT al_imarat_raqm_al_huwiyah-targets)
install(DIRECTORY include/ DESTINATION ${CMAKE_INSTALL_INCLUDEDIR})
install(EXPORT al_imarat_raqm_al_huwiyah-targets
  FILE al_imarat_raqm_al_huwiyahConfig.cmake
  NAMESPACE publicprojects::
  DESTINATION ${CMAKE_INSTALL_LIBDIR}/cmake/al_imarat_raqm_al_huwiyah)

# The tests build only when this is the top-level project, not when it is fetched by another.
if(CMAKE_SOURCE_DIR STREQUAL CMAKE_CURRENT_SOURCE_DIR)
  option(BUILD_TESTING "Build the tests" ON)
  if(BUILD_TESTING)
    enable_testing()
    add_executable(test_al_imarat_raqm_al_huwiyah tests/test_al_imarat_raqm_al_huwiyah.cpp tests/second_unit.cpp)
    target_link_libraries(test_al_imarat_raqm_al_huwiyah PRIVATE publicprojects::al_imarat_raqm_al_huwiyah)
    set_target_properties(test_al_imarat_raqm_al_huwiyah PROPERTIES CXX_EXTENSIONS OFF)
    if(MSVC)
      target_compile_options(test_al_imarat_raqm_al_huwiyah PRIVATE /W4 /WX /utf-8)
    else()
      target_compile_options(test_al_imarat_raqm_al_huwiyah PRIVATE -Wall -Wextra -Wpedantic -Werror -Wconversion -Wsign-conversion -Wshadow)
    endif()
    add_test(NAME test_al_imarat_raqm_al_huwiyah COMMAND test_al_imarat_raqm_al_huwiyah)
  endif()
endif()
