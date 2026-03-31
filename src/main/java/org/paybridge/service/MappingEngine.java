package org.paybridge.service;

import org.paybridge.model.FieldMapping;
import org.paybridge.utils.ReflectionMapper;

import java.util.List;
import java.util.Map;

public class MappingEngine {
    public <T> T map(Map<String, String> source, List<FieldMapping> mappings, Class<T> targetClass) {
        return ReflectionMapper.map(source, mappings, targetClass);
    }
}
