// The README's code examples, run as tests so that the README cannot drift from the code.
// Generated from the same snippets as the README.
package io.publicprojects.al_imarat_raqm_al_huwiyah

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ReadmeTest {
    /** README: 1. Validate what the user typed */
    @Test
    fun tutorial1() {
        val typed = "784-1980-1234567-8"
        if (AlImaratRaqmAlHuwiyah.validate(typed) == null) {
            // Accept the value.
        }
        assertTrue(AlImaratRaqmAlHuwiyah.isValid(typed))
    }

    /** README: 2. Tell the user what is wrong */
    @Test
    fun tutorial2() {
        fun message(error: ErrorKind): String = when (error) {
            ErrorKind.CHARACTERS -> "This number contains characters that are not allowed."
            ErrorKind.LENGTH -> "This number has the wrong number of characters."
            ErrorKind.CHECKSUM -> "This number looks mistyped: its check digit does not match."
            ErrorKind.DATE -> "The date of birth in this number is not a real date."
            ErrorKind.STRUCTURE -> "This number does not follow the issuing rules."
        }

        val error = AlImaratRaqmAlHuwiyah.validate("\u00a784-1980-1234567-8")
        assertEquals("This number contains characters that are not allowed.", error?.let { message(it) })
    }

    /** README: 3. Keep the validated value */
    @Test
    fun tutorial3() {
        val id = AlImaratRaqmAlHuwiyah.parse("784-1980-1234567-8")
        assertEquals("784198012345678", id.value)
        assertEquals("stored 15 characters", "stored ${id.value.length} characters")
    }

    /** README: 4. Normalize before storing */
    @Test
    fun tutorial4() {
        assertEquals("784198012345678", AlImaratRaqmAlHuwiyah.compact("784-1980-1234567-8"))
    }

    /** README: 5. Check many values at once */
    @Test
    fun tutorial5() {
        val inputs = listOf("784-1980-1234567-8", "\u00a784-1980-1234567-8", "")
        val accepted = inputs.filter { AlImaratRaqmAlHuwiyah.isValid(it) }
        assertEquals(listOf("784-1980-1234567-8"), accepted)

        val problems = inputs.mapNotNull { AlImaratRaqmAlHuwiyah.validate(it) }
        assertEquals(2, problems.size)
    }

    /** README: 6. Catch an invalid value */
    @Test
    fun tutorial6() {
        val thrown = assertFailsWith<IdentifierException> { AlImaratRaqmAlHuwiyah.parse("\u00a784-1980-1234567-8") }
        assertEquals(ErrorKind.CHARACTERS, thrown.kind)
        assertNull(AlImaratRaqmAlHuwiyah.parseOrNull("\u00a784-1980-1234567-8"))
    }
}
