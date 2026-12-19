package com.foodwaste.util;

import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;

public final class CsvExporter {
    private CsvExporter() { }

    public static void write(File file, String[] headers, List<Object[]> rows) throws IOException {
        try (BufferedWriter w = Files.newBufferedWriter(file.toPath(), StandardCharsets.UTF_8)) {
            w.write(String.join(",", headers));
            w.newLine();
            for (Object[] r : rows) {
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < r.length; i++) {
                    if (i > 0) sb.append(',');
                    sb.append(escape(String.valueOf(r[i])));
                }
                w.write(sb.toString());
                w.newLine();
            }
        }
    }

    private static String escape(String s) {
        return (s.contains(",") || s.contains("\"") || s.contains("\n"))
                ? "\"" + s.replace("\"", "\"\"") + "\"" : s;
    }
}
