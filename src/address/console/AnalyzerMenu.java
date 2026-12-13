package address.console;

import address.reader.AddressFormatException;
import address.statistics.AddressAnalyzer;

import java.io.IOException;
import java.nio.file.Path;

public class AnalyzerMenu {

    private static final String EXIT_COMMAND = "выход";

    private final ConsoleInput input;
    private final ReportPrinter printer;
    private final AddressAnalyzer analyzer;

    public AnalyzerMenu(ConsoleInput input, ReportPrinter printer, AddressAnalyzer analyzer) {
        this.input = input;
        this.printer = printer;
        this.analyzer = analyzer;
    }

    public void run() {
        System.out.println("Статистика по справочнику адресов (CSV или XML).");
        System.out.println("Чтобы завершить работу, введите \"" + EXIT_COMMAND
                + "\" или нажмите Ctrl+D.");
        try {
            while (true) {
                String line = input.readLine("Путь к файлу: ");
                if (line.equalsIgnoreCase(EXIT_COMMAND)) {
                    break;
                }
                if (line.isEmpty()) {
                    continue;
                }
                analyze(line);
            }
        } catch (InputClosedException e) {
            // stdin закрыли, просто выходим
            System.out.println();
        }
        System.out.println("До свидания!");
    }

    private void analyze(String line) {
        try {
            printer.print(analyzer.analyze(toPath(line)));
        } catch (IOException e) {
            System.out.println("Не удалось прочитать файл: " + e.getMessage());
        } catch (AddressFormatException | IllegalArgumentException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }

    // при перетаскивании файла в терминал путь приходит в кавычках или с экранированными пробелами
    private Path toPath(String line) {
        String path = line;
        if (path.length() > 1 && (path.startsWith("\"") && path.endsWith("\"")
                || path.startsWith("'") && path.endsWith("'"))) {
            path = path.substring(1, path.length() - 1);
        }
        return Path.of(path.replace("\\ ", " "));
    }
}
