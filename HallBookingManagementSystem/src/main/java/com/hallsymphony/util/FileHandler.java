package com.hallsymphony.util;

import java.io.*;
import java.util.*;

public class FileHandler {

    public static List<String> readFromFile(String filePath) {
        List<String> lines = new ArrayList<>();
        File file = new File(filePath);
        if (!file.exists()) return lines;
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (!line.isEmpty()) lines.add(line);
            }
        } catch (IOException e) {
            System.err.println("[FileHandler] Error reading: " + filePath + " -> " + e.getMessage());
        }
        return lines;
    }

    public static void writeToFile(String filePath, List<String> lines) {
        ensureParentDirs(filePath);
        try (PrintWriter pw = new PrintWriter(new FileWriter(filePath))) {
            for (String line : lines) pw.println(line);
        } catch (IOException e) {
            System.err.println("[FileHandler] Error writing: " + filePath + " -> " + e.getMessage());
        }
    }

    public static void updateRecord(String filePath, String id, String newRecord) {
        List<String> lines = readFromFile(filePath);
        for (int i = 0; i < lines.size(); i++) {
            if (lines.get(i).startsWith(id + "|")) {
                lines.set(i, newRecord);
                break;
            }
        }
        writeToFile(filePath, lines);
    }

    public static void deleteRecord(String filePath, String id) {
        List<String> lines = readFromFile(filePath);
        lines.removeIf(line -> line.startsWith(id + "|"));
        writeToFile(filePath, lines);
    }

    public static void appendRecord(String filePath, String record) {
        ensureParentDirs(filePath);
        try (PrintWriter pw = new PrintWriter(new FileWriter(filePath, true))) {
            pw.println(record);
        } catch (IOException e) {
            System.err.println("[FileHandler] Error appending: " + filePath + " -> " + e.getMessage());
        }
    }

    private static void ensureParentDirs(String filePath) {
        File f = new File(filePath);
        if (f.getParentFile() != null) f.getParentFile().mkdirs();
    }
}
