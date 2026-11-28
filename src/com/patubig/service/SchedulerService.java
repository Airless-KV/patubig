package com.patubig.service;

import com.patubig.model.Farmer;
import com.patubig.model.Reservoir;
import com.patubig.model.ScheduleEntry;
import com.patubig.model.ScheduleResult;

import java.util.*;

/**
 * Service responsible for calculating rotational water schedules using
 * Java Collections (ArrayList and Queue) to manage sequential farm turnouts.
 * Implements agricultural necessity-based prioritization during water scarcity.
 */
public class SchedulerService {

    public enum SchedulingStrategy {
        PRIORITY_BASED("Priority & Agricultural Necessity (Vulnerability + Deficit)"),
        SEQUENTIAL_FIFO("Strict Sequential Turnout (Registration Order)");

        private final String description;

        SchedulingStrategy(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    private static final String[] DAYS_OF_WEEK = {
        "Day 1 (Monday - Lateral A)",
        "Day 2 (Tuesday - Lateral B)",
        "Day 3 (Wednesday - Lateral C)",
        "Day 4 (Thursday - Lateral D)",
        "Day 5 (Friday - Sub-Lateral E)",
        "Day 6 (Saturday - Tail-end Canal F)",
        "Day 7 (Sunday - Reserve & Maintenance Balancing)"
    };

    /**
     * Generates a 7-day rotational irrigation schedule.
     *
     * @param registeredFarmers Master list of farmers (ArrayList)
     * @param reservoir Current state of the water reservoir
     * @param strategy Scheduling algorithm (Priority vs FIFO)
     * @param applyProportionalRationing If true and water is scarce, proration is applied
     *                                   so every farmer gets a survival ration rather than total cutoff.
     * @return ScheduleResult containing the generated schedule and unserved queue.
     */
    public ScheduleResult generateSchedule(List<Farmer> registeredFarmers,
                                          Reservoir reservoir,
                                          SchedulingStrategy strategy,
                                          boolean applyProportionalRationing) {
        if (registeredFarmers == null || registeredFarmers.isEmpty()) {
            return new ScheduleResult(Collections.emptyList(), Collections.emptyList(),
                    0, 0, reservoir.getTotalAvailableM3(), reservoir.getTotalAvailableM3(), 0);
        }

        // Calculate total weekly water demand across all registered farms
        double totalDemandM3 = 0.0;
        for (Farmer f : registeredFarmers) {
            f.resetAllocation();
            totalDemandM3 += f.getWeeklyRequirementM3();
        }

        // Create working list from ArrayList
        List<Farmer> workingList = new ArrayList<>(registeredFarmers);

        // Sort based on strategy
        if (strategy == SchedulingStrategy.PRIORITY_BASED) {
            workingList.sort((f1, f2) -> {
                // 1. Explicit priority level descending (3 = urgent, 1 = normal)
                int cmpPriority = Integer.compare(f2.getPriorityLevel(), f1.getPriorityLevel());
                if (cmpPriority != 0) return cmpPriority;

                // 2. Crop drought vulnerability / water criticality
                // Rice (1) > Sugarcane (4) > Corn (2) > Veggies (3) > Root crops (5)
                int rank1 = getCropUrgencyRank(f1);
                int rank2 = getCropUrgencyRank(f2);
                int cmpCrop = Integer.compare(rank1, rank2);
                if (cmpCrop != 0) return cmpCrop;

                // 3. Current water deficit descending (highest deficit first)
                int cmpDeficit = Double.compare(f2.getWaterDeficitM3(), f1.getWaterDeficitM3());
                if (cmpDeficit != 0) return cmpDeficit;

                // 4. Fallback to registration order
                return f1.getId().compareTo(f2.getId());
            });
        }

        // Populate sequential distribution Queue (FIFO processing)
        Queue<Farmer> distributionQueue = new LinkedList<>(workingList);

        double totalReservoirAvailable = reservoir.getTotalAvailableM3();
        double remainingReservoir = totalReservoirAvailable;
        double totalAllocatedSoFar = 0.0;

        // Determine scarcity ratio if demand exceeds supply
        double scarcityRatio = 1.0;
        if (totalReservoirAvailable < totalDemandM3 && totalDemandM3 > 0) {
            scarcityRatio = totalReservoirAvailable / totalDemandM3;
        }

        // Calculate daily target volume for balanced 7-day rotational flow
        double dailyCanalCapacity = Math.max(
                reservoir.getDailyCanalLimitM3(),
                (totalReservoirAvailable / 7.0) * 1.3
        );

        List<ScheduleEntry> scheduledEntries = new ArrayList<>();
        List<Farmer> unservedList = new ArrayList<>();

        int currentDayIndex = 0;
        double currentDayWaterAccumulated = 0.0;

        while (!distributionQueue.isEmpty()) {
            Farmer farmer = distributionQueue.poll();
            double demanded = farmer.getWeeklyRequirementM3();

            // Check if reservoir is completely exhausted
            if (remainingReservoir <= 0.001) {
                farmer.setLastAllocatedM3(0.0);
                farmer.setScheduledDay("UNSERVED (Water Exhausted)");
                unservedList.add(farmer);
                continue;
            }

            // Determine quota for this farmer
            double desiredAllocation;
            if (applyProportionalRationing && scarcityRatio < 1.0) {
                // Fair proportional rationing with a floor to prevent non-viable trickle
                desiredAllocation = Math.min(demanded, demanded * scarcityRatio);
            } else {
                // Full allocation queueing: serve full requirement until water runs out
                desiredAllocation = demanded;
            }

            // Ensure we don't allocate more than physically remaining in reservoir
            double actualAllocation = Math.min(desiredAllocation, remainingReservoir);

            // Check if adding this farmer exceeds daily canal discharge limit
            // and we still have upcoming days left to distribute into
            if (currentDayWaterAccumulated + actualAllocation > dailyCanalCapacity && currentDayIndex < 6) {
                // Move to next rotational day
                currentDayIndex++;
                currentDayWaterAccumulated = 0.0;
            }

            // Deduct from reservoir
            remainingReservoir -= actualAllocation;
            totalAllocatedSoFar += actualAllocation;
            currentDayWaterAccumulated += actualAllocation;

            // Update farmer record
            farmer.setLastAllocatedM3(actualAllocation);
            String dayName = DAYS_OF_WEEK[currentDayIndex];
            farmer.setScheduledDay(dayName);

            // Create schedule entry
            String remarks;
            double pct = farmer.getFulfillmentPercentage();
            if (pct >= 99.9) {
                remarks = "Full Allocation";
            } else if (pct >= 60.0) {
                remarks = String.format("Rationed (%.0f%% Quota)", pct);
            } else {
                remarks = String.format("Restricted (%.0f%% - Critical)", pct);
            }

            ScheduleEntry entry = new ScheduleEntry(
                    currentDayIndex + 1,
                    dayName,
                    farmer,
                    actualAllocation,
                    demanded,
                    remarks
            );
            scheduledEntries.add(entry);
        }

        return new ScheduleResult(
                scheduledEntries,
                unservedList,
                totalDemandM3,
                totalAllocatedSoFar,
                totalReservoirAvailable,
                remainingReservoir,
                registeredFarmers.size()
        );
    }

    private int getCropUrgencyRank(Farmer f) {
        if (f.getCropType() == null) return 99;
        return switch (f.getCropType()) {
            case RICE -> 1;       // Highest urgency: submerged crop dies rapidly under dry spell
            case CORN -> 2;       // High urgency: vulnerable to heat stress
            case SUGARCANE -> 3;  // Moderate-high
            case VEGETABLES -> 4; // Moderate
            case ROOT_CROPS -> 5; // Low: resilient
        };
    }
}
