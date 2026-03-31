package org.paybridge.utils;

import java.math.BigDecimal;
import java.time.Instant;

public final class TypeConverter {
    private TypeConverter() {
    }

    public static Object convert(String value, String dataType, Class<?> targetType) {
        if (value == null) {
            return null;
        }

        String typeHint = dataType == null ? "" : dataType.trim().toUpperCase();

        if (!typeHint.isEmpty()) {
            return convertByHint(value, typeHint, targetType);
        }

        return convertByTarget(value, targetType);
    }

    private static Object convertByHint(String value, String typeHint, Class<?> targetType) {
        return switch (typeHint) {
            case "STRING" -> value;
            case "INT", "INTEGER" -> Integer.parseInt(value);
            case "LONG" -> Long.parseLong(value);
            case "DOUBLE" -> Double.parseDouble(value);
            case "DECIMAL" -> new BigDecimal(value);
            case "BOOLEAN" -> Boolean.parseBoolean(value);
            case "INSTANT" -> toInstant(value);
            default -> convertByTarget(value, targetType);
        };
    }

    private static Object convertByTarget(String value, Class<?> targetType) {
        if (targetType == String.class) {
            return value;
        }
        if (targetType == Integer.class || targetType == int.class) {
            return Integer.parseInt(value);
        }
        if (targetType == Long.class || targetType == long.class) {
            return Long.parseLong(value);
        }
        if (targetType == Double.class || targetType == double.class) {
            return Double.parseDouble(value);
        }
        if (targetType == BigDecimal.class) {
            return new BigDecimal(value);
        }
        if (targetType == Boolean.class || targetType == boolean.class) {
            return Boolean.parseBoolean(value);
        }
        if (targetType == Instant.class) {
            return toInstant(value);
        }

        return value;
    }

    private static Instant toInstant(String value) {
        String trimmed = value.trim();
        if (trimmed.matches("\\d+")) {
            long epoch = Long.parseLong(trimmed);
            if (trimmed.length() > 10) {
                return Instant.ofEpochMilli(epoch);
            }
            return Instant.ofEpochSecond(epoch);
        }
        return Instant.parse(trimmed);
    }
}
