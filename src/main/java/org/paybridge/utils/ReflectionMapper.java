package org.paybridge.utils;

import org.paybridge.model.FieldMapping;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;

public final class ReflectionMapper {
    private ReflectionMapper() {
    }

    public static <T> T map(Map<String, String> source, List<FieldMapping> mappings, Class<T> targetClass) {
        try {
            T target = targetClass.getDeclaredConstructor().newInstance();
            for (FieldMapping mapping : mappings) {
                String value = source.get(mapping.getSourceField());
                if (value == null) {
                    continue;
                }

                Field field = findField(targetClass, mapping.getTargetField());
                if (field == null) {
                    continue;
                }

                field.setAccessible(true);
                Object converted = TypeConverter.convert(value, mapping.getDataType(), field.getType());
                field.set(target, converted);
            }
            return target;
        } catch (Exception e) {
            throw new IllegalStateException("Failed to map fields to " + targetClass.getSimpleName(), e);
        }
    }

    private static Field findField(Class<?> clazz, String name) {
        Class<?> current = clazz;
        while (current != null && current != Object.class) {
            try {
                return current.getDeclaredField(name);
            } catch (NoSuchFieldException ignored) {
                current = current.getSuperclass();
            }
        }
        return null;
    }
}
