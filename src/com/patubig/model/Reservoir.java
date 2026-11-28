package com.patubig.model;

/**
 * Represents the communal irrigation water source or reservoir
 * serving the Irrigators' Association (IA).
 */
public class Reservoir {
    private double totalAvailableM3;
    private double allocatedM3;
    private double dailyCanalLimitM3; // Max daily canal discharge capacity

    public Reservoir(double totalAvailableM3) {
        this.totalAvailableM3 = Math.max(0.0, totalAvailableM3);
        this.allocatedM3 = 0.0;
        this.dailyCanalLimitM3 = this.totalAvailableM3 > 0 ? (this.totalAvailableM3 / 7.0) * 1.5 : 5000.0;
    }

    public Reservoir(double totalAvailableM3, double dailyCanalLimitM3) {
        this.totalAvailableM3 = Math.max(0.0, totalAvailableM3);
        this.allocatedM3 = 0.0;
        this.dailyCanalLimitM3 = dailyCanalLimitM3 > 0 ? dailyCanalLimitM3 : 5000.0;
    }

    public double getTotalAvailableM3() {
        return totalAvailableM3;
    }

    public void setTotalAvailableM3(double totalAvailableM3) {
        this.totalAvailableM3 = Math.max(0.0, totalAvailableM3);
        // Default daily canal limit: allow up to 1/5th to 1/7th per day, with flexibility
        if (this.totalAvailableM3 > 0) {
            this.dailyCanalLimitM3 = Math.max(1000.0, (this.totalAvailableM3 / 7.0) * 1.4);
        }
    }

    public double getAllocatedM3() {
        return allocatedM3;
    }

    public double getRemainingM3() {
        return Math.max(0.0, totalAvailableM3 - allocatedM3);
    }

    public double getDailyCanalLimitM3() {
        return dailyCanalLimitM3;
    }

    public void setDailyCanalLimitM3(double dailyCanalLimitM3) {
        this.dailyCanalLimitM3 = Math.max(100.0, dailyCanalLimitM3);
    }

    public boolean allocate(double amountM3) {
        if (amountM3 <= 0) return true;
        if (allocatedM3 + amountM3 <= totalAvailableM3 + 0.0001) {
            allocatedM3 += amountM3;
            return true;
        }
        return false;
    }

    public void resetAllocation() {
        this.allocatedM3 = 0.0;
    }

    public double getUtilizationPercentage() {
        if (totalAvailableM3 <= 0) return 0.0;
        return Math.min(100.0, (allocatedM3 / totalAvailableM3) * 100.0);
    }
}
