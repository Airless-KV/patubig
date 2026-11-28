<h1 align="center">Patubig</h1>

<p align="center">
  <em>"Fair agricultural water allocation and 7-day rotational irrigation scheduling for Irrigators' Associations."</em>
</p>

<p align="center">
  <a href="https://openjdk.org/"><img src="https://img.shields.io/badge/Java-17%2B%20(JDK%2021)-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white" alt="Java 17+ (JDK 21)"></a>
  <img src="https://img.shields.io/badge/Interface-Console%20CLI-1F2937?style=for-the-badge" alt="Console CLI">
  <img src="https://img.shields.io/badge/Persistence-CSV-239120?style=for-the-badge" alt="CSV Persistence">
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-MIT-yellow.svg?style=for-the-badge" alt="License: MIT"></a>
</p>

| Domain | Language | Interface | Storage | Testing | License |
| --- | --- | --- | --- | --- | --- |
| Irrigation Allocation & Scheduling | Java (`JDK 17+` / `21`) | Interactive Console (ANSI CLI) | CSV (`data/patubig_farmers.csv`) | Custom Test Suite (`6` Suites) | [MIT](LICENSE) |

---

## Overview

**Patubig** is a Java console application built for **Irrigators' Association (IA)** officers and **National Irrigation Administration (NIA)** district watermasters in the Philippines. Instead of relying on manual guesswork during dry spells, it computes crop-specific weekly water requirements, organizes lateral canal turnouts into a 7-day rotational schedule, and enforces transparent scarcity rationing for smallholder farms.

---

## Key Features

### 1. Farmer Registry & Crop Water Benchmarks

- **Structured Landholding Profiles**: Registers farmers with auto-generated IDs (`F-001`, `F-002`, ...), barangay, farm area (`0.1`–`50.0 ha`), crop type, and priority tier (`1` Normal, `2` High, `3` Urgent / Rescue).
- **Automated Demand Calculation**: Computes weekly demand using simplified NIA / FAO benchmarks:
  `Weekly Requirement (m³) = Area (ha) × Crop Water Demand (m³/ha/week)`

| Code | Crop Type | Weekly Demand (`m³/ha`) | Drought Vulnerability | Priority Rank |
| :---: | --- | :---: | --- | :---: |
| `1` | **Rice** (*Palay*) | `850.0` | High (Puddling & standing water; highly sensitive) | `1` (Highest) |
| `2` | **Corn** (*Mais*) | `450.0` | Moderate (Sensitive during flowering & grain fill) | `2` |
| `4` | **Sugarcane** (*Tubo*) | `550.0` | Moderate-High (Deep rooted; sustained moisture) | `3` |
| `3` | **Vegetables** (*Gulay — Eggplant, Tomato, Onion*) | `300.0` | Low-Moderate (Shallow rooted; frequent light irrigation) | `4` |
| `5` | **Root Crops** (*Kamote / Cassava*) | `250.0` | Low (Drought-tolerant; low water requirement) | `5` (Lowest) |

### 2. Reservoir Tracking & 7-Day Rotational Scheduling

- **Reservoir & Canal Balancing**: Tracks weekly available reservoir supply (`0.0`–`1,000,000.0 m³`), computes daily canal discharge limits, and flags supply surpluses or deficits on the live dashboard.
- **Collection-Backed Turnout Queue**: Organizes farmers from `ArrayList<Farmer>` into a `Queue<Farmer>` across a **7-day lateral canal rotation**:
  - `Day 1 (Monday - Lateral A)` through `Day 6 (Saturday - Tail-end Canal F)`, with `Day 7 (Sunday - Reserve & Maintenance Balancing)`.
- **Selectable Scheduling Strategies**:
  - **Priority & Agricultural Necessity (`PRIORITY_BASED`)**: Orders turnouts by explicit priority level, crop urgency rank, current water deficit, and registration ID.
  - **Strict Sequential Turnout (`SEQUENTIAL_FIFO`)**: Processes farmers strictly in registration order.
- **Scarcity Policies**:
  - **Fair Proportional Rationing**: Scales allocations by `supply / totalDemand` so served farmers receive an equitable survival share.
  - **Full-Quota Sequential Cutoff**: Grants full requirements down the queue until supply runs out, moving remaining farmers into the deferred `unservedQueue`.

