package org.example;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class CSVDataLoader {
    private static final String CSV_DELIMITER = ",";
    private static final int EXPECTED_COLUMNS = 4;

    public List<ProjectRecord> loadFromFile(String filePath) throws IOException {
        List<ProjectRecord> records = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            int lineNumber = 0;

            while ((line = reader.readLine()) != null) {
                lineNumber++;

                if (shouldSkipLine(line, lineNumber)) {
                    continue;
                }

                try {
                    ProjectRecord record = parseLine(line);
                    if (record != null) {
                        records.add(record);
                    }
                } catch (Exception e) {
                    System.err.printf("Warning: Skipping invalid line %d: %s (Error: %s)%n",
                            lineNumber, line, e.getMessage());
                }
            }
        }

        System.out.printf("Successfully loaded %d records from %s%n", records.size(), filePath);
        return records;
    }

    private boolean shouldSkipLine(String line, int lineNumber) {
        if (line.trim().isEmpty()) {
            return true;
        }

        if (lineNumber == 1) {
            String lowerLine = line.toLowerCase();
            return lowerLine.contains("empid") || lowerLine.contains("employee") ||
                    lowerLine.contains("project") || lowerLine.contains("date");
        }

        return false;
    }

    private ProjectRecord parseLine(String line) {
        String[] columns = line.split(CSV_DELIMITER);

        if (columns.length < EXPECTED_COLUMNS) {
            throw new IllegalArgumentException("Expected " + EXPECTED_COLUMNS + " columns, found " + columns.length);
        }

        int employeeId = Integer.parseInt(columns[0].trim());
        int projectId = Integer.parseInt(columns[1].trim());
        LocalDate dateFrom = DateParser.parseDate(columns[2].trim());
        LocalDate dateTo = DateParser.parseDate(columns[3].trim());

        if (dateFrom == null) {
            throw new IllegalArgumentException("DateFrom cannot be null");
        }

        return new ProjectRecord(employeeId, projectId, dateFrom, dateTo);
    }
}