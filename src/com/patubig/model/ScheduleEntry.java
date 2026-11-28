package com.patubig.model;

/**
 * Represents an individual schedule assignment for a farmer
 * within the 7-day rotational irrigation schedule.
 */
public class ScheduleEntry {
    private final int dayNumber;
    private final String dayName;
    private final Farmer farmer;
    private final double waterAssignedM3;
    private final double waterDemandedM3;
    private final double fulfillmentPercent;
    private final String statusRemarks;

    public ScheduleEntry(int dayNumber, String dayName, Farmer farmer,
                         double waterAssignedM3, double waterDemandedM3,
                         String statusRemarks) {
        this.dayNumber = dayNumber;
        this.dayName = dayName;
        this.farmer = farmer;
        this.waterAssignedM3 = waterAssignedM3;
        this.waterDemandedM3 = waterDemandedM3;
        this.fulfillmentPercent = waterDemandedM3 > 0 ? (waterAssignedM3 / waterDemandedM3) * 100.0 : 100.0;
        this.statusRemarks = statusRemarks;
    }

    public int getDayNumber() {
        return dayNumber;
    }

    public String getDayName() {
        return dayName;
    }

    public Farmer getFarmer() {
        return farmer;
    }

    public double getWaterAssignedM3() {
        return waterAssignedM3;
    }

    public double getWaterDemandedM3() {
        return waterDemandedM3;
    }

    public double getFulfillmentPercent() {
        return fulfillmentPercent;
    }

    public String getStatusRemarks() {
        return statusRemarks;
    }
}
