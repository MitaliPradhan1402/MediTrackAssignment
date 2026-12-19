package com.airtribe.meditrack.util;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * CSV and Java serialization helpers. All streams use try-with-resources.
 */
public final class CSVUtil {

    private CSVUtil() {
    }

    /** Writes a header plus rows. Each row is an array of column values. */
    public static void writeCsv(String path, String header, List<String[]> rows) throws IOException {
        ensureParent(path);
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(path))) {
            writer.write(header);
            writer.newLine();
            for (String[] row : rows) {
                writer.write(String.join(",", row));
                writer.newLine();
            }
        }
    }

    /** Reads a CSV file (skipping header) using String.split(","). */
    public static List<String[]> readCsv(String path) throws IOException {
        List<String[]> rows = new ArrayList<>();
        File file = new File(path);
        if (!file.exists()) {
            return rows;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line = reader.readLine(); // header
            while ((line = reader.readLine()) != null) {
                if (!line.isBlank()) {
                    rows.add(line.split(",", -1));
                }
            }
        }
        return rows;
    }

    /** Java serialization: write an object graph. */
    public static void serialize(String path, Serializable object) throws IOException {
        ensureParent(path);
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(path))) {
            out.writeObject(object);
        }
    }

    /** Java serialization: read an object graph. */
    @SuppressWarnings("unchecked")
    public static <T> T deserialize(String path) throws IOException, ClassNotFoundException {
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(path))) {
            return (T) in.readObject();
        }
    }

    /** Removes commas so values don't break the simple split-based format. */
    public static String clean(String value) {
        return value == null ? "" : value.replace(",", " ");
    }

    private static void ensureParent(String path) {
        File parent = new File(path).getAbsoluteFile().getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
    }
}
