package com.areainsider.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

@Getter
public enum PropertyType {
    ONE_BHK("1BHK", "1 BHK"),
    TWO_BHK("2BHK", "2 BHK"),
    THREE_BHK("3BHK", "3 BHK"),
    FOUR_PLUS_BHK("4BHK", "4+ BHK"),
    STUDIO("STUDIO", "Studio"),
    VILLA("VILLA", "Villa"),
    PLOT("PLOT", "Plot"),
    SHOP("SHOP", "Shop"),
    OFFICE("OFFICE", "Office");

    private final String value;
    private final String label;

    PropertyType(String value, String label) {
        this.value = value;
        this.label = label;
    }

    // This tells Jackson to use 'value' for serialization
    @JsonValue
    public String getValue() {
        return value;
    }

    // This tells Jackson to accept 'value' for deserialization
    @JsonCreator
    public static PropertyType fromValue(String value) {
        for (PropertyType type : PropertyType.values()) {
            if (type.value.equalsIgnoreCase(value) ||
                    type.name().equalsIgnoreCase(value)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown PropertyType: " + value);
    }
}