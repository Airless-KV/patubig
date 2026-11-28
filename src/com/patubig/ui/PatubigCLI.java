package com.patubig.ui;

import com.patubig.model.*;
import com.patubig.service.FarmerRepository;
import com.patubig.service.SchedulerService;

import java.io.IOException;
import java.util.List;

import static com.patubig.ui.ConsoleUtils.*;

/**
 * Console user interface controller for the Patubig system.
 */
public class PatubigCLI {
    private final FarmerRepository repository;
    private final SchedulerService scheduler;
    private final Reservoir reservoir;
    private ScheduleResult lastScheduleResult;
    private static final String DEFAULT_CSV_PATH = "data/patubig_farmers.csv";

    public PatubigCLI() {
        this.repository = new FarmerRepository();
        this.scheduler = new SchedulerService();
        // Default reservoir level: 10,000 m³
        this.reservoir = new Reservoir(10000.0);
        this.lastScheduleResult = null;
    }

    public void start() {
        printBanner();
        boolean running = true;

        while (running) {
            displayDashboardSummary();
            printMainMenu();

            int choice = readInt("Select an option", 0, 7);
            System.out.println();

            switch (choice) {
                case 1 -> handleRegisterFarmer();
                case 2 -> handleUpdateReservoir();
                case 3 -> handleGenerateSchedule();
                case 4 -> handleViewCropStatus();
                case 5 -> handleViewAllFarmers();
                case 6 -> handleLoadDemoData();
                case 7 -> handleFileStorage();
                case 0 -> {
                    System.out.println(GREEN + "Thank you for using Patubig. Mabuhay ang magsasakang Pilipino!" + RESET);
                    running = false;
                }
            }
        }
    }

    private void displayDashboardSummary() {
        System.out.println();
        System.out.println(CYAN + "┌──────────────────────────────── SYSTEM STATUS ─────────────────────────────┐" + RESET);
        System.out.printf(CYAN + "│" + RESET + "  Registered Farmers : " + BOLD + "%-5d" + RESET +
                "  │  Weekly Reservoir Supply : " + BOLD + "%-10.1f m³" + RESET + "  │%n",
                repository.getCount(), reservoir.getTotalAvailableM3());

        double totalDemand = calculateTotalDemand();
        double balance = reservoir.getTotalAvailableM3() - totalDemand;
        String balanceStr = balance >= 0
                ? GREEN + String.format("+%.1f m³ (Surplus)", balance) + RESET
                : RED + String.format("%.1f m³ (DEFICIT)", balance) + RESET;

        System.out.printf(CYAN + "│" + RESET + "  Total Weekly Demand: " + BOLD + "%-10.1f m³" + RESET +
                "  │  Water Supply Balance    : %-30s " + CYAN + "│%n",
                totalDemand, balanceStr);
        System.out.println(CYAN + "└────────────────────────────────────────────────────────────────────────────┘" + RESET);
    }

    private void printMainMenu() {
        System.out.println(BOLD + "\nMAIN MENU - SYSTEM OPERATIONS:" + RESET);
        System.out.println("  " + CYAN + "[1]" + RESET + " Register Farmer");
        System.out.println("  " + CYAN + "[2]" + RESET + " Update Reservoir Level (Set Available Supply)");
        System.out.println("  " + CYAN + "[3]" + RESET + " Generate Rotational Schedule (Priority & Volume Queue)");
        System.out.println("  " + CYAN + "[4]" + RESET + " View Crop Status (Deficit & Fulfillment Assessment)");
        System.out.println("  " + CYAN + "[5]" + RESET + " View All Registered Farmers");
        System.out.println("  " + CYAN + "[6]" + RESET + " Preload Sample Data (NIA District 3 Demo)");
        System.out.println("  " + CYAN + "[7]" + RESET + " File Storage (Save / Load CSV)");
        System.out.println("  " + RED + "[0]" + RESET + " Exit Patubig");
    }

