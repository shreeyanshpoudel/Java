package com.hallsymphony.util;
import java.util.List;

public class IdGenerator {
    public static String generateHallId(String f)        { return generateId("H",  f); }
    public static String generateMaintenanceId(String f) { return generateId("MT", f); }
    public static String generateUserId(String f)        { return generateId("U",  f); }
    public static String generateBookingId(String f)     { return generateId("B",  f); }
    public static String generatePaymentId(String f)     { return generateId("P",  f); }
    public static String generateIssueId(String f)       { return generateId("IS", f); }

    public static String generateId(String prefix, String filePath) {
        List<String> lines = FileHandler.readFromFile(filePath);
        int max = 0;
        for (String line : lines) {
            try {
                String id = line.split("\\|")[0];
                if (id.startsWith(prefix)) {
                    int num = Integer.parseInt(id.substring(prefix.length()));
                    if (num > max) max = num;
                }
            } catch (Exception ignored) {}
        }
        return String.format("%s%03d", prefix, max + 1);
    }
}
