package utils;

public final class StringUtils {

    private StringUtils() {
        throw new UnsupportedOperationException("Утилітний клас не призначений для створення екземплярів");
    }

    public static boolean isOnlyDigits(String value) {
        if (value == null || value.isEmpty()) {
            return false;
        }
        for (int i = 0; i < value.length(); i++) {
            if (!Character.isDigit(value.charAt(i))) {
                return false;
            }
        }
        return true;
    }
}