    /**
     * Functionality 1: Register Farmer
     */
    private void handleRegisterFarmer() {
        printHeader("Register New Farmer");
        System.out.println("Enter the farmer's credentials and agricultural landholding details:\n");

        String name = readString("Farmer Full Name", true);
        String barangay = readString("Barangay / Location", true);
        double area = readDouble("Farm Area in Hectares (e.g. 1.5)", 0.1, 50.0);
        CropType cropType = selectCropType();

        System.out.println("\nSelect Priority Level:");
        System.out.println("  [1] Normal Priority (Standard seasonal rotation)");
        System.out.println("  [2] High Priority (Flowering/heading crop stage)");
        System.out.println("  [3] Urgent / Rescue Priority (Severe prior drought exposure)");
        int priority = readInt("Enter Priority Level", 1, 3);

        Farmer farmer = repository.registerFarmer(name, barangay, area, cropType, priority);

        System.out.println(GREEN + "\n✔ Farmer successfully registered!" + RESET);
        System.out.printf("  Farmer ID       : %s%n", farmer.getId());
        System.out.printf("  Name            : %s (%s)%n", farmer.getName(), farmer.getBarangay());
        System.out.printf("  Crop & Area     : %s (%.2f ha)%n", cropType.getDisplayName(), area);
        System.out.printf("  Weekly Water Need: %.1f m³ (based on %.0f m³/ha/wk)%n",
                farmer.getWeeklyRequirementM3(), cropType.getWeeklyWaterNeedM3PerHa());

        pressEnterToContinue();
    }

    /**
     * Functionality 2: Update Reservoir Level
     */
    private void handleUpdateReservoir() {
        printHeader("Update Reservoir Level");
        System.out.printf("Current Weekly Available Supply: " + BOLD + "%.1f m³" + RESET + "%n",
                reservoir.getTotalAvailableM3());
        System.out.printf("Total Agricultural Water Demand: " + BOLD + "%.1f m³" + RESET + " (across %d farms)%n%n",
                calculateTotalDemand(), repository.getCount());

        System.out.println("Please input the total volume of water released by NIA or stored in the reservoir for this week.");
        double newSupply = readDouble("Enter Total Available Water in Cubic Meters (m³)", 0.0, 1000000.0);

        reservoir.setTotalAvailableM3(newSupply);
        reservoir.resetAllocation();

        System.out.println(GREEN + "\n✔ Reservoir supply successfully updated!" + RESET);
        System.out.printf("  New Available Volume: %.1f m³%n", reservoir.getTotalAvailableM3());
        System.out.printf("  Estimated Daily Canal Flow Limit: %.1f m³/day%n", reservoir.getDailyCanalLimitM3());

        double demand = calculateTotalDemand();
        if (newSupply < demand) {
            System.out.println(YELLOW + "\n⚠ ALERT: Reservoir supply is less than total demand (" +
                    String.format("%.1f m³ vs %.1f m³ needed", newSupply, demand) + ").");
            System.out.println("  The rotational scheduler will prioritize crops with highest drought vulnerability" +
                    " and adjust rationing." + RESET);
        } else {
            System.out.println(GREEN + "\n✔ Water supply is sufficient to fulfill 100% of standard crop requirements." + RESET);
        }

        pressEnterToContinue();
    }

