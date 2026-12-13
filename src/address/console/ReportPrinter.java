package address.console;

import address.model.Address;
import address.statistics.FloorCounts;
import address.statistics.Report;

import java.util.Map;

public class ReportPrinter {

    private static final String CITY_HEADER = "Город";

    public void print(Report report) {
        System.out.println();
        System.out.println("Всего записей: " + report.totalRecords());
        printDuplicates(report.duplicates());
        printFloors(report.floorsByCity());
        System.out.printf("Время обработки файла: %d мс%n", report.processingTime().toMillis());
        System.out.println();
    }

    private void printDuplicates(Map<Address, Integer> duplicates) {
        System.out.println();
        if (duplicates.isEmpty()) {
            System.out.println("Дублирующихся записей нет");
            return;
        }
        System.out.println("Дублирующиеся записи (" + duplicates.size() + "):");
        duplicates.forEach((address, count) ->
                System.out.println("  " + address + " - " + count + " раз(а)"));
    }

    private void printFloors(Map<String, FloorCounts> floorsByCity) {
        System.out.println();
        System.out.println("Количество зданий по этажности:");
        int cityWidth = CITY_HEADER.length();
        for (String city : floorsByCity.keySet()) {
            cityWidth = Math.max(cityWidth, city.length());
        }
        String cityFormat = "  %-" + cityWidth + "s";
        StringBuilder header = new StringBuilder(String.format(cityFormat, CITY_HEADER));
        for (int floor = FloorCounts.MIN_FLOOR; floor <= FloorCounts.MAX_FLOOR; floor++) {
            header.append(String.format("%8s", floor + " эт."));
        }
        System.out.println(header);
        for (Map.Entry<String, FloorCounts> entry : floorsByCity.entrySet()) {
            StringBuilder row = new StringBuilder(String.format(cityFormat, entry.getKey()));
            for (int floor = FloorCounts.MIN_FLOOR; floor <= FloorCounts.MAX_FLOOR; floor++) {
                row.append(String.format("%8d", entry.getValue().count(floor)));
            }
            System.out.println(row);
        }
    }
}
