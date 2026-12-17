package io.publicprojects.al_imarat_raqm_al_huwiyah

import io.publicprojects.al_imarat_raqm_al_huwiyah.AlImaratRaqmAlHuwiyah.Companion.compact
import io.publicprojects.al_imarat_raqm_al_huwiyah.AlImaratRaqmAlHuwiyah.Companion.isValid
import io.publicprojects.al_imarat_raqm_al_huwiyah.AlImaratRaqmAlHuwiyah.Companion.parse
import io.publicprojects.al_imarat_raqm_al_huwiyah.AlImaratRaqmAlHuwiyah.Companion.parseOrNull
import io.publicprojects.al_imarat_raqm_al_huwiyah.AlImaratRaqmAlHuwiyah.Companion.validate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class AlImaratRaqmAlHuwiyahTest {
    /** Every worked example in spec/index.md, with its documented result (null when valid). */
    private val worked: List<Pair<String, ErrorKind?>> = listOf(
            "784-1980-1234567-8" to null,
            "78419851234567" to ErrorKind.LENGTH,
            "78419851234567x" to ErrorKind.CHARACTERS,
            "084198012345678" to ErrorKind.STRUCTURE,
            "784098012345678" to ErrorKind.CHECKSUM,
            "\u00a784-1980-1234567-8" to ErrorKind.CHARACTERS,
    )

    /** Asserts the result of validate for one value; a null expected kind means valid. */
    private fun expect(value: String, expected: ErrorKind?) {
        assertEquals(expected, validate(value), value)
    }

    @Test
    fun exampleIsValidAndEveryConstructorAgrees() {
        expect("784-1980-1234567-8", null)
        assertTrue(isValid("784-1980-1234567-8"))
        val id = parse("784-1980-1234567-8")
        assertEquals(compact("784-1980-1234567-8"), id.value)
        assertEquals("784198012345678", id.value)
        assertEquals(id.value, id.toString())
        assertEquals(id, parseOrNull("784-1980-1234567-8"))
        assertEquals(id.hashCode(), assertNotNull(parseOrNull("784-1980-1234567-8")).hashCode())
        assertEquals(0, id.compareTo(parse("784-1980-1234567-8")))
    }

    @Test
    fun workedExamples() {
        for ((value, expected) in worked) {
            expect(value, expected)
            assertEquals(expected == null, isValid(value), value)
            if (expected == null) {
                assertEquals(compact(value), parse(value).value, value)
            } else {
                val thrown = assertFailsWith<IdentifierException>(value) { parse(value) }
                assertEquals(expected, thrown.kind, value)
                assertNull(parseOrNull(value), value)
            }
        }
    }

    @Test
    fun compactIsIdempotent() {
        for ((value, expected) in worked) {
            val once = compact(value)
            assertEquals(once, compact(once), value)
            expect(once, expected)
        }
    }

    @Test
    fun validationIsTotal() {
        val chars = "784-1980-1234567-8".codePoints().toArray().map { String(Character.toChars(it)) }
        for (i in chars.indices) {
            for (replacement in listOf("\u00e9", "\u20ac", "\ud835\udfd8", "\u0000", "a", "Z", "-", " ")) {
                val value = chars.toMutableList().also { it[i] = replacement }.joinToString("")
                validate(value)
                compact(value)
            }
        }
        for (i in 0 until chars.size - 1) {
            for (replacement in listOf("\u00e9", "\u00df", "\u00d1", "\ud835\udfd8")) {
                val value = chars.subList(0, i).joinToString("") + replacement +
                    chars.subList(i + 2, chars.size).joinToString("")
                validate(value)
            }
        }
        for (n in 0 until 40) {
            for (c in listOf("0", "9", "A", "\u00e9", "\u20ac", "\u00a7")) {
                validate(c.repeat(n))
            }
        }
    }

    @Test
    fun errorsNameTheRuleAndNeverEchoTheInput() {
        expect("\u00a784-1980-1234567-8", ErrorKind.CHARACTERS)
        val thrown = assertFailsWith<IdentifierException> { parse("\u00a784-1980-1234567-8") }
        assertEquals(ErrorKind.CHARACTERS, thrown.kind)
        assertEquals(ErrorKind.CHARACTERS.description, thrown.message)
        assertFalse(assertNotNull(thrown.message).contains("\u00a7"))
        assertEquals("the check digit or check letter does not match", ErrorKind.CHECKSUM.description)
        assertEquals(
            listOf(ErrorKind.CHARACTERS, ErrorKind.LENGTH, ErrorKind.CHECKSUM, ErrorKind.DATE, ErrorKind.STRUCTURE),
            ErrorKind.entries.toList(),
        )
    }

    // Scheme-specific cases, ported from the Rust crate's tests.

    @Test
    fun coversWorkedCases() {
        expect("084198012345678", ErrorKind.STRUCTURE)
        expect("784098012345678", ErrorKind.CHECKSUM)
    }
}
