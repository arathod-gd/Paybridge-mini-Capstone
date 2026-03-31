package org.paybridge.rawiso;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class RawIso8583Message {
    private final String mti;
    private final String primaryBitmap;
    private final String secondaryBitmap;
    private final Map<Integer, String> fields;
    private final String trailingData;
    private final List<String> warnings;

    public RawIso8583Message(String mti,
                             String primaryBitmap,
                             String secondaryBitmap,
                             Map<Integer, String> fields,
                             String trailingData,
                             List<String> warnings) {
        this.mti = mti;
        this.primaryBitmap = primaryBitmap;
        this.secondaryBitmap = secondaryBitmap;
        this.fields = Collections.unmodifiableMap(new LinkedHashMap<>(fields));
        this.trailingData = trailingData;
        this.warnings = List.copyOf(warnings);
    }

    public String getMti() {
        return mti;
    }

    public String getPrimaryBitmap() {
        return primaryBitmap;
    }

    public String getSecondaryBitmap() {
        return secondaryBitmap;
    }

    public Map<Integer, String> getFields() {
        return fields;
    }

    public String getTrailingData() {
        return trailingData;
    }

    public List<String> getWarnings() {
        return warnings;
    }
}
