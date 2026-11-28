package com.patubig.model;

/**
 * Represents agricultural crops commonly cultivated in the Philippines
 * with standardized weekly water requirements (in cubic meters per hectare)
 * based on simplified irrigation engineering guidelines (NIA / FAO benchmarks).
 */
public enum CropType {
    RICE(
        "Rice (Palay)",
        850.0,
        "High (Puddling & standing water; highly sensitive to drought)",
        1
    ),
    CORN(
        "Corn (Mais)",
        450.0,
        "Moderate (Sensitive during flowering and grain fill)",
        2
    ),
    VEGETABLES(
        "Vegetables (Gulay - Eggplant, Tomato, Onion)",
        300.0,
        "Low-Moderate (Shallow rooted; requires frequent light irrigation)",
        3
    ),
    SUGARCANE(
        "Sugarcane (Tubo)",
        550.0,
        "Moderate-High (Deep rooted; requires sustained moisture)",
        4
    ),
    ROOT_CROPS(
        "Root Crops (Kamote / Cassava)",
        250.0,
        "Low (Drought-tolerant; low water requirement)",
        5
    );

    private final String displayName;
    private final double weeklyWaterNeedM3PerHa;
    private final String droughtVulnerability;
    private final int code;

    CropType(String displayName, double weeklyWaterNeedM3PerHa, String droughtVulnerability, int code) {
        this.displayName = displayName;
        this.weeklyWaterNeedM3PerHa = weeklyWaterNeedM3PerHa;
        this.droughtVulnerability = droughtVulnerability;
        this.code = code;
    }

    public String getDisplayName() {
        return displayName;
    }

    public double getWeeklyWaterNeedM3PerHa() {
        return weeklyWaterNeedM3PerHa;
    }

    public String getDroughtVulnerability() {
        return droughtVulnerability;
    }

    public int getCode() {
        return code;
    }

    /**
     * Resolves a CropType from a numeric code.
     */
    public static CropType fromCode(int code) {
        for (CropType type : values()) {
            if (type.getCode() == code) {
                return type;
            }
        }
        return null;
    }
}
