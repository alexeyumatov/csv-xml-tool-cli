package address;

import address.console.AnalyzerMenu;
import address.console.ConsoleInput;
import address.console.ReportPrinter;
import address.reader.AddressReaders;
import address.reader.CsvAddressReader;
import address.reader.XmlAddressReader;
import address.statistics.AddressAnalyzer;

import java.util.Map;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        AddressReaders readers = new AddressReaders(Map.of(
                "csv", new CsvAddressReader(),
                "xml", new XmlAddressReader()
        ));
        AnalyzerMenu menu = new AnalyzerMenu(
                new ConsoleInput(new Scanner(System.in)),
                new ReportPrinter(),
                new AddressAnalyzer(readers)
        );
        menu.run();
    }
}
