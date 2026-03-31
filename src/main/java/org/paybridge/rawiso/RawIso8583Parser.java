package org.paybridge.rawiso;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.paybridge.rawiso.RawIso8583FieldDefinition.LengthType.FIXED;
import static org.paybridge.rawiso.RawIso8583FieldDefinition.LengthType.LLLVAR;
import static org.paybridge.rawiso.RawIso8583FieldDefinition.LengthType.LLVAR;

public class RawIso8583Parser {
    private static final Map<Integer, RawIso8583FieldDefinition> FIELD_DEFINITIONS = createDefinitions();

    public RawIso8583Message parse(String input) {
        if (input == null || input.isBlank()) {
            throw new IllegalArgumentException("Raw ISO-8583 input cannot be blank");
        }

        String payload = input.trim();
        if (payload.length() < 20) {
            throw new IllegalArgumentException("Raw ISO-8583 input must contain at least an MTI and primary bitmap");
        }

        String mti = payload.substring(0, 4);
        String primaryBitmap = payload.substring(4, 20).toUpperCase();
        List<Integer> primaryFields = decodeBitmap(primaryBitmap, 1);
        boolean secondaryBitmapFlag = primaryFields.contains(1);

        ParseAttempt chosen = parseAttempt(payload, mti, primaryBitmap, false);
        if (secondaryBitmapFlag && payload.length() >= 36) {
            ParseAttempt withSecondary = parseAttempt(payload, mti, primaryBitmap, true);
            if (isBetter(withSecondary, chosen)) {
                chosen = withSecondary;
            } else {
                chosen.warnings.add("Primary bitmap flagged a secondary bitmap, but the payload parsed more cleanly without consuming one.");
            }
        }

        return new RawIso8583Message(
                chosen.mti,
                chosen.primaryBitmap,
                chosen.secondaryBitmap,
                chosen.fields,
                chosen.trailingData,
                chosen.warnings
        );
    }

    private ParseAttempt parseAttempt(String payload, String mti, String primaryBitmap, boolean consumeSecondaryBitmap) {
        int cursor = 20;
        String secondaryBitmap = null;
        List<Integer> fieldNumbers = new ArrayList<>(decodeBitmap(primaryBitmap, 1));
        fieldNumbers.remove(Integer.valueOf(1));
        List<String> warnings = new ArrayList<>();

        if (consumeSecondaryBitmap) {
            if (payload.length() < cursor + 16) {
                warnings.add("Secondary bitmap was expected, but the payload ended before 16 hex characters were available.");
                return new ParseAttempt(mti, primaryBitmap, null, Collections.emptyMap(), payload.substring(cursor), warnings);
            }
            secondaryBitmap = payload.substring(cursor, cursor + 16).toUpperCase();
            cursor += 16;
            fieldNumbers.addAll(decodeBitmap(secondaryBitmap, 65));
        }

        Collections.sort(fieldNumbers);
        Map<Integer, String> fields = new LinkedHashMap<>();

        for (int fieldNumber : fieldNumbers) {
            RawIso8583FieldDefinition definition = FIELD_DEFINITIONS.get(fieldNumber);
            if (definition == null) {
                warnings.add("Field " + fieldNumber + " is present in the bitmap but has no parser definition. Remaining data was left unparsed.");
                break;
            }

            ReadResult result = readField(payload, cursor, definition);
            if (!result.success()) {
                warnings.add(result.message());
                break;
            }

            fields.put(fieldNumber, result.value());
            cursor = result.nextCursor();
        }

        String trailingData = cursor < payload.length() ? payload.substring(cursor) : "";
        if (!trailingData.isEmpty()) {
            warnings.add("Trailing data remained after parsing: " + trailingData);
        }

        return new ParseAttempt(mti, primaryBitmap, secondaryBitmap, fields, trailingData, warnings);
    }

    private boolean isBetter(ParseAttempt candidate, ParseAttempt current) {
        if (candidate.fields.size() != current.fields.size()) {
            return candidate.fields.size() > current.fields.size();
        }
        if (candidate.trailingData.length() != current.trailingData.length()) {
            return candidate.trailingData.length() < current.trailingData.length();
        }
        return candidate.warnings.size() < current.warnings.size();
    }

