# Chandigarh Parking Booking System

**Course:** Programming in Java (`25CSE0202`) — B.Tech 2nd Year (CSW Core)  
**Stack:** Java Swing (UI) • Core Java (Backend) • JDBC (`mysql-connector-j-26.10.0.jar`) • MySQL (`parking_db`) • Apache NetBeans IDE  

---

## 1. Problem Statement
Drivers visiting major commercial, transit, and leisure hubs in **Chandigarh** (such as Sector 17 Plaza, Sector 22 Market, ISBT Sector 43, Elante Mall, and Sector 26 Grain Market) lack visibility into parking spot availability before arriving. This desktop application manages sector-wise limited parking capacity with date/time reservation, tariff calculation, digital parking pass generation, booking cancellation, and automatic spot restoration.

---

## 2. Features & Objectives
- **Sector-Wise Limited Capacity:** Tracks `total_spots` and `available_spots` across 8 Chandigarh locations (`225` total seeded spots), displaying a live capacity summary (`Sectors`, `Total Capacity`, `Free`, `Occupied`) and color-coded statuses (Green / Amber / Red).
- **Date, Time & Mobile Validation:** Enforces 10-digit phone numbers, regex email checks, future/today booking dates via Swing `JSpinner`, and `endTime > startTime`.
- **Tariff Calculator & Parking Ticket:** Dynamically calculates parking fees (`Two Wheeler: Rs. 20/hr`, `Four Wheeler: Rs. 40/hr`, `Heavy Vehicle: Rs. 80/hr`) before confirmation and generates a formatted **Parking Pass** receipt both on booking and via **View Parking Ticket**.
- **Atomic Concurrency & Overlap Protection:** Inside a JDBC transaction (`setAutoCommit(false)` → `commit()` / `rollback()`), `BookingDAO` locks the location row (`FOR UPDATE`), prevents overlapping bookings for the same vehicle on the same date, and assigns the lowest free spot number using a `HashSet<Integer>`.
- **Live Sync & Cancellation Recovery:** Cancelling an `Active` booking restores `+1` spot (`LEAST(total_spots, available_spots + 1)`) and refreshes all UI tabs immediately.

---

## 3. 3-Tier Architecture & File Structure

```
ParkingBookingSystem/
├── database_setup.sql               # Plain SQL schema + 8 Chandigarh hubs + demo users & bookings
├── lib/
│   └── mysql-connector-j-26.10.0.jar
└── src/parkingsystem/
    ├── DBConnection.java            # Singleton JDBC 4.0+ connection helper
    ├── User.java                    # Model POJO (users table)
    ├── Location.java                # Model POJO (locations table)
    ├── Booking.java                 # Model POJO (bookings table + display fields)
    ├── UserDAO.java                 # Plain PreparedStatement CRUD (register, login)
    ├── LocationDAO.java             # Plain Statement read (getAllLocations)
    ├── BookingDAO.java              # Transactional SQL (overlap check, HashSet spot allocation, filter, cancel)
    ├── LoginFrame.java              # UI 1: Entry point & login screen
    ├── RegisterFrame.java           # UI 2: Registration with email, password & 10-digit phone validation
    └── MainFrame.java               # UI 3: 3-Tab Workspace (Book Spot | Locations | My Bookings & Pass)
```

---

## 4. Setup & Run Instructions

### Step 1: MySQL Database (`parking_db`)
Ensure MySQL Server is running on `localhost:3306` with `parking_db` loaded from [`database_setup.sql`](database_setup.sql). *(No schema changes are required if `parking_db` is already set up.)*

### Step 2: Build & Run in Apache NetBeans
1. Right-click **`ParkingBookingSystem`** → **Clean and Build**.
2. Press **F6** (or run `parkingsystem.LoginFrame`).

### Optional: Run from Terminal
```bash
java -cp "build/classes:lib/mysql-connector-j-26.10.0.jar" parkingsystem.LoginFrame
```

---

## 5. Demo Account & Quick Walkthrough
- **Demo Login:** `satwik@chd.in` / Password: `1234`
- **Test Flow:**
  1. Check live sector counts & summary bar in **Tab 2 (`Chandigarh Locations`)**.
  2. In **Tab 1 (`Book a Spot`)**, select a location, date, time, and vehicle type to watch **Estimated Fee** update live; confirm to receive the **Parking Ticket** popup.
  3. Try booking the same vehicle for an overlapping slot or booking a `FULL` (`0` free) location to verify validation guards.
  4. In **Tab 3 (`My Bookings`)**, filter by date/location, click **View Parking Ticket**, or click **Cancel Selected Booking** to restore `+1` spot across all tabs.

---

## 6. Future Scope
1. **Per-Date / Time-Slot Capacity Pool:** Compute free spots per date & overlapping time intervals rather than a single location-level counter.
2. **Password Hashing & Admin Role:** Hash user passwords with BCrypt/SHA-256 and add a role-based Admin panel to manage Chandigarh locations.
