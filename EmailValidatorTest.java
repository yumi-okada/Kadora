import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

public class EmailValidatorTest {
    private final EmailValidator validator = new EmailValidator();

    @Test
    void testValidate_null入力_falseが返る() {
        assertFalse(validator.validate(null));
    }

    @Test
    void testValidate_空文字入力_falseが返る() {
        assertFalse(validator.validate(""));
    }

    @Test
    void testValidate_アットマークなし_falseが返る() {
        assertFalse(validator.validate("invalidemail.com"));
    }

    @Test
    void testValidate_正常メールアドレス_trueが返る() {
        assertTrue(validator.validate("test@example.com"));
    }
}

class EmailValidator {
    public boolean validate(String email) {
        if (email == null || email.isEmpty()) {
            return false;
        }
        return email.contains("@");
    }
}
