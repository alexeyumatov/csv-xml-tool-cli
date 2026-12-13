package address.reader;

import java.util.HashMap;
import java.util.Map;

public class StringCache {

    private final Map<String, String> values = new HashMap<>();

    public String get(String value) {
        String cached = values.putIfAbsent(value, value);
        return cached == null ? value : cached;
    }
}
