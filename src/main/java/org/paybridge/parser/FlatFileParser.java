package org.paybridge.parser;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class FlatFileParser implements Parser<Map<String, String>> {
    private final String delimiter;
    private final List<String> fieldOrder;

    public FlatFileParser(String delimiter, List<String> fieldOrder) {
        this.delimiter = delimiter;
        this.fieldOrder = fieldOrder;
    }

    @Override
    public Map<String, String> parse(String input) {
        Map<String, String> fields = new LinkedHashMap<>();
        if (input == null || input.isBlank()) {
            return fields;
        }

        String[] values = input.split(delimiter, -1);
        for (int i = 0; i < values.length && i < fieldOrder.size(); i++) {
            fields.put(fieldOrder.get(i), values[i].trim());
        }
        return fields;
    }
}
