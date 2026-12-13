package address.reader;

import address.model.Address;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

public class CsvAddressReader implements AddressReader {

    private static final List<String> COLUMNS = List.of("city", "street", "house", "floor");

    @Override
    public void read(Path file, Consumer<Address> consumer) throws IOException {
        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            CsvRecordReader records = new CsvRecordReader(reader);
            List<String> header = records.readRecord()
                    .orElseThrow(() -> new AddressFormatException("CSV-файл пустой"));
            int[] columnIndexes = findColumns(header);
            StringCache cache = new StringCache();
            Optional<List<String>> fields = records.readRecord();
            while (fields.isPresent()) {
                consumer.accept(toAddress(fields.get(), columnIndexes, cache,
                        records.recordLineNumber()));
                fields = records.readRecord();
            }
        }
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

    private Address toAddress(List<String> fields, int[] columnIndexes,
                              StringCache cache, int lineNumber) {
        try {
            return Address.parse(
                    cache.get(field(fields, columnIndexes[0])),
                    cache.get(field(fields, columnIndexes[1])),
                    cache.get(field(fields, columnIndexes[2])),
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
}
