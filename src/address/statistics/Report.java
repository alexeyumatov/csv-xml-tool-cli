package address.statistics;

import address.model.Address;

import java.time.Duration;
import java.util.Map;

public record Report(int totalRecords, Map<Address, Integer> duplicates,
                     Map<String, FloorCounts> floorsByCity, Duration processingTime) {

    public Report withProcessingTime(Duration newProcessingTime) {
        return new Report(totalRecords, duplicates, floorsByCity, newProcessingTime);
    }
}
