package com.areainsider.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum ListingType {
    RENT("RENT", "🏠 For Rent"),
    SALE("SALE", "🏡 For Sale"),
    PG("PG", "🛏️ PG / Hostel"),
    COMMERCIAL("COMMERCIAL", "🏢 Commercial"),
    FLATMATE("FLATMATE", "👥 Flatmate Wanted");

    private final String value;
    private final String label;

    ListingType(String value, String label) {
        this.value = value;
        this.label = label;
    }

    @JsonValue
    public String getValue() {
        return value;
    }

    @JsonCreator
    public static ListingType fromValue(String value) {
        for (ListingType type : ListingType.values()) {
            if (type.value.equalsIgnoreCase(value) ||
                    type.name().equalsIgnoreCase(value)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown ListingType: " + value);
    }

    public String getLabel() {
        return label;
    }
}