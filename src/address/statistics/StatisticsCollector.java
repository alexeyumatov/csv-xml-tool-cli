package address.statistics;

import address.model.Address;

import java.time.Duration;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Consumer;

public class StatisticsCollector implements Consumer<Address> {

    private final Map<Address, Integer> counts = new HashMap<>();
    private int totalRecords;

    @Override
    public void accept(Address address) {
        counts.merge(address, 1, Integer::sum);
        totalRecords++;
    }

    public Report toReport(Duration processingTime) {
        return new Report(totalRecords, findDuplicates(), countFloorsByCity(), processingTime);
    }

    private Map<Address, Integer> findDuplicates() {
        Map<Address, Integer> duplicates = new LinkedHashMap<>();
        counts.entrySet().stream()
                .filter(entry -> entry.getValue() > 1)
                .sorted(Map.Entry.<Address, Integer>comparingByValue().reversed()
                        .thenComparing(entry -> entry.getKey().toString()))
                .forEach(entry -> duplicates.put(entry.getKey(), entry.getValue()));
        return Collections.unmodifiableMap(duplicates);
    }

    // дубликаты описывают одно и то же здание, поэтому каждое здание считаем один раз
    private Map<String, FloorCounts> countFloorsByCity() {
        Map<String, FloorCounts> floorsByCity = new TreeMap<>();
        for (Address address : counts.keySet()) {
            floorsByCity.computeIfAbsent(address.city(), city -> new FloorCounts()).add(address.floor());
        }
        return Collections.unmodifiableMap(floorsByCity);
    }
}
