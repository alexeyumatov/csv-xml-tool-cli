package address.statistics;

import address.reader.AddressReader;
import address.reader.AddressReaders;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;

public class AddressAnalyzer {

    private final AddressReaders readers;

    public AddressAnalyzer(AddressReaders readers) {
        this.readers = readers;
    }

    public Report analyze(Path file) throws IOException {
        if (!Files.isRegularFile(file)) {
            throw new IllegalArgumentException("Файл не найден: " + file);
        }
        AddressReader reader = readers.forFile(file);
        long start = System.nanoTime();
        StatisticsCollector collector = new StatisticsCollector();
        reader.read(file, collector);
        Report report = collector.toReport();
        return report.withProcessingTime(Duration.ofNanos(System.nanoTime() - start));
    }
}
