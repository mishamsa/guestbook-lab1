package ua.edu.sumdu.guestbook;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class CommentValidatorTest {

    @Test
    void acceptsValuesAtTheLimit() {
        assertNull(CommentValidator.validate("a".repeat(64), "t".repeat(1000)));
    }

    @Test
    void rejectsMissingValues() {
        assertNotNull(CommentValidator.validate(null, "text"));
        assertNotNull(CommentValidator.validate(" ", "text"));
        assertNotNull(CommentValidator.validate("author", null));
        assertNotNull(CommentValidator.validate("author", ""));
    }

    @Test
    void rejectsTooLongValues() {
        assertNotNull(CommentValidator.validate("a".repeat(65), "text"));
        assertNotNull(CommentValidator.validate("author", "t".repeat(1001)));
    }
}