    /**
     * Functionality 3: Generate Rotational Schedule
     */
    private void handleGenerateSchedule() {
        printHeader("Generate Rotational Irrigation Schedule");

        if (repository.getCount() == 0) {
            System.out.println(RED + "⚠ No farmers registered yet! Please register farmers first or load sample data." + RESET);
            pressEnterToContinue();
            return;
        }

        if (reservoir.getTotalAvailableM3() <= 0.0) {
            System.out.println(YELLOW + "⚠ Reservoir supply is currently 0.0 m³." + RESET);
            System.out.println("Would you like to update the reservoir level before scheduling?");
            System.out.println("  [1] Yes, set reservoir supply now");
            System.out.println("  [2] Proceed anyway (simulate zero supply)");
            int opt = readInt("Select", 1, 2);
            if (opt == 1) {
                double newSupply = readDouble("Enter Available Water (m³)", 100.0, 1000000.0);
                reservoir.setTotalAvailableM3(newSupply);
            }
        }

        System.out.println("\nSelect Scheduling Strategy:");
        System.out.println("  [1] " + BOLD + "Priority & Agricultural Necessity" + RESET +
                " (Prioritizes high-vulnerability crops like Palay, critical growth stages, & prior deficits)");
        System.out.println("  [2] " + BOLD + "Strict Sequential Turnout" + RESET +
                " (Sequential FIFO order along lateral turnouts)");
        int stratChoice = readInt("Select Strategy", 1, 2);
        SchedulerService.SchedulingStrategy strategy = stratChoice == 1
                ? SchedulerService.SchedulingStrategy.PRIORITY_BASED
                : SchedulerService.SchedulingStrategy.SEQUENTIAL_FIFO;

        boolean applyRationing = false;
        double totalDemand = calculateTotalDemand();
        if (reservoir.getTotalAvailableM3() < totalDemand) {
            System.out.println(YELLOW + "\n⚠ Water Scarcity Detected (Supply: " +
                    String.format("%.1f m³", reservoir.getTotalAvailableM3()) + " < Demand: " +
                    String.format("%.1f m³", totalDemand) + ")." + RESET);
            System.out.println("How should the deficit be handled?");
            System.out.println("  [1] " + BOLD + "Fair Proportional Rationing" + RESET +
                    " (Every served farmer receives a proportional share of available water)");
            System.out.println("  [2] " + BOLD + "Full-Quota Sequential Cutoff" + RESET +
                    " (Full quota given in priority queue sequence until water runs dry; remaining queued)");
            int rationChoice = readInt("Select Scarcity Policy", 1, 2);
            applyRationing = (rationChoice == 1);
        }

        System.out.println(CYAN + "\nCalculating rotational distribution matrix..." + RESET);
        lastScheduleResult = scheduler.generateSchedule(
                repository.getAllFarmers(),
                reservoir,
                strategy,
                applyRationing
        );

        // Display results
        displayScheduleTable(lastScheduleResult);

        pressEnterToContinue();
    }

    private void displayScheduleTable(ScheduleResult result) {
        System.out.println();
        System.out.println(CYAN + "═".repeat(110) + RESET);
        System.out.println(BOLD + WHITE_BRIGHT + "                     7-DAY ROTATIONAL IRRIGATION SCHEDULE (NIA PATUBIG)                     " + RESET);
        System.out.println(CYAN + "═".repeat(110) + RESET);
        System.out.printf("  Total Supply: %-12.1f m³ │ Total Demand: %-12.1f m³ │ Total Allocated: %-12.1f m³ (%.1f%%)%n",
                result.getReservoirAvailableM3(),
                result.getTotalDemandedM3(),
                result.getTotalAllocatedM3(),
                result.getSystemFulfillmentPercentage());
        System.out.printf("  Served Farms: %d/%d │ Unserved Queue: %d │ Remaining Reservoir Water: %.1f m³%n",
                result.getServedFarmersCount(),
                result.getTotalFarmers(),
                result.getUnservedFarmersCount(),
                result.getRemainingReservoirM3());
        System.out.println(CYAN + "─".repeat(110) + RESET);

        System.out.printf(BOLD + "%-24s │ %-6s │ %-20s │ %-12s │ %-6s │ %-10s │ %-10s │ %-10s%n" + RESET,
                "Rotational Slot", "ID", "Farmer Name", "Crop Type", "Area", "Demand", "Allocated", "Status");
        System.out.println("─".repeat(110));

        int lastDay = -1;
        for (ScheduleEntry entry : result.getEntries()) {
            if (entry.getDayNumber() != lastDay) {
                lastDay = entry.getDayNumber();
                System.out.printf(CYAN + "▶ %s%n" + RESET, entry.getDayName());
            }

            Farmer f = entry.getFarmer();
            String statusColor = entry.getFulfillmentPercent() >= 99.9 ? GREEN
                    : entry.getFulfillmentPercent() >= 60.0 ? YELLOW : RED;

            System.out.printf("   %-21s │ %-6s │ %-20s │ %-12s │ %4.2f ha │ %7.1f m³ │ %7.1f m³ │ " + statusColor + "%-10s" + RESET + "%n",
                    "",
                    f.getId(),
                    truncate(f.getName(), 20),
                    truncate(f.getCropType().getDisplayName(), 12),
                    f.getAreaHectares(),
                    entry.getWaterDemandedM3(),
                    entry.getWaterAssignedM3(),
                    entry.getStatusRemarks());
        }

        if (!result.getUnservedQueue().isEmpty()) {
            System.out.println(RED + "─".repeat(110) + RESET);
            System.out.println(RED + BOLD + "⚠ UNSERVED QUEUE (WATER EXHAUSTED - DEFERRED TO NEXT ROTATION CYCLE):" + RESET);
            for (Farmer f : result.getUnservedQueue()) {
                System.out.printf(RED + "   %-21s │ %-6s │ %-20s │ %-12s │ %4.2f ha │ %7.1f m³ │ %7.1f m³ │ %-10s%n" + RESET,
                        "QUEUED (Next Cycle)",
                        f.getId(),
                        truncate(f.getName(), 20),
                        truncate(f.getCropType().getDisplayName(), 12),
                        f.getAreaHectares(),
                        f.getWeeklyRequirementM3(),
                        0.0,
                        "DROUGHT CUTOFF");
            }
        }
        System.out.println(CYAN + "═".repeat(110) + RESET);
    }

