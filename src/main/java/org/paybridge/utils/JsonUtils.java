package org.paybridge.utils;

import java.lang.reflect.Field;
import java.util.LinkedHashMap;
import java.util.Map;

public final class JsonUtils {
    private JsonUtils() {
    }

    public static String toJson(Object obj) {
        if (obj == null) {
            return "null";
        }

        Map<String, Object> values = new LinkedHashMap<>();
        Class<?> clazz = obj.getClass();
        for (Field field : clazz.getDeclaredFields()) {
            field.setAccessible(true);
            try {
                values.put(field.getName(), field.get(obj));
            } catch (IllegalAccessException e) {
                values.put(field.getName(), null);
            }
        }

        StringBuilder sb = new StringBuilder();
        sb.append("{");
        boolean first = true;
        for (Map.Entry<String, Object> entry : values.entrySet()) {
            if (!first) {
                sb.append(", ");
            }
            first = false;
            sb.append("\"").append(escape(entry.getKey())).append("\"").append(": ");
            sb.append(toJsonValue(entry.getValue()));
        }
        sb.append("}");
        return sb.toString();
    }

    private static String toJsonValue(Object value) {
        if (value == null) {
            return "null";
        }
        if (value instanceof Number || value instanceof Boolean) {
            return value.toString();
        }
        return "\"" + escape(value.toString()) + "\"";
    }

    private static String escape(String value) {
        return value.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }
}
