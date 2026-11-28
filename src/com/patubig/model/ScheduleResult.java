package com.patubig.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Encapsulates the complete outcome of a generated rotational irrigation schedule.
 */
public class ScheduleResult {
    private final List<ScheduleEntry> entries;
    private final List<Farmer> unservedQueue;
    private final double totalDemandedM3;
    private final double totalAllocatedM3;
    private final double reservoirAvailableM3;
    private final double remainingReservoirM3;
    private final int totalFarmers;
    private final int servedFarmersCount;
    private final int unservedFarmersCount;

    public ScheduleResult(List<ScheduleEntry> entries, List<Farmer> unservedQueue,
                          double totalDemandedM3, double totalAllocatedM3,
                          double reservoirAvailableM3, double remainingReservoirM3,
                          int totalFarmers) {
        this.entries = entries != null ? entries : new ArrayList<>();
        this.unservedQueue = unservedQueue != null ? unservedQueue : new ArrayList<>();
        this.totalDemandedM3 = totalDemandedM3;
        this.totalAllocatedM3 = totalAllocatedM3;
        this.reservoirAvailableM3 = reservoirAvailableM3;
        this.remainingReservoirM3 = remainingReservoirM3;
        this.totalFarmers = totalFarmers;
        this.servedFarmersCount = this.entries.size();
        this.unservedFarmersCount = this.unservedQueue.size();
    }

    public List<ScheduleEntry> getEntries() {
        return entries;
    }

    public List<Farmer> getUnservedQueue() {
        return unservedQueue;
    }

    public double getTotalDemandedM3() {
        return totalDemandedM3;
    }

    public double getTotalAllocatedM3() {
        return totalAllocatedM3;
    }

    public double getReservoirAvailableM3() {
        return reservoirAvailableM3;
    }

    public double getRemainingReservoirM3() {
        return remainingReservoirM3;
    }

    public int getTotalFarmers() {
        return totalFarmers;
    }

    public int getServedFarmersCount() {
        return servedFarmersCount;
    }

    public int getUnservedFarmersCount() {
        return unservedFarmersCount;
    }

    public double getSystemFulfillmentPercentage() {
        if (totalDemandedM3 <= 0.0) return 100.0;
        return (totalAllocatedM3 / totalDemandedM3) * 100.0;
    }

    public boolean isDeficitScenario() {
        return totalDemandedM3 > reservoirAvailableM3;
    }
}
