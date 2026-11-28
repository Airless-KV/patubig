package com.patubig.ui;

import com.patubig.model.CropType;

import java.util.Scanner;

/**
 * Utility methods for formatting console output, box drawing,
 * and resilient user input validation.
 */
public class ConsoleUtils {
    // ANSI Colors for enhanced terminal display
    public static final String RESET = "\u001B[0m";
    public static final String BOLD = "\u001B[1m";
    public static final String RED = "\u001B[31m";
    public static final String GREEN = "\u001B[32m";
    public static final String YELLOW = "\u001B[33m";
    public static final String BLUE = "\u001B[34m";
    public static final String CYAN = "\u001B[36m";
    public static final String WHITE_BRIGHT = "\u001B[97m";

    private static final Scanner scanner = new Scanner(System.in);

    public static void printHeader(String title) {
        System.out.println();
        System.out.println(CYAN + "═".repeat(78) + RESET);
        System.out.printf(BOLD + CYAN + "  💧  %s" + RESET + "%n", title.toUpperCase());
        System.out.println(CYAN + "═".repeat(78) + RESET);
    }

    public static void printBanner() {
        System.out.println(CYAN + "╔════════════════════════════════════════════════════════════════════════════╗" + RESET);
        System.out.println(CYAN + "║" + BOLD + WHITE_BRIGHT + "   ██████╗  █████╗ ████████╗██╗   ██╗██████╗ ██╗ ██████╗                    " + CYAN + "║" + RESET);
        System.out.println(CYAN + "║" + BOLD + WHITE_BRIGHT + "   ██╔══██╗██╔══██╗╚══██╔══╝██║   ██║██╔══██╗██║██╔════╝                    " + CYAN + "║" + RESET);
        System.out.println(CYAN + "║" + BOLD + WHITE_BRIGHT + "   ██████╔╝███████║   ██║   ██║   ██║██████╔╝██║██║  ███╗                   " + CYAN + "║" + RESET);
        System.out.println(CYAN + "║" + BOLD + WHITE_BRIGHT + "   ██╔═══╝ ██╔══██║   ██║   ██║   ██║██╔══██╗██║██║   ██║                   " + CYAN + "║" + RESET);
        System.out.println(CYAN + "║" + BOLD + WHITE_BRIGHT + "   ██║     ██║  ██║   ██║   ╚██████╔╝██████╔╝██║╚██████╔╝                   " + CYAN + "║" + RESET);
        System.out.println(CYAN + "║" + BOLD + WHITE_BRIGHT + "   ╚═╝     ╚═╝  ╚═╝   ╚═╝    ╚═════╝ ╚═════╝ ╚═╝ ╚═════╝                    " + CYAN + "║" + RESET);
        System.out.println(CYAN + "║" + YELLOW + "   Fair Agricultural Water Allocation & Rotational Scheduling System        " + CYAN + "║" + RESET);
        System.out.println(CYAN + "║" + WHITE_BRIGHT + "   Dedicated to Filipino Smallholder Farmers & Irrigators' Associations (IA) " + CYAN + "║" + RESET);
        System.out.println(CYAN + "╚════════════════════════════════════════════════════════════════════════════╝" + RESET);
    }

    public static void printDivider() {
        System.out.println("─".repeat(78));
    }

    public static String readString(String prompt, boolean required) {
        while (true) {
            System.out.print(BOLD + prompt + RESET + ": ");
            String input = scanner.nextLine().trim();
            if (required && input.isEmpty()) {
                System.out.println(RED + "⚠ Input cannot be empty. Please enter a valid value." + RESET);
                continue;
            }
            return input;
        }
    }

    public static double readDouble(String prompt, double min, double max) {
        while (true) {
            System.out.printf(BOLD + "%s (%.1f - %.1f)" + RESET + ": ", prompt, min, max);
            String line = scanner.nextLine().trim();
            try {
                double val = Double.parseDouble(line);
                if (val < min || val > max) {
                    System.out.printf(RED + "⚠ Value must be between %.1f and %.1f.%n" + RESET, min, max);
                    continue;
                }
                return val;
            } catch (NumberFormatException e) {
                System.out.println(RED + "⚠ Invalid numeric format. Please enter a valid decimal number." + RESET);
            }
        }
    }

    public static int readInt(String prompt, int min, int max) {
        while (true) {
            System.out.printf(BOLD + "%s [%d-%d]" + RESET + ": ", prompt, min, max);
            String line = scanner.nextLine().trim();
            try {
                int val = Integer.parseInt(line);
                if (val < min || val > max) {
                    System.out.printf(RED + "⚠ Choice must be between %d and %d.%n" + RESET, min, max);
                    continue;
                }
                return val;
            } catch (NumberFormatException e) {
                System.out.println(RED + "⚠ Invalid integer. Please enter a valid number." + RESET);
            }
        }
    }

    public static CropType selectCropType() {
        System.out.println(BOLD + "\nSelect Crop Type:" + RESET);
        for (CropType type : CropType.values()) {
            System.out.printf("  [%d] %-30s (Water Need: %.0f m³/ha/wk) - %s%n",
                    type.getCode(),
                    type.getDisplayName(),
                    type.getWeeklyWaterNeedM3PerHa(),
                    type.getDroughtVulnerability());
        }
        int code = readInt("Enter Crop Code", 1, CropType.values().length);
        return CropType.fromCode(code);
    }

    public static void pressEnterToContinue() {
        System.out.print(YELLOW + "\nPress [ENTER] to return to main menu..." + RESET);
        scanner.nextLine();
    }
}