    /**
     * Functionality 4: View Crop Status
     */
    private void handleViewCropStatus() {
        printHeader("Crop Status & Water Deficit Assessment");

        List<Farmer> farmers = repository.getAllFarmers();
        if (farmers.isEmpty()) {
            System.out.println(RED + "⚠ No farmers registered yet! Please register farmers first or load sample data." + RESET);
            pressEnterToContinue();
            return;
        }

        System.out.printf(BOLD + "%-6s │ %-20s │ %-14s │ %-6s │ %-10s │ %-10s │ %-10s │ %-8s │ %-20s%n" + RESET,
                "ID", "Farmer Name", "Crop Type", "Area", "Required", "Allocated", "Deficit", "Fulfill%", "Crop Status");
        System.out.println("─".repeat(122));

        double totalReq = 0.0;
        double totalAlloc = 0.0;
        double totalDeficit = 0.0;

        int fulfilledCount = 0;
        int stressedCount = 0;
        int unservedCount = 0;

        for (Farmer f : farmers) {
            double req = f.getWeeklyRequirementM3();
            double alloc = f.getLastAllocatedM3();
            double def = f.getWaterDeficitM3();
            double pct = f.getFulfillmentPercentage();

            totalReq += req;
            totalAlloc += alloc;
            totalDeficit += def;

            String color;
            if (pct >= 99.9) {
                color = GREEN;
                fulfilledCount++;
            } else if (pct >= 50.0) {
                color = YELLOW;
                stressedCount++;
            } else {
                color = RED;
                unservedCount++;
            }

            System.out.printf("%-6s │ %-20s │ %-14s │ %4.2f ha │ %7.1f m³ │ %7.1f m³ │ %7.1f m³ │ %6.1f%%  │ " + color + "%-20s" + RESET + "%n",
                    f.getId(),
                    truncate(f.getName(), 20),
                    truncate(f.getCropType().getDisplayName(), 14),
                    f.getAreaHectares(),
                    req,
                    alloc,
                    def,
                    pct,
                    f.getStatusLabel());
        }

        System.out.println("─".repeat(122));
        System.out.printf(BOLD + "TOTALS: %d Farms │ Req: %.1f m³ │ Alloc: %.1f m³ │ Deficit: %.1f m³ (Overall Fulfillment: %.1f%%)%n" + RESET,
                farmers.size(), totalReq, totalAlloc, totalDeficit,
                totalReq > 0 ? (totalAlloc / totalReq) * 100.0 : 100.0);
        System.out.printf("Summary: " + GREEN + "✔ Fulfilled: %d" + RESET + "  |  " +
                YELLOW + "⚠ Stressed/Partial: %d" + RESET + "  |  " +
                RED + "✖ Critical/Unserved: %d" + RESET + "%n", fulfilledCount, stressedCount, unservedCount);

        pressEnterToContinue();
    }

