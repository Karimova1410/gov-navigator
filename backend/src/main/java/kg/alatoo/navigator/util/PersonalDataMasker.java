package kg.alatoo.navigator.util;

import java.util.regex.Pattern;

/** Masks personal data (phone numbers, PIN, e-mails) before a request is logged (NFR3). */
public final class PersonalDataMasker {

    private static final Pattern EMAIL = Pattern.compile("[\\w.+-]+@[\\w-]+\\.[\\w.]+");
    // 4 or more digits, possibly separated by spaces, dashes or brackets: phones, PIN (14 digits), passport numbers.
    private static final Pattern LONG_NUMBER = Pattern.compile("\\+?\\d[\\d\\s()-]{2,}\\d");
    // Passport / ID series like AN1234567 or ID1234567.
    private static final Pattern DOCUMENT_ID = Pattern.compile("\\b[A-Za-zА-Яа-я]{2}\\s?\\d{6,7}\\b", Pattern.UNICODE_CHARACTER_CLASS);

    private PersonalDataMasker() {
    }

    public static String mask(String text) {
        if (text == null) {
            return null;
        }
        String result = EMAIL.matcher(text).replaceAll("[EMAIL]");
        result = DOCUMENT_ID.matcher(result).replaceAll("[DOC]");
        result = LONG_NUMBER.matcher(result).replaceAll(m -> {
            long digits = m.group().chars().filter(Character::isDigit).count();
            return digits >= 4 ? "[NUM]" : m.group();
        });
        return result;
    }
}
