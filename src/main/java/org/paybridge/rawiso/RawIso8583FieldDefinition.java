package org.paybridge.rawiso;

final class RawIso8583FieldDefinition {
    enum LengthType {
        FIXED,
        LLVAR,
        LLLVAR
    }

    private final int fieldNumber;
    private final LengthType lengthType;
    private final int length;
    private final String description;

    RawIso8583FieldDefinition(int fieldNumber, LengthType lengthType, int length, String description) {
        this.fieldNumber = fieldNumber;
        this.lengthType = lengthType;
        this.length = length;
        this.description = description;
    }

    int getFieldNumber() {
        return fieldNumber;
    }

    LengthType getLengthType() {
        return lengthType;
    }

    int getLength() {
        return length;
    }

    String getDescription() {
        return description;
    }
}
