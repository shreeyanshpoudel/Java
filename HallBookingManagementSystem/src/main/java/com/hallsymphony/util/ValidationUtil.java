package com.hallsymphony.util;

public class ValidationUtil {

    public static boolean validateEmail(String email) {
        return email != null && email.matches("^[\\w._%+\\-]+@[\\w.\\-]+\\.[a-zA-Z]{2,}$");
    }

    public static boolean validatePassword(String password) {
        return password != null && password.length() >= 6;
    }

    public static boolean validateDateRange(String start, String end) {
        if (!validateDateTime(start) || !validateDateTime(end)) return false;
        return start.compareTo(end) < 0;
    }

    public static boolean validateDateTime(String dt) {
        return dt != null && dt.matches("\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}");
    }

    public static boolean isNotEmpty(String value) {
        return value != null && !value.trim().isEmpty();
    }

    public static boolean isPositiveInt(String value) {
        try { return Integer.parseInt(value) > 0; }
        catch (NumberFormatException e) { return false; }
    }

    public static boolean isPositiveDouble(String value) {
        try { return Double.parseDouble(value) > 0; }
        catch (NumberFormatException e) { return false; }
    }
}
