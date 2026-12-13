package address.reader;

import address.model.Address;

import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLStreamConstants;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamReader;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.function.Consumer;

public class XmlAddressReader implements AddressReader {

    private static final String ITEM_ELEMENT = "item";

    private final XMLInputFactory factory;

    public XmlAddressReader() {
        factory = XMLInputFactory.newInstance();
        // справочнику DTD не нужен, а с ним парсер мог бы ходить по внешним ссылкам
        factory.setProperty(XMLInputFactory.SUPPORT_DTD, false);
        factory.setProperty(XMLInputFactory.IS_SUPPORTING_EXTERNAL_ENTITIES, false);
    }

    @Override
    public void read(Path file, Consumer<Address> consumer) throws IOException {
        try (InputStream in = Files.newInputStream(file)) {
            XMLStreamReader reader = factory.createXMLStreamReader(in);
            StringCache cache = new StringCache();
            try {
                while (reader.hasNext()) {
                    if (reader.next() == XMLStreamConstants.START_ELEMENT
                            && ITEM_ELEMENT.equals(reader.getLocalName())) {
                        consumer.accept(toAddress(reader, cache));
                    }
                }
            } finally {
                reader.close();
            }
        } catch (XMLStreamException e) {
            throw new AddressFormatException("Некорректный XML: " + e.getMessage(), e);
        }
    }

    private Address toAddress(XMLStreamReader reader, StringCache cache) {
        try {
            return Address.parse(
                    cache.get(attribute(reader, "city")),
                    cache.get(attribute(reader, "street")),
                    cache.get(attribute(reader, "house")),
                    attribute(reader, "floor")
            );
        } catch (IllegalArgumentException e) {
            int line = reader.getLocation().getLineNumber();
            throw new AddressFormatException("Строка " + line + ": " + e.getMessage(), e);
        }
    }

    private String attribute(XMLStreamReader reader, String name) {
        String value = reader.getAttributeValue(null, name);
        if (value == null) {
            throw new IllegalArgumentException("нет атрибута \"" + name + "\"");
        }
        return value;
    }
}
