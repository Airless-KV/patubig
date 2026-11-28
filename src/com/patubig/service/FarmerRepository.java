package com.patubig.service;

import com.patubig.model.CropType;
import com.patubig.model.Farmer;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * Manages in-memory storage of registered farmers using an ArrayList,
 * and provides optional CSV file persistence to preserve data between sessions.
 */
public class FarmerRepository {
    private final List<Farmer> farmers;
    private int nextSequenceId;

    public FarmerRepository() {
        this.farmers = new ArrayList<>();
        this.nextSequenceId = 1;
    }

    /**
     * Registers a new farmer and auto-generates a unique ID (e.g., F-101).
     */
    public synchronized Farmer registerFarmer(String name, String barangay, double areaHectares, CropType cropType, int priorityLevel) {
        String id = String.format("F-%03d", nextSequenceId++);
        Farmer farmer = new Farmer(id, name, barangay, areaHectares, cropType);
        farmer.setPriorityLevel(priorityLevel);
        farmers.add(farmer);
        return farmer;
    }

    public List<Farmer> getAllFarmers() {
        return Collections.unmodifiableList(farmers);
    }

    public Optional<Farmer> findById(String id) {
        return farmers.stream()
                .filter(f -> f.getId().equalsIgnoreCase(id.trim()))
                .findFirst();
    }

    public boolean removeFarmer(String id) {
        return farmers.removeIf(f -> f.getId().equalsIgnoreCase(id.trim()));
    }

    public int getCount() {
        return farmers.size();
    }

    public void clear() {
        farmers.clear();
        nextSequenceId = 1;
    }

    /**
     * Preloads realistic Filipino smallholder farmer data from an Irrigators' Association.
     */
    public void loadDemoData() {
        clear();
        registerFarmer("Mang Juan Dela Cruz", "San Isidro", 2.5, CropType.RICE, 2);
        registerFarmer("Aling Maria Santos", "Poblacion Sur", 1.8, CropType.RICE, 1);
        registerFarmer("Rodrigo Dizon", "Maligaya", 3.2, CropType.CORN, 1);
        registerFarmer("Elena Bautista", "San Roque", 0.8, CropType.VEGETABLES, 3);
        registerFarmer("Tatang Pedro Manalo", "San Isidro", 4.0, CropType.RICE, 2);
        registerFarmer("Antonio Dimagiba", "Santo Rosario", 2.2, CropType.SUGARCANE, 1);
        registerFarmer("Remedios Ramos", "Maligaya", 1.2, CropType.ROOT_CROPS, 1);
        registerFarmer("Florante Garcia", "Poblacion Norte", 2.7, CropType.CORN, 2);
        registerFarmer("Marites Aquino", "San Roque", 1.5, CropType.RICE, 1);
        registerFarmer("Danilo Alcantara", "Bagong Pag-asa", 1.0, CropType.VEGETABLES, 1);
    }

    /**
     * Saves farmer records to a CSV file for persistent storage.
     */
    public void saveToCSV(String filePath) throws IOException {
        Files.createDirectories(Paths.get(filePath).getParent());
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            writer.write("id,name,barangay,areaHectares,cropTypeCode,lastAllocatedM3,scheduledDay,priorityLevel");
            writer.newLine();
            for (Farmer f : farmers) {
                writer.write(String.format("%s,%s,%s,%.4f,%d,%.4f,%s,%d",
                        escapeCsv(f.getId()),
                        escapeCsv(f.getName()),
                        escapeCsv(f.getBarangay()),
                        f.getAreaHectares(),
                        f.getCropType() != null ? f.getCropType().getCode() : 1,
                        f.getLastAllocatedM3(),
                        escapeCsv(f.getScheduledDay()),
                        f.getPriorityLevel()));
                writer.newLine();
            }
        }
    }

    /**
     * Loads farmer records from a CSV file.
     */
    public int loadFromCSV(String filePath) throws IOException {
        File file = new File(filePath);
        if (!file.exists()) {
            return 0;
        }

        List<Farmer> loadedList = new ArrayList<>();
        int maxSeq = 0;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line = reader.readLine(); // Header
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split(",", -1);
                if (parts.length >= 8) {
                    String id = parts[0].trim();
                    String name = parts[1].trim();
                    String barangay = parts[2].trim();
                    double area = Double.parseDouble(parts[3].trim());
                    int cropCode = Integer.parseInt(parts[4].trim());
                    CropType crop = CropType.fromCode(cropCode);
                    if (crop == null) crop = CropType.RICE;
                    double allocated = Double.parseDouble(parts[5].trim());
                    String day = parts[6].trim();
                    int priority = Integer.parseInt(parts[7].trim());

                    Farmer f = new Farmer(id, name, barangay, area, crop, allocated, day, priority);
                    loadedList.add(f);

                    if (id.startsWith("F-")) {
                        try {
                            int seq = Integer.parseInt(id.substring(2));
                            if (seq > maxSeq) maxSeq = seq;
                        } catch (NumberFormatException ignored) {}
                    }
                }
            }
        }

        farmers.clear();
        farmers.addAll(loadedList);
        this.nextSequenceId = maxSeq + 1;
        return loadedList.size();
    }

    private String escapeCsv(String val) {
        if (val == null) return "";
        return val.replace(",", " ");
    }
}
