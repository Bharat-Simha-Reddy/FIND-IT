# FindIt – Lost & Found Management System

A lightweight, console-based **Lost & Found Management System** built in **Java (JDK 17+)** using Object-Oriented Programming (OOP) principles and standard Java File Handling APIs. FindIt helps campuses, hostels, libraries, and offices report, search, match, and resolve misplaced items without requiring an external database server or third-party dependencies.

---

## Key Features

- **Report Lost & Found Items:** Log `LOST` and `FOUND` items with standardized metadata (name, category, description, location, ISO date, and contact details) and auto-generated 8-character uppercase IDs (`ITM-XXXXXXXX`).
- **View All Items:** Display all persisted records along with their live status (`OPEN` or `CLAIMED`).
- **Multi-Field Search:** Case-insensitive search across Item ID, Name, Category, Description, and Location.
- **Token-Based Match Finder:** Automatically compares `OPEN` lost items against `OPEN` found items using a weighted scoring engine (0–4 points) that supports exact, substring, and 3+ letter word-token matching while preventing false positives.
- **Controlled Claim Lifecycle:**
  - Submit ownership claims (`CLM-XXXXXXXX`) exclusively against `OPEN` found items.
  - Prevents duplicate pending claims from the same claimant for the same item.
  - Approve (`A`) or reject (`R`) pending claims—automatically marking approved items as `CLAIMED` and auto-rejecting competing pending claims.
- **Defensive Data Handling:** Enforces mandatory non-empty inputs, validates `YYYY-MM-DD` dates via `java.time.LocalDate`, sanitizes `|` characters to `/` to protect pipe-delimited files, and uses explicit `UTF-8` encoding with `try-with-resources`.

---

## Project Structure

```text
FindIt_Java/
├── Main.java              # Console UI, interactive menu loop (Options 0–8), and input/date validation
├── FindItService.java     # Core business logic: UUID generation, search, matching engine, and claim rules
├── FileHandler.java       # Auto-initializes data/ directory and handles UTF-8 buffered read/append/rewrite
├── Item.java              # Immutable domain model for LOST/FOUND items with 9 & 10-column parsing
├── Claim.java             # Immutable domain model for ownership claims (PENDING / APPROVED / REJECTED)
└── data/                  # Automatically generated on first run
    ├── lost_items.txt     # Pipe-delimited UTF-8 log of LOST items
    ├── found_items.txt    # Pipe-delimited UTF-8 log of FOUND items
    └── claims.txt         # Pipe-delimited UTF-8 log of ownership claims
```

---

## Prerequisites

- **Java Development Kit (JDK):** Version **17 or higher** (JDK 21 LTS recommended).
- **External Libraries:** None (100% Java Standard Library).

Verify your Java installation in a terminal:
```bash
java -version
javac -version
```

---

## How to Compile and Run

### Option 1: Command Line / Terminal

1. Open a terminal and navigate to the `FindIt_Java` project directory:
   ```bash
   cd path/to/FindIt_Java
   ```
2. Compile all five Java source files together:
   ```bash
   javac Main.java Item.java Claim.java FileHandler.java FindItService.java
   ```
3. Run the application:
   ```bash
   java Main
   ```

> **Note:** Always run `java Main` from the same root folder (`FindIt_Java`) so `FileHandler` reads and updates the same `data/` directory across runs.

### Option 2: Running in an IDE (IntelliJ IDEA / VS Code / Eclipse)

- **IntelliJ IDEA:** Create a new **Java** project (JDK 17+), place all five `.java` files inside `src/`, open `Main.java`, and click **Run**.
- **Visual Studio Code:** Install the *Extension Pack for Java*, open the `FindIt_Java` folder, open `Main.java`, and click **Run** above `main()`.
- **Eclipse IDE:** Create a new **Java Project**, copy the five `.java` files into `src/`, right-click `Main.java`, and select **Run As → Java Application**.

---

## Console Menu Options

| Option | Action | Description |
| :--- | :--- | :--- |
| `1` | **Report Lost Item** | Record a misplaced item (`OPEN`) in `data/lost_items.txt` |
| `2` | **Report Found Item** | Record a recovered item (`OPEN`) in `data/found_items.txt` |
| `3` | **View All Items** | Display all `LOST` and `FOUND` records with their current status |
| `4` | **Search Items** | Search items by ID, name, category, description, or location |
| `5` | **Find Possible Matches** | Suggest probable `LOST`–`FOUND` pairs with a match score $\ge 2/4$ |
| `6` | **Submit Claim** | Submit an ownership claim (`PENDING`) for an `OPEN` found item |
| `7` | **View Claims** | List all submitted claims and their approval status |
| `8` | **Update Claim Status** | Approve (`A`) or Reject (`R`) a pending claim |
| `0` | **Exit** | Close resources and exit the application |

---

## Data Storage Format

Records are stored in pipe-delimited (`|`) UTF-8 text files inside `data/`:

- **`lost_items.txt` / `found_items.txt`:**
  ```text
  id|type|name|category|description|location|date|contactName|contact|status
  ```
- **`claims.txt`:**
  ```text
  id|itemId|claimantName|reason|status
  ```

---

## Project Team — Batch 3

**Department of Computer Science & Engineering**  
**Vasireddy Venkatadri International Technological University (VVITU)**  
*Course: Object Oriented Programming in Java (II Year B.Tech – I Semester)*

| Roll Number | Student Name |
| :--- | :--- |
| `2025DCSBT10440` | Kamjula Bharat Simha Reddy |
| `2025DCSBT10483` | Kolluri Mokshagna |
| `2025DCSBT10432` | Kakunuri Yeswant Maruthi |
| `2025DCSBT10426` | Kakani Akshith |
| `2025DCSBT10470` | Karri Anish |

**Under the Guidance of:** Associate Professor K. Mohan Krishna

---

## Disclaimer

This is a console-based Activity Based Learning (ABL) prototype that stores records in local plain-text files. The matching engine suggests probable matches based on text similarity and does not replace physical verification of ownership. Use sample contact details during demonstrations.