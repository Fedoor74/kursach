import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import static org.junit.jupiter.api.Assertions.*;

class CaesarCipherTest {

    @Test
    @DisplayName("Шифрование английского текста с ключом 3")
    void encryptEnglish() {
        assertEquals("Khoor", CaesarCipher.encrypt("Hello", 3, false));
    }

    @Test
    @DisplayName("Дешифрование английского текста с ключом 3")
    void decryptEnglish() {
        assertEquals("Hello", CaesarCipher.decrypt("Khoor", 3, false));
    }

    @Test
    @DisplayName("Шифрование русского текста с ключом 3")
    void encryptRussian() {
        assertEquals("Гдг", CaesarCipher.encrypt("Аба", 3, true)); // А→Г, б→д, а→г
    }

    @Test
    @DisplayName("Дешифрование русского текста с ключом 3")
    void decryptRussian() {
        assertEquals("Аба", CaesarCipher.decrypt("Гдг", 3, true));
    }

    // ... остальные тесты ...

    @ParameterizedTest
    @CsvSource(value = {
            "ABC; 1; BCD",
            "xyz; 3; abc",
            "АБВ; 1; БВГ",
            "юяё; 2; абз",   // ← исправлено: было "абж"
            "Hello,World!; 13; Uryyb,Jbeyq!"
    }, delimiter = ';')
    void parameterizedTests(String input, int key, String expected) {
        boolean isCyrillic = input.chars().anyMatch(c ->
                (c >= 'А' && c <= 'я') || c == 'Ё' || c == 'ё'
        );
        String actual = CaesarCipher.encrypt(input, key, isCyrillic);
        assertEquals(expected, actual);
    }

    // ... остальные тесты без изменений ...
}