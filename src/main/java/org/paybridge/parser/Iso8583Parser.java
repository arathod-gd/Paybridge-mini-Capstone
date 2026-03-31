package org.paybridge.parser;

import java.util.LinkedHashMap;
import java.util.Map;

public class Iso8583Parser implements Parser<Map<String, String>> {
    @Override
    public Map<String, String> parse(String input) {
        Map<String, String> fields = new LinkedHashMap<>();
        if (input == null || input.isBlank()) {
            return fields;
        }

        String[] pairs = input.split("\\|");
        for (String pair : pairs) {
            String trimmed = pair.trim();
            if (trimmed.isEmpty()) {
                continue;
            }

            int idx = trimmed.indexOf('=');
            if (idx <= 0 || idx == trimmed.length() - 1) {
                continue;
            }

            String key = trimmed.substring(0, idx).trim();
            String value = trimmed.substring(idx + 1).trim();
            fields.put(key, value);
        }

        return fields;
    }
}
