package address.reader;

import address.model.Address;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class CsvAddressReader implements AddressReader {

    private static final char DELIMITER = ';';
    private static final char QUOTE = '"';
    private static final char BOM = '﻿';
    private static final List<String> COLUMNS = List.of("city", "street", "house", "floor");

    @Override
    public void read(Path file, Consumer<Address> consumer) throws IOException {
        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String header = reader.readLine();
            if (header == null) {
                throw new AddressFormatException("CSV-файл пустой");
            }
            int[] columnIndexes = findColumns(parseLine(stripBom(header)));
            String line;
            int lineNumber = 1;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.isBlank()) {
                    continue;
                }
                consumer.accept(toAddress(parseLine(line), columnIndexes, lineNumber));
            }
        }
    }

    // Excel и некоторые редакторы сохраняют UTF-8 с BOM, иначе первая колонка не найдётся
    private String stripBom(String line) {
        return !line.isEmpty() && line.charAt(0) == BOM ? line.substring(1) : line;
    }

    private int[] findColumns(List<String> header) {
        int[] indexes = new int[COLUMNS.size()];
        for (int i = 0; i < COLUMNS.size(); i++) {
            String column = COLUMNS.get(i);
            indexes[i] = header.indexOf(column);
            if (indexes[i] < 0) {
                throw new AddressFormatException("В заголовке CSV нет колонки \"" + column + "\"");
            }
        }
        return indexes;
    }

    private Address toAddress(List<String> fields, int[] columnIndexes, int lineNumber) {
        try {
            return Address.parse(
                    field(fields, columnIndexes[0]),
                    field(fields, columnIndexes[1]),
                    field(fields, columnIndexes[2]),
                    field(fields, columnIndexes[3])
            );
        } catch (IllegalArgumentException e) {
            throw new AddressFormatException("Строка " + lineNumber + ": " + e.getMessage(), e);
        }
    }

    private String field(List<String> fields, int index) {
        if (index >= fields.size()) {
            throw new IllegalArgumentException("не хватает колонок");
        }
        return fields.get(index);
    }

    private List<String> parseLine(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (inQuotes) {
                if (c != QUOTE) {
                    current.append(c);
                } else if (i + 1 < line.length() && line.charAt(i + 1) == QUOTE) {
                    current.append(QUOTE);
                    i++;
                } else {
                    inQuotes = false;
                }
            } else if (c == QUOTE) {
                inQuotes = true;
            } else if (c == DELIMITER) {
                fields.add(current.toString().strip());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        fields.add(current.toString().strip());
        return fields;
    }
}
