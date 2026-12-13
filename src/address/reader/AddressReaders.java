package address.reader;

import java.nio.file.Path;
import java.util.Locale;
import java.util.Map;

public class AddressReaders {

    private final Map<String, AddressReader> readersByExtension;

    public AddressReaders(Map<String, AddressReader> readersByExtension) {
        this.readersByExtension = Map.copyOf(readersByExtension);
    }

    public AddressReader forFile(Path file) {
        String name = file.getFileName().toString();
        int dot = name.lastIndexOf('.');
        String extension = dot < 0 ? "" : name.substring(dot + 1).toLowerCase(Locale.ROOT);
        AddressReader reader = readersByExtension.get(extension);
        if (reader == null) {
            throw new IllegalArgumentException("Неподдерживаемый формат файла \"" + name
                    + "\". Поддерживаются: " + String.join(", ", readersByExtension.keySet()));
        }
        return reader;
    }
}
