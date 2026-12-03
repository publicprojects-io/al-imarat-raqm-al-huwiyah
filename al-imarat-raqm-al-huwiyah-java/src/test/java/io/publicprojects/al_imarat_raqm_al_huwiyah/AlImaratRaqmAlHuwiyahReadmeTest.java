// The README's code examples, run as tests so that the README cannot drift from the code.
// Generated from the same snippets as the README.
package io.publicprojects.al_imarat_raqm_al_huwiyah;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class AlImaratRaqmAlHuwiyahReadmeTest {
    /** README: 1. Validate what the user typed */
    @Test
    void tutorial1() {
        String typed = "784-1980-1234567-8";
        if (AlImaratRaqmAlHuwiyah.validate(typed).isEmpty()) {
            // Accept the value.
        }
        assertTrue(AlImaratRaqmAlHuwiyah.isValid(typed));
    }

    /** README: 2. Tell the user what is wrong */
    @Test
    void tutorial2() {
        java.util.function.Function<ErrorKind, String> message = error -> switch (error) {
                case CHARACTERS -> "This number contains characters that are not allowed.";
                case LENGTH -> "This number has the wrong number of characters.";
                case CHECKSUM -> "This number looks mistyped: its check digit does not match.";
                case DATE -> "The date of birth in this number is not a real date.";
                case STRUCTURE -> "This number does not follow the issuing rules.";
        };

        Optional<ErrorKind> error = AlImaratRaqmAlHuwiyah.validate("\u00a784-1980-1234567-8");
        assertEquals("This number contains characters that are not allowed.", error.map(message).orElse(""));
    }

    /** README: 3. Keep the validated value */
    @Test
    void tutorial3() {
        AlImaratRaqmAlHuwiyah id = AlImaratRaqmAlHuwiyah.parse("784-1980-1234567-8");
        assertEquals("784198012345678", id.value());
        assertEquals("stored 15 characters", "stored " + id.value().length() + " characters");
    }

    /** README: 4. Normalize before storing */
    @Test
    void tutorial4() {
        assertEquals("784198012345678", AlImaratRaqmAlHuwiyah.compact("784-1980-1234567-8"));
    }

    /** README: 5. Check many values at once */
    @Test
    void tutorial5() {
        List<String> inputs = List.of("784-1980-1234567-8", "\u00a784-1980-1234567-8", "");
        List<String> accepted = inputs.stream().filter(AlImaratRaqmAlHuwiyah::isValid).toList();
        assertEquals(List.of("784-1980-1234567-8"), accepted);

        long problems = inputs.stream().map(AlImaratRaqmAlHuwiyah::validate).filter(Optional::isPresent).count();
        assertEquals(2, problems);
    }

    /** README: 6. Catch an invalid value */
    @Test
    void tutorial6() {
        IdentifierException thrown = assertThrows(IdentifierException.class, () -> AlImaratRaqmAlHuwiyah.parse("\u00a784-1980-1234567-8"));
        assertEquals(ErrorKind.CHARACTERS, thrown.kind());
        assertTrue(AlImaratRaqmAlHuwiyah.tryParse("\u00a784-1980-1234567-8").isEmpty());
    }
}
