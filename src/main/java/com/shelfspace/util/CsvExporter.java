package com.shelfspace.util;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;

public final class CsvExporter {

    private CsvExporter() {}

    /**
     * Exports rows with headers to a CSV file in standard RFC-4180 format with UTF-8 BOM.
     */
    public static void exportToFile(File file, String[] headers, List<String[]> rows) throws IOException {
        try (FileOutputStream fos = new FileOutputStream(file);
             OutputStreamWriter osw = new OutputStreamWriter(fos, StandardCharsets.UTF_8);
             BufferedWriter writer = new BufferedWriter(osw)) {

            // Write UTF-8 Byte Order Mark (BOM) so Excel opens UTF-8 properly
            fos.write(0xEF);
            fos.write(0xBB);
            fos.write(0xBF);

            if (headers != null && headers.length > 0) {
                writeLine(writer, headers);
            }

            if (rows != null) {
                for (String[] row : rows) {
                    writeLine(writer, row);
                }
            }
        }
    }

    private static void writeLine(BufferedWriter writer, String[] values) throws IOException {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < values.length; i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append(escapeValue(values[i]));
        }
        sb.append("\r\n");
        writer.write(sb.toString());
    }

    public static String escapeValue(String value) {
        if (value == null) return "\"\"";
        boolean needsQuotes = value.contains(",") || value.contains("\"") || value.contains("\n") || value.contains("\r");
        String escaped = value.replace("\"", "\"\"");
        if (needsQuotes) {
            return "\"" + escaped + "\"";
        }
        return escaped;
    }
}
