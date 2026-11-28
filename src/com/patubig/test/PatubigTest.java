package com.patubig.test;

import com.patubig.model.*;
import com.patubig.service.FarmerRepository;
import com.patubig.service.SchedulerService;

import java.io.File;
import java.util.List;

/**
 * Automated test suite verifying core functional requirements of the Patubig system.
 */
public class PatubigTest {
    public static void main(String[] args) {
        System.out.println("Running Patubig System Automated Verification Suite...\n");

        testRegistrationAndWaterCalculations();
        testReservoirUpdate();
        testRotationalSchedulingWithQueue();
        testScarcityHandlingAndUnservedQueue();
        testCropStatusDeficitReporting();
        testCsvPersistence();

        System.out.println("\n✔ ALL TESTS PASSED SUCCESSFULLY! (6/6 Test Suites)");
    }

    private static void assertEquals(String testName, Object expected, Object actual) {
        if (!expected.equals(actual)) {
            throw new AssertionError(String.format("[%s FAILED] Expected: %s, Actual: %s", testName, expected, actual));
        }
        System.out.println("  ✔ [PASS] " + testName);
    }

    private static void assertTrue(String testName, boolean condition) {
        if (!condition) {
            throw new AssertionError(String.format("[%s FAILED] Expected condition to be true", testName));
        }
        System.out.println("  ✔ [PASS] " + testName);
    }

    private static void testRegistrationAndWaterCalculations() {
        System.out.println("--- Test Suite 1: Registration and Crop Water Need Calculations ---");
        FarmerRepository repo = new FarmerRepository();

        // 2.0 ha of Rice -> 2.0 * 850 = 1700 m³
        Farmer f1 = repo.registerFarmer("Juan Dela Cruz", "San Isidro", 2.0, CropType.RICE, 1);
        assertEquals("Farmer ID Generated", "F-001", f1.getId());
        assertEquals("Rice Weekly Water Need", 1700.0, f1.getWeeklyRequirementM3());

        // 3.0 ha of Corn -> 3.0 * 450 = 1350 m³
        Farmer f2 = repo.registerFarmer("Maria Santos", "Poblacion", 3.0, CropType.CORN, 2);
        assertEquals("Corn Weekly Water Need", 1350.0, f2.getWeeklyRequirementM3());

        // 1.5 ha of Vegetables -> 1.5 * 300 = 450 m³
        Farmer f3 = repo.registerFarmer("Pedro Ramos", "Maligaya", 1.5, CropType.VEGETABLES, 1);
        assertEquals("Vegetables Weekly Water Need", 450.0, f3.getWeeklyRequirementM3());

        assertEquals("Total Registered Count", 3, repo.getCount());
    }

    private static void testReservoirUpdate() {
        System.out.println("\n--- Test Suite 2: Reservoir Level Updates ---");
        Reservoir reservoir = new Reservoir(5000.0);
        assertEquals("Initial Reservoir Supply", 5000.0, reservoir.getTotalAvailableM3());

        reservoir.setTotalAvailableM3(12000.0);
        assertEquals("Updated Reservoir Supply", 12000.0, reservoir.getTotalAvailableM3());
        assertTrue("Daily Canal Limit Computed", reservoir.getDailyCanalLimitM3() > 0);
    }

    private static void testRotationalSchedulingWithQueue() {
        System.out.println("\n--- Test Suite 3: 7-Day Rotational Scheduling (Queue & ArrayList) ---");
        FarmerRepository repo = new FarmerRepository();
        repo.loadDemoData(); // 10 farmers

        Reservoir reservoir = new Reservoir(15000.0); // Abundant supply
        SchedulerService scheduler = new SchedulerService();

        ScheduleResult result = scheduler.generateSchedule(
                repo.getAllFarmers(),
                reservoir,
                SchedulerService.SchedulingStrategy.PRIORITY_BASED,
                false
        );

        assertEquals("Total Scheduled Entries", 10, result.getServedFarmersCount());
        assertEquals("Unserved Queue Empty under Surplus", 0, result.getUnservedFarmersCount());
        assertTrue("All 100% Fulfilled", result.getSystemFulfillmentPercentage() >= 99.9);
        assertTrue("Remaining Reservoir Positive", result.getRemainingReservoirM3() > 0);
    }