    /**
     * View All Registered Farmers
     */
    private void handleViewAllFarmers() {
        printHeader("Master Registry of Smallholder Farmers");
        List<Farmer> farmers = repository.getAllFarmers();

        if (farmers.isEmpty()) {
            System.out.println("No registered farmers found.");
            pressEnterToContinue();
            return;
        }

        System.out.printf(BOLD + "%-6s │ %-22s │ %-16s │ %-16s │ %-8s │ %-12s │ %-10s%n" + RESET,
                "ID", "Farmer Name", "Barangay", "Crop Type", "Area (ha)", "Water Need", "Priority");
        System.out.println("─".repeat(100));

        for (Farmer f : farmers) {
            String prioLabel = switch (f.getPriorityLevel()) {
                case 3 -> RED + "Urgent (3)" + RESET;
                case 2 -> YELLOW + "High (2)" + RESET;
                default -> "Normal (1)";
            };
            System.out.printf("%-6s │ %-22s │ %-16s │ %-16s │ %6.2f ha │ %7.1f m³/wk │ %s%n",
                    f.getId(),
                    truncate(f.getName(), 22),
                    truncate(f.getBarangay(), 16),
                    truncate(f.getCropType().getDisplayName(), 16),
                    f.getAreaHectares(),
                    f.getWeeklyRequirementM3(),
                    prioLabel);
        }
        System.out.println("─".repeat(100));
        System.out.printf("Total Registered Farmers: %d | Total Land Area: %.2f hectares%n",
                farmers.size(), farmers.stream().mapToDouble(Farmer::getAreaHectares).sum());

        pressEnterToContinue();
    }

    /**
     * Preload Sample Data
     */
    private void handleLoadDemoData() {
        printHeader("Load Sample NIA District Dataset");
        System.out.println("This will populate the system with 10 representative smallholder farmers");
        System.out.println("from an Irrigators' Association in Central Luzon (Rice, Corn, Gulay, Tubo).");
        System.out.println("Note: Existing in-memory farmer list will be replaced.\n");

        System.out.println("  [1] Confirm and Load Demo Data");
        System.out.println("  [2] Cancel");
        int opt = readInt("Select", 1, 2);

        if (opt == 1) {
            repository.loadDemoData();
            reservoir.setTotalAvailableM3(8500.0); // Set a realistic scarce level for 10 farmers (~11,000 m³ needed)
            System.out.println(GREEN + "\n✔ 10 demo farmers loaded successfully!" + RESET);
            System.out.printf("  Total Agricultural Demand : %.1f m³%n", calculateTotalDemand());
            System.out.printf("  Initial Reservoir Water    : %.1f m³ (Simulating Moderate Scarcity)%n",
                    reservoir.getTotalAvailableM3());
        } else {
            System.out.println("Action cancelled.");
        }
        pressEnterToContinue();
    }

    /**
     * CSV File I/O
     */
    private void handleFileStorage() {
        printHeader("File Persistence (CSV Storage)");
        System.out.println("  [1] Save current farmers to CSV (" + DEFAULT_CSV_PATH + ")");
        System.out.println("  [2] Load farmers from CSV (" + DEFAULT_CSV_PATH + ")");
        System.out.println("  [3] Back to Main Menu");

        int choice = readInt("Select", 1, 3);
        switch (choice) {
            case 1 -> {
                try {
                    repository.saveToCSV(DEFAULT_CSV_PATH);
                    System.out.println(GREEN + "✔ Farmers successfully saved to " + DEFAULT_CSV_PATH + RESET);
                } catch (IOException e) {
                    System.out.println(RED + "✖ Error saving file: " + e.getMessage() + RESET);
                }
            }
            case 2 -> {
                try {
                    int count = repository.loadFromCSV(DEFAULT_CSV_PATH);
                    if (count > 0) {
                        System.out.println(GREEN + "✔ Successfully loaded " + count + " farmers from " + DEFAULT_CSV_PATH + RESET);
                    } else {
                        System.out.println(YELLOW + "⚠ File not found or empty: " + DEFAULT_CSV_PATH + RESET);
                    }
                } catch (IOException e) {
                    System.out.println(RED + "✖ Error loading file: " + e.getMessage() + RESET);
                }
            }
        }
        pressEnterToContinue();
    }

    private double calculateTotalDemand() {
        return repository.getAllFarmers().stream()
                .mapToDouble(Farmer::getWeeklyRequirementM3)
                .sum();
    }

    private String truncate(String str, int maxLen) {
        if (str == null) return "";
        if (str.length() <= maxLen) return str;
        return str.substring(0, maxLen - 2) + "..";
    }
}
