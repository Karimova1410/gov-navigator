package kg.alatoo.navigator;

import kg.alatoo.navigator.util.PersonalDataMasker;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PersonalDataMaskerTest {

    @Test
    void masksPhoneNumber() {
        String masked = PersonalDataMasker.mask("Позвоните мне +996 555 12-34-56");
        assertFalse(masked.contains("555"));
        assertTrue(masked.contains("[NUM]"));
    }

    @Test
    void masksPinAndEmail() {
        String masked = PersonalDataMasker.mask("ПИН 21234199901234, почта roza@mail.kg");
        assertEquals("ПИН [NUM], почта [EMAIL]", masked);
    }

    @Test
    void keepsShortNumbers() {
        assertEquals("16 жашка толдум", PersonalDataMasker.mask("16 жашка толдум"));
    }
}
