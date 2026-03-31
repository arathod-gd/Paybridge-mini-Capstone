package org.paybridge.model;

public class FieldMapping {
    private String sourceField;
    private String targetField;
    private String dataType;

    public FieldMapping() {
    }

    public FieldMapping(String sourceField, String targetField, String dataType) {
        this.sourceField = sourceField;
        this.targetField = targetField;
        this.dataType = dataType;
    }

    public String getSourceField() {
        return sourceField;
    }

    public void setSourceField(String sourceField) {
        this.sourceField = sourceField;
    }

    public String getTargetField() {
        return targetField;
    }

    public void setTargetField(String targetField) {
        this.targetField = targetField;
    }

    public String getDataType() {
        return dataType;
    }

    public void setDataType(String dataType) {
        this.dataType = dataType;
    }
}
