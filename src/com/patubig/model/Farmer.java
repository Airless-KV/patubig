package com.patubig.model;

/**
 * Represents a registered smallholder farmer and their landholding.
 * Tracks crop water demand, allocated supply, and irrigation status.
 */
public class Farmer {
    private final String id;
    private String name;
    private String barangay;
    private double areaHectares;
    private CropType cropType;
    private double lastAllocatedM3;
    private String scheduledDay;
    private int priorityLevel; // 1 (Normal) to 3 (Urgent / Drought rescue)

    public Farmer(String id, String name, String barangay, double areaHectares, CropType cropType) {
        this.id = id;
        this.name = name;
        this.barangay = barangay;
        this.areaHectares = areaHectares;
        this.cropType = cropType;
        this.lastAllocatedM3 = 0.0;
        this.scheduledDay = "Unscheduled";
        this.priorityLevel = 1;
    }

    public Farmer(String id, String name, String barangay, double areaHectares, CropType cropType,
                  double lastAllocatedM3, String scheduledDay, int priorityLevel) {
        this.id = id;
        this.name = name;
        this.barangay = barangay;
        this.areaHectares = areaHectares;
        this.cropType = cropType;
        this.lastAllocatedM3 = lastAllocatedM3;
        this.scheduledDay = scheduledDay;
        this.priorityLevel = priorityLevel;
    }

    /**
     * Calculates the weekly water requirement in cubic meters based on land area and crop type.
     * Formula: Area (ha) * Crop Water Demand (m³/ha/week)
     */
    public double getWeeklyRequirementM3() {
        if (cropType == null) return 0.0;
        return areaHectares * cropType.getWeeklyWaterNeedM3PerHa();
    }

    /**
     * Calculates the water deficit (unfulfilled volume) in cubic meters.
     */
    public double getWaterDeficitM3() {
        double requirement = getWeeklyRequirementM3();
        return Math.max(0.0, requirement - lastAllocatedM3);
    }

    /**
     * Calculates the percentage of crop water requirement fulfilled.
     */
    public double getFulfillmentPercentage() {
        double req = getWeeklyRequirementM3();
        if (req <= 0.0) return 100.0;
        return Math.min(100.0, (lastAllocatedM3 / req) * 100.0);
    }

    /**
     * Human-readable crop status label based on fulfillment ratio.
     */
    public String getStatusLabel() {
        double pct = getFulfillmentPercentage();
        if (pct >= 99.9) {
            return "FULFILLED (Optimal)";
        } else if (pct >= 75.0) {
            return "ADEQUATE (Minor Deficit)";
        } else if (pct >= 50.0) {
            return "STRESSED (Moderate Deficit)";
        } else if (pct > 0.0) {
            return "CRITICAL (Severe Deficit)";
        } else {
            return "UNSERVED (Drought Risk)";
        }
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getBarangay() {
        return barangay;
    }

    public void setBarangay(String barangay) {
        this.barangay = barangay;
    }

    public double getAreaHectares() {
        return areaHectares;
    }

    public void setAreaHectares(double areaHectares) {
        this.areaHectares = areaHectares;
    }

    public CropType getCropType() {
        return cropType;
    }

    public void setCropType(CropType cropType) {
        this.cropType = cropType;
    }

    public double getLastAllocatedM3() {
        return lastAllocatedM3;
    }

    public void setLastAllocatedM3(double lastAllocatedM3) {
        this.lastAllocatedM3 = lastAllocatedM3;
    }

    public String getScheduledDay() {
        return scheduledDay;
    }

    public void setScheduledDay(String scheduledDay) {
        this.scheduledDay = scheduledDay;
    }

    public int getPriorityLevel() {
        return priorityLevel;
    }

    public void setPriorityLevel(int priorityLevel) {
        this.priorityLevel = priorityLevel;
    }

    /**
     * Resets allocation status for a new scheduling cycle.
     */
    public void resetAllocation() {
        this.lastAllocatedM3 = 0.0;
        this.scheduledDay = "Unscheduled";
    }

    @Override
    public String toString() {
        return String.format("[%s] %s (%s, %.2f ha, %s) Req: %.1f m³ | Allocated: %.1f m³ [%.1f%%]",
                id, name, barangay, areaHectares, cropType.getDisplayName(),
                getWeeklyRequirementM3(), lastAllocatedM3, getFulfillmentPercentage());
    }
}
