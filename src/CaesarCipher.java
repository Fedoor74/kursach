public class CaesarCipher {

    private static final String LATIN = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final String CYRILLIC = "АБВГДЕЁЖЗИЙКЛМНОПРСТУФХЦЧШЩЪЫЬЭЮЯ";

    public static String encrypt(String text, int key, boolean isCyrillic) {
        if (text == null) return null;
        StringBuilder result = new StringBuilder();
        String alphabet = isCyrillic ? CYRILLIC : LATIN;
        int size = alphabet.length();

        for (char c : text.toCharArray()) {
            if (Character.isLetter(c)) { // Проверяем, является ли символ буквой
                boolean isLower = Character.isLowerCase(c);
                char upperC = Character.toUpperCase(c);

                int index = alphabet.indexOf(upperC);
                if (index != -1) { // Если символ найден в алфавите
                    int shiftedIndex = (index + key % size + size) % size;
                    char shiftedChar = alphabet.charAt(shiftedIndex);
                    result.append(isLower ? Character.toLowerCase(shiftedChar) : shiftedChar);
                } else {
                    // Символ не из алфавита — добавляем как есть
                    result.append(c);
                }
            } else {
                // Не буква — добавляем как есть
                result.append(c);
            }
        }
        return result.toString();
    }

    public static String decrypt(String text, int key, boolean isCyrillic) {
        return encrypt(text, -key, isCyrillic);
    }
    public static class EncryptionResult {
        public final String text;
        public final boolean wasModified;

        public EncryptionResult(String text, boolean wasModified) {
            this.text = text;
            this.wasModified = wasModified;
        }
    }

    public static EncryptionResult encryptWithInfo(String text, int key, boolean isCyrillic) {
        if (text == null) return new EncryptionResult(null, false);
        StringBuilder result = new StringBuilder();
        String alphabet = isCyrillic ? CYRILLIC : LATIN;
        int size = alphabet.length();
        boolean modified = false;

        for (char c : text.toCharArray()) {
            if (Character.isLetter(c)) {
                boolean isLower = Character.isLowerCase(c);
                char upperC = Character.toUpperCase(c);
                int index = alphabet.indexOf(upperC);
                if (index != -1) {
                    int shiftedIndex = (index + key % size + size) % size;
                    char shiftedChar = alphabet.charAt(shiftedIndex);
                    result.append(isLower ? Character.toLowerCase(shiftedChar) : shiftedChar);
                    modified = true; // Символ был изменён
                } else {
                    result.append(c);
                }
            } else {
                result.append(c);
            }
        }
        return new EncryptionResult(result.toString(), modified);
    }
}