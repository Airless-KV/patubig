# Patubig

[![Java](https://img.shields.io/badge/Java-17%2B%20(JDK%2021)-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)](https://openjdk.org/)
[![Console CLI](https://img.shields.io/badge/Interface-Console%20CLI-1F2937?style=for-the-badge&logo=gnubash&logoColor=white)](#console-operations)
[![Storage: CSV](https://img.shields.io/badge/Storage-CSV-239120?style=for-the-badge)](#project-structure)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg?style=for-the-badge)](LICENSE)

Agricultural water allocation and 7-day rotational irrigation scheduler built with **Java** (`JDK 17+`), **ANSI Console UI**, and **CSV** persistence for **Irrigators' Associations (IAs)** and **National Irrigation Administration (NIA)** district watermasters in the Philippines.

Replaces manual estimation during water shortages by calculating crop-specific weekly water demand (`area × crop demand`), organizing lateral canal turnouts with `ArrayList` and `Queue`, and applying priority-based or proportional rationing across smallholder farms.

---

## Key Features

- **Farmer Registry & Crop Benchmarks**:
  - Registers farms with auto-generated IDs (`F-001`, `F-002`, ...), barangay, land area (`0.1`–`50.0 ha`), crop code (`1`–`5`), and priority tier (`1` Normal, `2` High, `3` Urgent / Rescue).
  - Computes weekly crop demand automatically via `Area (ha) × Crop Water Demand (m³/ha/week)`.
- **Reservoir & Canal Balancing**:
  - Tracks weekly reservoir supply (`0.0`–`1,000,000.0 m³`), computes daily canal discharge limits, and displays surplus or deficit alerts on the live status panel.
- **7-Day Rotational Scheduling (`PRIORITY_BASED` & `SEQUENTIAL_FIFO`)**:
  - Distributes turnouts from `Day 1 (Monday - Lateral A)` through `Day 6 (Saturday - Tail-end Canal F)`, with `Day 7 (Sunday - Reserve & Maintenance Balancing)`.
  - **`PRIORITY_BASED`**: Ranks farmers by priority level descending, crop drought urgency (`Rice > Corn > Sugarcane > Vegetables > Root Crops`), current water deficit descending, and registration ID.
  - **`SEQUENTIAL_FIFO`**: Processes farmers strictly in registration order.
- **Scarcity Rationing & Backlog Queue**:
  - **Fair Proportional Rationing**: Scales allocations by `supply / totalDemand` so served farmers receive a proportional survival share.
  - **Full-Quota Sequential Cutoff**: Fills full quotas in queue order until reservoir supply runs out, moving unserved farms into a deferred backlog queue (`unservedQueue`).
- **Crop Status & Deficit Auditing**:
  - Tracks `Water Deficit = max(0, Required - Allocated)` and classifies farms into `FULFILLED (Optimal)`, `ADEQUATE (Minor Deficit)`, `STRESSED (Moderate Deficit)`, `CRITICAL (Severe Deficit)`, or `UNSERVED (Drought Risk)`.
- **NIA District 3 Demo & CSV Persistence**:
  - Preloads a 10-farm Central Luzon demo dataset (`13,035.0 m³` combined demand against an `8,500.0 m³` reservoir level) and persists records via `data/patubig_farmers.csv`.

---

## Project Structure

```text
patubig/
├── LICENSE                                 # MIT License
├── README.md                               # Project documentation and usage guide
├── run.sh                                  # Build-if-missing and launch script
├── data/
│   └── patubig_farmers.csv                 # CSV storage for registered farmer records
└── src/
    └── com/
        └── patubig/
            ├── Main.java                   # Application entry point
            ├── model/
            │   ├── CropType.java           # Crop benchmarks and drought profiles
            │   ├── Farmer.java             # Farmer domain model and deficit helpers
            │   ├── Reservoir.java          # Reservoir volume and daily canal limit
            │   ├── ScheduleEntry.java      # Rotational schedule slot entry
            │   └── ScheduleResult.java     # Schedule summary and unserved queue
            ├── service/
            │   ├── FarmerRepository.java   # In-memory registry, demo preset, and CSV I/O
            │   └── SchedulerService.java   # 7-day queue-based rotational scheduler
            ├── ui/
            │   ├── ConsoleUtils.java       # ANSI formatting and validated terminal input
            │   └── PatubigCLI.java         # Interactive menu and status tables
            └── test/
                └── PatubigTest.java        # Automated 6-suite verification runner
```

---

## Requirements

- **Java Development Kit (JDK)**: `JDK 17` or newer *(built and tested on OpenJDK `21`)*

---

## Running Locally

### 1. Clone and Run with `./run.sh`

```bash
git clone https://github.com/Airless-KV/patubig.git
cd patubig
./run.sh
```

`run.sh` compiles `src/` into `bin/`, builds `patubig.jar` if missing, and launches the console app.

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

## Academic Background & Documentation

**Patubig** was developed as an academic activity for **CMSC 203 (Activity 9)** at **Laguna State Polytechnic University (LSPU) — College of Computer Studies (BS Computer Science)**, where the group was tasked with creating a **Java console application** that helps farmers and demonstrates the four pillars of **Object-Oriented Programming** (Encapsulation, Inheritance, Polymorphism, and Abstraction).

### Group Members (Proponents)

- **Cyrille del Mundo**
- **James Sumugat**
- **Jona K. Lugod**
- **Ken Darell Coronado**
- **Kristel Alyssa Ramos**
- **Robin Velasco**
- **Sebastian Kahrd D. Viriña**

### 🔗 Documentation

[![Activity 9 Documentation](https://img.shields.io/badge/ACTIVITY_9_DOCUMENTATION-4285F4?style=for-the-badge&logo=googledocs&logoColor=white)](https://drive.google.com/file/d/1dJZJ3Wxzpeikw-5Cs-aMwwrLou-yh-SK/view?usp=drivesdk)
[![Patubig Presentation](https://img.shields.io/badge/PATUBIG_PRESENTATION-EA4335?style=for-the-badge&logo=googleslides&logoColor=white)](https://drive.google.com/file/d/16btbUQLIpB-8qQ_giuz0tzfF5nHKFOMS/view?usp=drivesdk)

---

## License

Licensed under the [MIT License](LICENSE).
