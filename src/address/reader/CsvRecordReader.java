package address.reader;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CsvRecordReader {

    private static final char DELIMITER = ';';
    private static final char QUOTE = '"';
    private static final char LINE_BREAK = '\n';
    private static final String BOM = "﻿";

    private final BufferedReader reader;
    private String line = "";
    private int position;
    private int lineNumber;
    private int recordLineNumber;

    public CsvRecordReader(BufferedReader reader) {
        this.reader = reader;
    }

    public Optional<List<String>> readRecord() throws IOException {
        do {
            if (!nextLine()) {
                return Optional.empty();
            }
        } while (line.isBlank());
        recordLineNumber = lineNumber;

        List<String> fields = new ArrayList<>();
        fields.add(readField());
        while (position < line.length()) {
            position++;
            fields.add(readField());
        }
        return Optional.of(fields);
    }

    public int recordLineNumber() {
        return recordLineNumber;
    }

    private boolean nextLine() throws IOException {
        String next = reader.readLine();
        if (next == null) {
            return false;
        }
        lineNumber++;
        // Excel и некоторые редакторы сохраняют UTF-8 с BOM, иначе первая колонка не найдётся
        line = lineNumber == 1 && next.startsWith(BOM) ? next.substring(BOM.length()) : next;
        position = 0;
        return true;
    }

    private String readField() throws IOException {
        skipSpaces();
        if (isAt(QUOTE)) {
            position++;
            return readQuotedField();
        }
        int delimiter = line.indexOf(DELIMITER, position);
        int end = delimiter < 0 ? line.length() : delimiter;
        String value = line.substring(position, end).strip();
        position = end;
        return value;
    }

    private String readQuotedField() throws IOException {
        StringBuilder value = new StringBuilder();
        while (true) {
            int quote = line.indexOf(QUOTE, position);
            if (quote < 0) {
                value.append(line, position, line.length()).append(LINE_BREAK);
                if (!nextLine()) {
                    throw new AddressFormatException("Строка " + recordLineNumber
                            + ": не закрыта кавычка");
                }
                continue;
            }
            value.append(line, position, quote);
            position = quote + 1;
            if (!isAt(QUOTE)) {
                break;
            }
            value.append(QUOTE);
            position++;
        }
        checkFieldEnd();
        return value.toString();
    }

    private void checkFieldEnd() {
        skipSpaces();
        if (position < line.length() && !isAt(DELIMITER)) {
            throw new AddressFormatException("Строка " + lineNumber
                    + ": после закрывающей кавычки ожидается \"" + DELIMITER + "\"");
        }
    }

    private void skipSpaces() {
        while (position < line.length() && Character.isWhitespace(line.charAt(position))) {
            position++;
        }
    }

    private boolean isAt(char expected) {
        return position < line.length() && line.charAt(position) == expected;
    }
}
