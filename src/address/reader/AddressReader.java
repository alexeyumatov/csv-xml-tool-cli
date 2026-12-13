package address.reader;

import address.model.Address;

import java.io.IOException;
import java.nio.file.Path;
import java.util.function.Consumer;

public interface AddressReader {

    void read(Path file, Consumer<Address> consumer) throws IOException;
}