    private ReadResult readField(String payload, int cursor, RawIso8583FieldDefinition definition) {
        if (cursor >= payload.length()) {
            return ReadResult.failure("Field " + definition.getFieldNumber() + " (" + definition.getDescription() + ") could not be read because no payload remained.");
        }

        int dataLength;
        int start = cursor;
        if (definition.getLengthType() == FIXED) {
            dataLength = definition.getLength();
        } else {
            int lengthDigits = definition.getLengthType() == LLVAR ? 2 : 3;
            if (payload.length() < cursor + lengthDigits) {
                return ReadResult.failure("Field " + definition.getFieldNumber() + " (" + definition.getDescription() + ") is missing its length indicator.");
            }
            String encodedLength = payload.substring(cursor, cursor + lengthDigits);
            if (!encodedLength.chars().allMatch(Character::isDigit)) {
                return ReadResult.failure("Field " + definition.getFieldNumber() + " (" + definition.getDescription() + ") has a non-numeric length indicator: " + encodedLength);
            }
            dataLength = Integer.parseInt(encodedLength);
            if (dataLength > definition.getLength()) {
                return ReadResult.failure("Field " + definition.getFieldNumber() + " (" + definition.getDescription() + ") declared length " + dataLength + " which exceeds max " + definition.getLength());
            }
            start += lengthDigits;
        }

        if (payload.length() < start + dataLength) {
            return ReadResult.failure("Field " + definition.getFieldNumber() + " (" + definition.getDescription() + ") expected " + dataLength + " characters, but only " + (payload.length() - start) + " remained.");
        }

        String value = payload.substring(start, start + dataLength);
        return ReadResult.success(value, start + dataLength);
    }

    private List<Integer> decodeBitmap(String bitmapHex, int startField) {
        if (bitmapHex.length() != 16) {
            throw new IllegalArgumentException("Bitmap must be exactly 16 hexadecimal characters: " + bitmapHex);
        }

        List<Integer> fields = new ArrayList<>();
        for (int i = 0; i < bitmapHex.length(); i++) {
            int nibble = Character.digit(bitmapHex.charAt(i), 16);
            if (nibble < 0) {
                throw new IllegalArgumentException("Bitmap contains a non-hex character: " + bitmapHex.charAt(i));
            }
            for (int bit = 0; bit < 4; bit++) {
                if ((nibble & (1 << (3 - bit))) != 0) {
                    fields.add(startField + (i * 4) + bit);
                }
            }
        }
        return fields;
    }

    private static Map<Integer, RawIso8583FieldDefinition> createDefinitions() {
        Map<Integer, RawIso8583FieldDefinition> definitions = new LinkedHashMap<>();
        definitions.put(2, new RawIso8583FieldDefinition(2, LLVAR, 19, "Primary account number"));
        definitions.put(3, new RawIso8583FieldDefinition(3, FIXED, 6, "Processing code"));
        definitions.put(4, new RawIso8583FieldDefinition(4, FIXED, 12, "Amount"));
        definitions.put(7, new RawIso8583FieldDefinition(7, FIXED, 10, "Transmission date and time"));
        definitions.put(11, new RawIso8583FieldDefinition(11, FIXED, 6, "System trace audit number"));
        definitions.put(12, new RawIso8583FieldDefinition(12, FIXED, 6, "Local transaction time"));
        definitions.put(13, new RawIso8583FieldDefinition(13, FIXED, 4, "Local transaction date"));
        definitions.put(32, new RawIso8583FieldDefinition(32, LLVAR, 11, "Acquiring institution identification code"));
        definitions.put(37, new RawIso8583FieldDefinition(37, FIXED, 12, "Retrieval reference number"));
        definitions.put(39, new RawIso8583FieldDefinition(39, FIXED, 2, "Response code"));
        definitions.put(41, new RawIso8583FieldDefinition(41, FIXED, 8, "Card acceptor terminal identification"));
        definitions.put(43, new RawIso8583FieldDefinition(43, FIXED, 40, "Card acceptor name and location"));
        definitions.put(48, new RawIso8583FieldDefinition(48, LLLVAR, 999, "Additional private data"));
        definitions.put(49, new RawIso8583FieldDefinition(49, FIXED, 3, "Transaction currency code"));
        return Collections.unmodifiableMap(definitions);
    }

    private record ReadResult(boolean success, String value, int nextCursor, String message) {
        private static ReadResult success(String value, int nextCursor) {
            return new ReadResult(true, value, nextCursor, null);
        }

        private static ReadResult failure(String message) {
            return new ReadResult(false, null, -1, message);
        }
    }

    private static final class ParseAttempt {
        private final String mti;
        private final String primaryBitmap;
        private final String secondaryBitmap;
        private final Map<Integer, String> fields;
        private final String trailingData;
        private final List<String> warnings;

        private ParseAttempt(String mti,
                             String primaryBitmap,
                             String secondaryBitmap,
                             Map<Integer, String> fields,
                             String trailingData,
                             List<String> warnings) {
            this.mti = mti;
            this.primaryBitmap = primaryBitmap;
            this.secondaryBitmap = secondaryBitmap;
            this.fields = fields;
            this.trailingData = trailingData;
            this.warnings = warnings;
        }
    }
}
