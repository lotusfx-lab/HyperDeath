package dev.hyperdeath.common.util;

/**
 * Small message helpers shared by all platforms.
 */
public final class MessageUtil {
    private MessageUtil() {}

    public static boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }

    /**
     * Translates legacy '&' color codes to section sign codes.
     * Useful for Bukkit platforms and as a fallback.
     */
    public static String colorizeLegacy(String input) {
        if (input == null) return "";
        char[] chars = input.toCharArray();
        for (int i = 0; i < chars.length - 1; i++) {
            if (chars[i] == '&' && isColorCode(chars[i + 1])) {
                chars[i] = '\u00A7';
            }
        }
        return new String(chars);
    }

    private static boolean isColorCode(char c) {
        return (c >= '0' && c <= '9')
                || (c >= 'a' && c <= 'f')
                || (c >= 'k' && c <= 'o')
                || (c >= 'A' && c <= 'F')
                || (c >= 'K' && c <= 'O')
                || c == 'r' || c == 'R'
                || c == 'x' || c == 'X';
    }

    public static String stripLegacy(String input) {
        if (input == null) return "";
        String colored = colorizeLegacy(input);
        StringBuilder sb = new StringBuilder(colored.length());
        for (int i = 0; i < colored.length(); i++) {
            char c = colored.charAt(i);
            if (c == '\u00A7' && i + 1 < colored.length()) {
                i++; // skip code
                continue;
            }
            sb.append(c);
        }
        return sb.toString();
    }
}
