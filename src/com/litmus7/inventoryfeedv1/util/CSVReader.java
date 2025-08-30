package com.litmus7.inventoryfeedv1.util;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class CSVReader {
    public static List<String[]> readCSV(File csvFile) throws IOException {
        List<String[]> data = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(csvFile.toPath())) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) continue;
                String[] row = line.split(",");
                for (int i = 0; i < row.length; i++) {
                    row[i] = row[i].trim();
                }
                data.add(row);
            }
        }
        return data;
    }
}
