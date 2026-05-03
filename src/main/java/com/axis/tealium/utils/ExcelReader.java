package com.axis.tealium.utils;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.*;

// Reads test data from .xlsx files. First row is the header; subsequent rows are data.
// Keeping test data in Excel lets the QA team update scenarios without touching code.
public class ExcelReader {

    private static final Logger log = LoggerFactory.getLogger(ExcelReader.class);

    private ExcelReader() {}

    public static List<Map<String, String>> readSheet(String filePath, String sheetName) {
        List<Map<String, String>> data = new ArrayList<>();

        try (FileInputStream fis = new FileInputStream(filePath);
             Workbook workbook = new XSSFWorkbook(fis)) {

            Sheet sheet = workbook.getSheet(sheetName);
            if (sheet == null) throw new IllegalArgumentException("Sheet not found: " + sheetName);

            Row headerRow = sheet.getRow(0);
            int colCount = headerRow.getLastCellNum();

            List<String> headers = new ArrayList<>();
            for (int c = 0; c < colCount; c++) headers.add(getCellValue(headerRow.getCell(c)));

            for (int r = 1; r <= sheet.getLastRowNum(); r++) {
                Row row = sheet.getRow(r);
                if (row == null) continue;
                Map<String, String> rowData = new LinkedHashMap<>();
                for (int c = 0; c < colCount; c++) rowData.put(headers.get(c), getCellValue(row.getCell(c)));
                data.add(rowData);
            }

            log.info("Loaded {} rows from sheet '{}'", data.size(), sheetName);

        } catch (IOException e) {
            throw new RuntimeException("Failed to read: " + filePath, e);
        }

        return data;
    }

    public static Map<String, String> getRowByKey(String filePath, String sheetName,
                                                   String keyColumn, String keyValue) {
        return readSheet(filePath, sheetName).stream()
                .filter(row -> keyValue.equalsIgnoreCase(row.get(keyColumn)))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("No row where " + keyColumn + " = " + keyValue));
    }

    private static String getCellValue(Cell cell) {
        if (cell == null) return "";
        return switch (cell.getCellType()) {
            case STRING  -> cell.getStringCellValue().trim();
            case NUMERIC -> {
                double v = cell.getNumericCellValue();
                yield (v == Math.floor(v)) ? String.valueOf((long) v) : String.valueOf(v);
            }
            case BOOLEAN -> String.valueOf(cell.getBooleanCellValue());
            case FORMULA -> cell.getCellFormula();
            default      -> "";
        };
    }
}
