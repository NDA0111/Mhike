package com.example.mhike.util;

public final class ValidationUtils {
    private ValidationUtils() {}

    public static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    public static Double parsePositiveDouble(String value) {
        try {
            double result = Double.parseDouble(value.trim());
            return Double.isFinite(result) && result > 0 ? result : null;
        } catch (NumberFormatException ignored) {
            return null;
        }
    }
}
