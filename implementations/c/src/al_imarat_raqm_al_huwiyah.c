/*
 * al_imarat_raqm_al_huwiyah.c: the Emirates ID Number (United Arab Emirates) validator.
 *
 * The C twin of the Rust crate al-imarat-raqm-al-huwiyah; the public API is documented in
 * include/al_imarat_raqm_al_huwiyah.h and
 * the contract in spec/index.md. Every helper here is static: the only visible symbols are the
 * al_imarat_raqm_al_huwiyah_ functions declared in the header.
 */
#include "al_imarat_raqm_al_huwiyah.h"

#include <stdint.h>
#include <stdlib.h>
#include <string.h>

/* The size of the stack buffer validation compacts into. A longer compact form (far longer
 * than any identifier) is built on the heap, so that the answer is the Rust crate's for every
 * input, however long. */
#define COMPACT_STACK_BUFFER 256

/* ---------------------------------------------------------------------------------------------
 * Private helpers. Each identifier library carries its own copy of the helpers it uses, so the
 * libraries share no code and have no dependencies. */

/* Writes byte c at position at of a compact form being built in out (out_size bytes), when it
 * fits with room left for the terminating NUL; otherwise does nothing. Every compact function
 * writes through emit, so a short buffer is never overrun, and returns the full length. */
static void emit(char *out, size_t out_size, size_t at, char c) {
    if (out != NULL && at + 1 < out_size) {
        out[at] = c;
    }
}

/* The identifier (length bytes) with its separators (space, dot, dash, slash) removed; nothing
 * else is touched. Writes what fits into out (see emit) and returns the full length. */
static size_t strip_separators(const char *value, size_t length, char *out, size_t out_size) {
    size_t len = 0;
    for (size_t i = 0; i < length; i++) {
        char c = value[i];
        if (c != ' ' && c != '.' && c != '-' && c != '/') {
            emit(out, out_size, len++, c);
        }
    }
    return len;
}

/* True when byte c is an ASCII digit. */
static bool is_digit(char c) {
    return c >= '0' && c <= '9';
}

/* True when s (n bytes) is non-empty and every byte is an ASCII digit. */
static bool is_digits(const char *s, size_t n) {
    if (n == 0) {
        return false;
    }
    for (size_t i = 0; i < n; i++) {
        if (!is_digit(s[i])) {
            return false;
        }
    }
    return true;
}

/* True when s (n bytes) begins with the NUL-terminated prefix (Rust's s.starts_with(prefix)). */
static bool starts_with(const char *s, size_t n, const char *prefix) {
    size_t i = 0;
    for (; prefix[i] != '\0'; i++) {
        if (i >= n || s[i] != prefix[i]) {
            return false;
        }
    }
    return true;
}

/* Every byte a digit (else Characters), and the length one of the count allowed lengths (else
 * Length); AL_IMARAT_RAQM_AL_HUWIYAH_OK when both hold. */
static al_imarat_raqm_al_huwiyah_result check_digits(const char *s, size_t n, const size_t *lengths, size_t count) {
    if (!is_digits(s, n)) {
        return AL_IMARAT_RAQM_AL_HUWIYAH_CHARACTERS;
    }
    for (size_t i = 0; i < count; i++) {
        if (lengths[i] == n) {
            return AL_IMARAT_RAQM_AL_HUWIYAH_OK;
        }
    }
    return AL_IMARAT_RAQM_AL_HUWIYAH_LENGTH;
}

/* True when digits (n bytes, check digit last) passes the Luhn check (ISO/IEC 7812-1). */
static bool luhn_valid(const char *digits, size_t n) {
    if (!is_digits(digits, n)) {
        return false;
    }
    uint32_t sum = 0;
    for (size_t i = 0; i < n; i++) {
        uint32_t d = (uint32_t)(digits[n - 1 - i] - '0');
        if (i % 2 == 1) {
            d *= 2;
            if (d > 9) {
                d -= 9;
            }
        }
        sum += d;
    }
    return sum % 10 == 0;
}

/* ---------------------------------------------------------------------------------------------
 * The compact form, built into a caller's buffer. */

static size_t compact_unchecked(const char *value, size_t length, char *out, size_t out_size);

/* The compact form of value (length bytes) as a NUL-terminated string of *len bytes: in buf
 * (buf_size bytes) when it fits, otherwise in a new heap block that the caller frees. NULL only
 * when that heap allocation fails. */
static char *compact_view(const char *value, size_t length, char *buf, size_t buf_size, size_t *len) {
    size_t n = compact_unchecked(value, length, buf, buf_size);
    *len = n;
    if (n < buf_size) {
        buf[n] = '\0';
        return buf;
    }
    char *heap = malloc(n + 1);
    if (heap == NULL) {
        return NULL;
    }
    (void)compact_unchecked(value, length, heap, n + 1);
    heap[n] = '\0';
    return heap;
}

/* ---------------------------------------------------------------------------------------------
 * The validator. It receives the compact form (s, n bytes; s[n] is NUL) and applies the
 * scheme's rules in order, returning the first rule broken, or AL_IMARAT_RAQM_AL_HUWIYAH_OK when
 * every rule passes. It
 * returns exactly what the Rust crate's validator returns for the same input. */

