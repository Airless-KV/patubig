# Patubig

A Java console application for agricultural water allocation and 7-day rotational irrigation scheduling, built for **Irrigators' Association (IA)** officers and **National Irrigation Administration (NIA)** district watermasters in the Philippines.

Instead of manual estimation during water shortages, it calculates crop-specific weekly demand (`area × crop water requirement`), orders lateral canal turnouts using an `ArrayList` and `Queue`, and applies priority-based or proportional rationing across smallholder farms.

---

## Key Features

- **Farmer Registry & Crop Benchmarks**:
  - Registers farms with auto-generated IDs (`F-001`, `F-002`, ...), barangay, land area (`0.1`–`50.0 ha`), crop code (`1`–`5`), and priority tier (`1` Normal, `2` High, `3` Urgent / Rescue).
  - Automatically computes weekly water demand using `Area (ha) × Crop Water Demand (m³/ha/week)`.
- **Reservoir & Canal Balancing**:
  - Tracks weekly reservoir supply (`0.0`–`1,000,000.0 m³`), computes daily canal discharge limits, and displays surplus/deficit alerts on the main status header.
- **7-Day Rotational Scheduling (`PRIORITY_BASED` & `SEQUENTIAL_FIFO`)**:
  - Distributes turnouts from `Day 1 (Monday - Lateral A)` through `Day 6 (Saturday - Tail-end Canal F)`, with `Day 7 (Sunday - Reserve & Maintenance Balancing)`.
  - **`PRIORITY_BASED`**: Ranks farmers by priority level descending, crop drought urgency (`Rice > Corn > Sugarcane > Vegetables > Root Crops`), current water deficit descending, and registration ID.
  - **`SEQUENTIAL_FIFO`**: Processes farmers strictly in registration order.
- **Scarcity Rationing & Backlog Queue**:
  - **Fair Proportional Rationing**: Scales allocations by `supply / totalDemand` so served farmers receive a proportional share.
  - **Full-Quota Sequential Cutoff**: Fills full quotas in queue order until reservoir water runs out, placing unserved farms into a deferred backlog queue (`unservedQueue`).
- **Crop Status & Deficit Auditing**:
  - Tracks `Water Deficit = max(0, Required - Allocated)` and classifies farms into `FULFILLED (Optimal)`, `ADEQUATE (Minor Deficit)`, `STRESSED (Moderate Deficit)`, `CRITICAL (Severe Deficit)`, or `UNSERVED (Drought Risk)`.
- **NIA District 3 Demo & CSV Persistence**:
  - Includes a 10-farm Central Luzon demo dataset (`13,035.0 m³` total demand against an `8,500.0 m³` reservoir level) and CSV save/load via `data/patubig_farmers.csv`.

---

## Requirements

- **Java Development Kit (JDK)**: `JDK 17` or newer *(built and tested on OpenJDK `21`)*

---

## Quick Start

### 1. Clone and Run

```bash
git clone https://github.com/Airless-KV/patubig.git
cd patubig
./run.sh
```

`run.sh` compiles `src/` into `bin/`, packages `patubig.jar` if it does not exist yet, and launches the application.

### 2. Compile and Run Manually

```bash
mkdir -p bin
javac -d bin -sourcepath src src/com/patubig/Main.java
java -cp bin com.patubig.Main
```

---

## Console Operations

| Option | Operation | Description |
|---|---|---|
| `[1]` | **Register Farmer** | Add farmer name, barangay, area (`ha`), crop type, and priority (`1`–`3`) |
| `[2]` | **Update Reservoir Level** | Set weekly available reservoir volume (`m³`) and recalculate canal limits |
| `[3]` | **Generate Rotational Schedule** | Run `PRIORITY_BASED` or `SEQUENTIAL_FIFO` with optional proportional rationing |
| `[4]` | **View Crop Status** | Display per-farm demand, allocation, water deficit, and status tier |
| `[5]` | **View All Registered Farmers** | Print the master farm registry and total cultivated hectarage |
| `[6]` | **Preload Sample Data** | Load the 10-farm NIA District 3 demo dataset |
| `[7]` | **File Storage** | Save current records to or load records from `data/patubig_farmers.csv` |
| `[0]` | **Exit Patubig** | Exit the console application |

---

## Crop Water Benchmarks

| Code | Crop Type | Weekly Demand (`m³/ha`) | Drought Vulnerability | Urgency Rank |
|---|---|---|---|---|
| `1` | **Rice** (*Palay*) | `850.0` | High (Puddling & standing water; highly sensitive) | `1` |
| `2` | **Corn** (*Mais*) | `450.0` | Moderate (Sensitive during flowering & grain fill) | `2` |
| `4` | **Sugarcane** (*Tubo*) | `550.0` | Moderate-High (Deep rooted; sustained moisture) | `3` |
| `3` | **Vegetables** (*Gulay — Eggplant, Tomato, Onion*) | `300.0` | Low-Moderate (Shallow rooted; frequent light irrigation) | `4` |
| `5` | **Root Crops** (*Kamote / Cassava*) | `250.0` | Low (Drought-tolerant; low water requirement) | `5` |

---

## Running Tests

```bash
mkdir -p bin
javac -d bin -sourcepath src src/com/patubig/test/PatubigTest.java
java -cp bin com.patubig.test.PatubigTest
```

Runs all 6 verification suites covering farmer registration, crop demand calculations, reservoir updates, rotational queue scheduling, scarcity backlog handling, status classifications, and CSV persistence.

---

## Project Structure

```text
patubig/
├── LICENSE
├── README.md
├── run.sh                                  # Build-if-missing and run script
├── data/
│   └── patubig_farmers.csv                 # CSV storage for farmer records
└── src/
    └── com/
        └── patubig/
            ├── Main.java                   # Application entry point
            ├── model/
            │   ├── CropType.java           # Crop benchmarks and drought profiles
            │   ├── Farmer.java             # Farmer domain model and deficit helpers
            │   ├── Reservoir.java          # Reservoir volume and daily canal limit
            │   ├── ScheduleEntry.java      # Rotational schedule entry
            │   └── ScheduleResult.java     # Schedule summary and unserved queue
            ├── service/
            │   ├── FarmerRepository.java   # In-memory registry, demo preset, and CSV I/O
            │   └── SchedulerService.java   # 7-day queue-based rotational scheduler
            ├── ui/
            │   ├── ConsoleUtils.java       # ANSI formatting and terminal input validation
            │   └── PatubigCLI.java         # Interactive menu and status tables
            └── test/
                └── PatubigTest.java        # Automated 6-suite verification runner
```

---

## License

Licensed under the [MIT License](LICENSE).