### 3. Deficit Auditing, Demo Dataset & CSV Persistence

- **Crop Status Classification**: Audits `Water Deficit = max(0, Required - Allocated)` and fulfillment ratio across five status tiers:
  - `FULFILLED (Optimal)` (`≥ 99.9%`), `ADEQUATE (Minor Deficit)` (`≥ 75%`), `STRESSED (Moderate Deficit)` (`≥ 50%`), `CRITICAL (Severe Deficit)` (`> 0%`), and `UNSERVED (Drought Risk)` (`0%`).
- **NIA District 3 Demo Preset**: Loads 10 representative Central Luzon smallholder farms (`13,035.0 m³` combined demand) against an `8,500.0 m³` reservoir level to simulate moderate scarcity immediately.
- **CSV Persistence**: Saves and reloads farmer records, allocations, and assigned rotational days via `data/patubig_farmers.csv`.

---

## Console Operations

| Option | Operation | Description |
| :---: | --- | --- |
| `[1]` | **Register Farmer** | Add a farmer, barangay, farm size, crop code, and priority level |
| `[2]` | **Update Reservoir Level** | Set weekly available reservoir volume (`m³`) and recalculate canal limits |
| `[3]` | **Generate Rotational Schedule** | Choose `PRIORITY_BASED` or `SEQUENTIAL_FIFO` and optional proportional rationing |
| `[4]` | **View Crop Status** | Audit per-farm water deficit, fulfillment percentage, and status classification |
| `[5]` | **View All Registered Farmers** | Display the master farm registry and total cultivated hectarage |
| `[6]` | **Preload Sample Data** | Load the 10-farm NIA District 3 demo dataset |
| `[7]` | **File Storage** | Save current records to or load records from `data/patubig_farmers.csv` |
| `[0]` | **Exit Patubig** | Quit the console application |

---

## Getting Started

### Prerequisites

- **Java Development Kit (JDK)**: `JDK 17` or newer *(built and verified on OpenJDK `21`)*

### Running Locally

1. Clone the repository:
   ```bash
   git clone https://github.com/Airless-KV/patubig.git
   cd patubig
   ```
2. Run via the launcher script (compiles `src/` into `bin/` and builds `patubig.jar` if missing):
   ```bash
   ./run.sh
   ```
3. Or compile and run manually with `javac` / `java`:
   ```bash
   mkdir -p bin
   javac -d bin -sourcepath src src/com/patubig/Main.java
   java -cp bin com.patubig.Main
   ```

---

## Running Tests

Compile and run the standalone automated verification suite (6 test suites covering registration, calculations, reservoir updates, queue rotation, scarcity backlog, deficit tracking, and CSV I/O):

```bash
mkdir -p bin
javac -d bin -sourcepath src src/com/patubig/test/PatubigTest.java
java -cp bin com.patubig.test.PatubigTest
```

---

## Project Structure

```text
patubig/
├── LICENSE                                 # MIT License
├── README.md
├── run.sh                                  # Build-if-missing & launch script
├── data/
│   └── patubig_farmers.csv                 # CSV persistence file for farmer records
└── src/
    └── com/
        └── patubig/
            ├── Main.java                   # Application entry point
            ├── model/
            │   ├── CropType.java           # Crop benchmarks & drought profiles
            │   ├── Farmer.java             # Farmer domain model & deficit calculations
            │   ├── Reservoir.java          # Reservoir volume & daily canal limits
            │   ├── ScheduleEntry.java      # Single rotational turnout slot
            │   └── ScheduleResult.java     # Aggregate schedule metrics & unserved queue
            ├── service/
            │   ├── FarmerRepository.java   # In-memory registry, demo data & CSV I/O
            │   └── SchedulerService.java   # 7-day queue-based scheduling engine
            ├── ui/
            │   ├── ConsoleUtils.java       # ANSI formatting & validated terminal input
            │   └── PatubigCLI.java         # Interactive console dashboard & menu controller
            └── test/
                └── PatubigTest.java        # Automated 6-suite verification runner
```

---

## License

Licensed under the [MIT License](LICENSE).