static al_imarat_raqm_al_huwiyah_result validate_compact(const char *s, size_t n) {
    // An Emirates ID number is fifteen digits: 784, a four-digit year, seven digits and a check.
    al_imarat_raqm_al_huwiyah_result r = check_digits(s, n, (const size_t[]){15}, 1);
    if (r != AL_IMARAT_RAQM_AL_HUWIYAH_OK) {
        return r;
    }
    // 784 is the ISO 3166-1 numeric code of the United Arab Emirates; every number starts with
    // it, so any other prefix is Structure.
    if (!starts_with(s, n, "784")) {
        return AL_IMARAT_RAQM_AL_HUWIYAH_STRUCTURE;
    }
    // The fifteenth digit is a Luhn check over the whole number; failure is Checksum.
    return luhn_valid(s, n) ? AL_IMARAT_RAQM_AL_HUWIYAH_OK : AL_IMARAT_RAQM_AL_HUWIYAH_CHECKSUM;
}

/* Removes separators; see the public compact function. */
static size_t compact_unchecked(const char *value, size_t length, char *out, size_t out_size) {
    return strip_separators(value, length, out, out_size);
}

/* ---------------------------------------------------------------------------------------------
 * The public API. */

al_imarat_raqm_al_huwiyah_result al_imarat_raqm_al_huwiyah_validate(const char *value) {
    if (value == NULL) {
        return AL_IMARAT_RAQM_AL_HUWIYAH_CHARACTERS;
    }
    return al_imarat_raqm_al_huwiyah_validate_n(value, strlen(value));
}

al_imarat_raqm_al_huwiyah_result al_imarat_raqm_al_huwiyah_validate_n(const char *value, size_t length) {
    if (value == NULL) {
        return AL_IMARAT_RAQM_AL_HUWIYAH_CHARACTERS;
    }
    /* Separators are removed first, then the identifier's own rules run on what remains. */
    char buf[COMPACT_STACK_BUFFER];
    size_t n;
    char *s = compact_view(value, length, buf, sizeof buf, &n);
    if (s == NULL) {
        /* Only a compact form of COMPACT_STACK_BUFFER bytes or more reaches the heap, and no
         * identifier is that long. */
        return AL_IMARAT_RAQM_AL_HUWIYAH_LENGTH;
    }
    al_imarat_raqm_al_huwiyah_result result = validate_compact(s, n);
    if (s != buf) {
        free(s);
    }
    return result;
}

bool al_imarat_raqm_al_huwiyah_is_valid(const char *value) {
    return al_imarat_raqm_al_huwiyah_validate(value) == AL_IMARAT_RAQM_AL_HUWIYAH_OK;
}

bool al_imarat_raqm_al_huwiyah_is_valid_n(const char *value, size_t length) {
    return al_imarat_raqm_al_huwiyah_validate_n(value, length) == AL_IMARAT_RAQM_AL_HUWIYAH_OK;
}

size_t al_imarat_raqm_al_huwiyah_compact(const char *value, char *out, size_t out_size) {
    return al_imarat_raqm_al_huwiyah_compact_n(value, value == NULL ? 0 : strlen(value), out, out_size);
}

size_t al_imarat_raqm_al_huwiyah_compact_n(const char *value, size_t length, char *out, size_t out_size) {
    if (out == NULL) {
        out_size = 0;
    }
    size_t n = value == NULL ? 0 : compact_unchecked(value, length, out, out_size);
    if (out_size > 0) {
        out[n < out_size ? n : out_size - 1] = '\0';
    }
    return n;
}

al_imarat_raqm_al_huwiyah_result al_imarat_raqm_al_huwiyah_parse(const char *value, al_imarat_raqm_al_huwiyah_value *out) {
    if (out == NULL) {
        return AL_IMARAT_RAQM_AL_HUWIYAH_CHARACTERS;
    }
    out->compact[0] = '\0';
    al_imarat_raqm_al_huwiyah_result result = al_imarat_raqm_al_huwiyah_validate(value);
    if (result != AL_IMARAT_RAQM_AL_HUWIYAH_OK) {
        return result;
    }
    if (al_imarat_raqm_al_huwiyah_compact(value, out->compact, sizeof out->compact) >= sizeof out->compact) {
        /* Unreachable: no valid compact form is that long. */
        out->compact[0] = '\0';
        return AL_IMARAT_RAQM_AL_HUWIYAH_LENGTH;
    }
    return AL_IMARAT_RAQM_AL_HUWIYAH_OK;
}

const char *al_imarat_raqm_al_huwiyah_describe(al_imarat_raqm_al_huwiyah_result result) {
    switch (result) {
    case AL_IMARAT_RAQM_AL_HUWIYAH_OK:
        return "valid";
    case AL_IMARAT_RAQM_AL_HUWIYAH_CHARACTERS:
        return "characters that cannot appear in this identifier";
    case AL_IMARAT_RAQM_AL_HUWIYAH_LENGTH:
        return "the wrong number of characters";
    case AL_IMARAT_RAQM_AL_HUWIYAH_CHECKSUM:
        return "the check digit or check letter does not match";
    case AL_IMARAT_RAQM_AL_HUWIYAH_DATE:
        return "an embedded date that is not a real calendar date";
    case AL_IMARAT_RAQM_AL_HUWIYAH_STRUCTURE:
        return "a structural rule of the scheme is broken";
    }
    return "unknown result";
}