    private static void testScarcityHandlingAndUnservedQueue() {
        System.out.println("\n--- Test Suite 4: Scarcity Allocation and Backlog Queue ---");
        FarmerRepository repo = new FarmerRepository();
        repo.loadDemoData(); // ~11,000 m³ total demand across 10 farmers

        // Restrict reservoir supply to 3,000 m³ (severe drought)
        Reservoir reservoir = new Reservoir(3000.0);
        SchedulerService scheduler = new SchedulerService();

        ScheduleResult result = scheduler.generateSchedule(
                repo.getAllFarmers(),
                reservoir,
                SchedulerService.SchedulingStrategy.PRIORITY_BASED,
                false
        );

        assertTrue("Deficit Scenario Detected", result.isDeficitScenario());
        assertTrue("Some Farmers Served", result.getServedFarmersCount() > 0);
        assertTrue("Unserved Farmers Queued", result.getUnservedFarmersCount() > 0);
        assertTrue("Water Exhausted or Allocated <= Available", result.getTotalAllocatedM3() <= 3000.0);
    }

    private static void testCropStatusDeficitReporting() {
        System.out.println("\n--- Test Suite 5: Crop Status & Water Deficit Calculation ---");
        Farmer f = new Farmer("F-999", "Mang Berting", "Barangay 1", 2.0, CropType.RICE);
        // Requirement = 2.0 * 850 = 1700 m³
        assertEquals("Initial Status Unserved", "UNSERVED (Drought Risk)", f.getStatusLabel());
        assertEquals("Initial Deficit Equals Demand", 1700.0, f.getWaterDeficitM3());

        // Partial allocation: 850 m³ (50%)
        f.setLastAllocatedM3(850.0);
        assertEquals("Partial Deficit", 850.0, f.getWaterDeficitM3());
        assertEquals("50% Fulfillment", 50.0, f.getFulfillmentPercentage());
        assertEquals("Stressed Status", "STRESSED (Moderate Deficit)", f.getStatusLabel());

        // Full allocation: 1700 m³
        f.setLastAllocatedM3(1700.0);
        assertEquals("Zero Deficit", 0.0, f.getWaterDeficitM3());
        assertEquals("100% Fulfillment", 100.0, f.getFulfillmentPercentage());
        assertEquals("Fulfilled Status", "FULFILLED (Optimal)", f.getStatusLabel());
    }

    private static void testCsvPersistence() {
        System.out.println("\n--- Test Suite 6: CSV Persistence (Save & Load) ---");
        FarmerRepository repo = new FarmerRepository();
        repo.registerFarmer("Test Farmer 1", "Brgy A", 1.5, CropType.RICE, 2);
        repo.registerFarmer("Test Farmer 2", "Brgy B", 2.5, CropType.CORN, 1);

        String tempCsv = "data/test_farmers.csv";
        try {
            repo.saveToCSV(tempCsv);
            assertTrue("CSV File Created", new File(tempCsv).exists());

            FarmerRepository loadedRepo = new FarmerRepository();
            int count = loadedRepo.loadFromCSV(tempCsv);
            assertEquals("Loaded Farmer Count", 2, count);

            Farmer loadedF1 = loadedRepo.getAllFarmers().get(0);
            assertEquals("Loaded Farmer Name", "Test Farmer 1", loadedF1.getName());
            assertEquals("Loaded Crop Type", CropType.RICE, loadedF1.getCropType());
            assertEquals("Loaded Area", 1.5, loadedF1.getAreaHectares());

            new File(tempCsv).delete();
        } catch (Exception e) {
            throw new RuntimeException("CSV persistence failed: " + e.getMessage(), e);
        }
    }
}
