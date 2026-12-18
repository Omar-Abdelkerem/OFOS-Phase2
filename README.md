# Online Food Ordering System (OFOS) — Phase 2

**Course:** SW301 – Object-Oriented Analysis and Design (Zewail City, Fall 2026)  
**Team 112:** Omar Abdelkerem (202400344), Nehal Noaman (202401945), Yasmeen Ayman (202402432), Nourhan Samir (202301983)

A plain-Java, Swing-based implementation of the Online Food Ordering System following the Phase 1/2 SRS (FR-01 to FR-30, UC-01 to UC-29) and MVC separation (`model`, `controller`, `view`).

---

## Project Structure

```
OFOS/
  src/
    Main.java                 Entry point (loads seed data and opens LoginFrame)
    model/                    Domain classes, enums, PaymentMethod interface, Database
    controller/               Business logic, validation, role & ownership checks
    view/                     Java Swing desktop GUI (LoginFrame + role-based MainFrame)
  SmokeTest.java              Plain Java automated verification of all core flows (no JUnit)
  README.md                   Build/run instructions and seed accounts
  docs/
    Phase2_Report.pdf         Complete Phase 2 report with diagrams, mappings, and screenshots
    *.png                     Refined class diagrams (2), sequence diagrams (4), state diagrams (3)
```

---

## How to Compile and Run

Only a standard JDK (`javac` and `java`) is required. No Maven, Gradle, or external libraries are needed.

### Windows (PowerShell / Command Prompt)

From inside the `OFOS` folder:

```powershell
mkdir out
javac -d out src/model/*.java src/controller/*.java src/view/*.java src/Main.java
java -cp out Main
```

### Run the Automated Smoke Test

From inside the `OFOS` folder (after compiling `src/` into `out`):

```powershell
javac -cp out -d out SmokeTest.java
java -cp out SmokeTest
```

### Linux / macOS

```bash
mkdir -p out
javac -d out src/model/*.java src/controller/*.java src/view/*.java src/Main.java
java -cp out Main
```

---

## Seed Login Accounts

All accounts are created automatically in memory by `Database.loadSeedData()`:

| Role | Name | Email | Password | Notes |
|---|---|---|---|---|
| Administrator | System Admin | `admin@ofos.com` | `admin123` | Manages users, restaurant approvals, reports, activity log |
| Customer | Omar Ahmed | `customer@ofos.com` | `1234` | Has 1 default delivery address (`Home`) |
| Restaurant Staff | Marco Staff | `pizza@ofos.com` | `1234` | Manages **Pizza Corner** (`APPROVED`, 5 items — 1 unavailable) |
| Restaurant Staff | Karim Staff | `burger@ofos.com` | `1234` | Manages **Burger House** (`APPROVED`, 4 items) |
| Restaurant Staff | Kenji Staff | `pending@ofos.com` | `1234` | Manages **Sushi Zen** (`PENDING` — hidden until Admin approves) |
| Delivery Driver | Hassan Driver | `driver1@ofos.com` | `1234` | First active driver (auto-assigned when orders become Ready) |
| Delivery Driver | Tarek Driver | `driver2@ofos.com` | `1234` | Second active driver |

Guests can also click **Browse as Guest** on the login screen to search restaurants and view menus without an account.

---

## Quick Demo Walkthrough

1. **Guest / Customer:** Click *Browse as Guest* or log in as `customer@ofos.com / 1234`. Search restaurants, notice **Sushi Zen** is not listed yet and *Truffle Mushroom Pizza* is marked *Unavailable*.
2. **Cart & Order:** Add items from *Pizza Corner* to the cart, open the **Cart** tab, test **Simulated Card** with *Simulate Card Failure* ticked (order is refused), then place an order using **Cash on Delivery** (total = subtotal + 20.0 EGP).
3. **Restaurant Staff:** Log out and log in as `pizza@ofos.com / 1234`. Open **Incoming Orders**, click **Accept**, then **Mark Preparing**, then **Mark Ready for Pickup** (this automatically creates a `Delivery` and assigns `driver1`).
4. **Delivery Driver:** Log out and log in as `driver1@ofos.com / 1234`. Open **My Deliveries**, click **Mark Picked Up**, then **Mark Delivered** (the Cash on Delivery payment automatically becomes `PAID`).
5. **Review & Report:** Log back in as `customer@ofos.com / 1234`, check **Notifications**, view order timeline via **Track / Details**, submit a rating via **Submit Review**, or file an issue via **Report a Problem**.
6. **Administrator:** Log in as `admin@ofos.com / admin123`. Approve **Sushi Zen** under **Restaurants**, resolve reports under **Reports**, suspend/reactivate accounts under **Users**, and inspect the audit trail under **Activity**.
