package todo.model;

/** Shared normalization rules; length is measured in Unicode code points. */
final class TextRules {
    private TextRules() { }

    static String normalized(String raw, int maximum, String message) {
        if (raw == null) {
            throw new AppException(message);
        }
        String value = raw.strip();
        if (value.isEmpty() || value.codePointCount(0, value.length()) > maximum) {
            throw new AppException(message);
        }
        return value;
    }
}
