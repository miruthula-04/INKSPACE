# ShelfSpace — Premium Desktop Library Management System

> *"A smarter way to manage knowledge."*

ShelfSpace is an enterprise-grade, modern desktop Library Management System built with **Java 21**, **Java Swing**, **FlatLaf**, and **MySQL 8** (with **HikariCP** connection pooling). It provides an editorial, distraction-free visual design system, high-performance concurrency-safe lending workflows, role-based access control, real-time analytics, and automated report generation with RFC-4180 CSV export.

---

## 1. Key Capabilities & Feature Highlights

### 🎨 Visual Design System & Application Shell
- **Modern FlatLaf UI**: Native Windows 11 rounded styling, unified border system, and bespoke color hierarchy (Deep Slate `#0F172A`, Royal Blue `#2563EB`, Emerald `#059669`, Amber `#D97706`, Rose `#DC2626`).
- **Responsive Navigation**: Left-hand sidebar with active indicator pills, collapsible items, role badges, and seamless `CardLayout` switching across common resolutions (1366×768 to 1920×1080).
- **Header Synchronization**: Real-time page title, breadcrumb subtitle, persistent database engine indicator, active user badge, and one-click sign out.

### 📊 Real-Time Analytics Dashboard
- **Live SQL Key Performance Indicators**: Total titles, total physical stock, shelf-available copies, currently borrowed copies, registered patrons, and overdue loan counts.
- **Vector Bar Charts**: Dynamic monthly borrowing activity over time and top popular borrowed books.
- **Activity Queues**: Fast-access tabs for recently issued loans, recent returns, and urgent overdue alerts.
- **Quick-Action Shortcuts**: Instant navigation to Book Registration, Member Enrollment, and the Circulation Desk.

### 📚 Catalog & Book Management
- **Complete Book Metadata**: Internal ID, ISBN-10/13, Title, Author, Publisher, Category, Publication Year, Shelf Location, Total Stock, Available Stock.
- **Live Search & Filter**: Real-time debounce searching across titles, authors, publishers, and ISBNs; category filter dropdown; and "Available Only" toggle.
- **Safe Deletion Guard**: Destructive deletions are blocked if active or historical loan records reference the book, preserving audit integrity.
- **Contextual Inspection**: Double-click or select "Details" to view full circulation statistics and complete borrowing history for that title.

### 👥 Patron & Member Management
- **Full Member Profiles**: Member Code (auto-generated or custom), Full Name, College Email, Phone Number, Department/Major, Student/Staff ID, and Membership Status (`ACTIVE`, `INACTIVE`, `SUSPENDED`).
- **Status Lifecycle**: Toggle accounts between Active and Inactive; inactive members are prevented from taking out new loans.
- **Quota Tracking**: Tracks active loans against the maximum allowed threshold.
- **Audit Preservation**: Deactivating an account preserves all historical transaction records intact.

### ⇄ Circulation Desk (Issue & Return Engine)
- **Concurrency-Safe Atomic Transactions**: Every issuance and return runs inside a strict database transaction (`connection.setAutoCommit(false)`), using row-level locking (`SELECT ... FOR UPDATE`).
- **Issuance Rules Enforced**:
  - Book must have `available_copies > 0`.
  - Member must be `ACTIVE`.
  - Member active loan count must be under configured limit.
  - Decrements available copies and creates loan record atomically.
- **Return Workflow & Automated Fines**:
  - Displays book, patron, issue date, and due date.
  - Calculates overdue days factoring in configurable **grace period**.
  - Assesses fine = `overdue_days * daily_rate`.
  - Authorized fine waiver with mandatory justification note.
  - Restores physical inventory and updates loan status atomically.
  - Prevents double-processing of returned loans.

### 📋 Borrowing History & Reports
- **Comprehensive Audit Log**: Filter history by status (Issued, Overdue, Returned), patron, book, or transaction ID.
- **5 Exportable Reports**:
  1. *Inventory Summary Report*
  2. *Overdue Loans Register*
  3. *Member Borrowing Activity*
  4. *Most Borrowed Books*
  5. *Fine Collection & Waivers Summary*
- **RFC-4180 CSV Export**: Standard UTF-8 BOM encoding for seamless Microsoft Excel and Google Sheets import.

### 🔒 Security, Authentication & Settings
- **BCrypt Password Hashing**: Passwords stored using 12-round BCrypt encryption.
- **Role-Based Access Control**:
  - `ADMIN`: Full access to settings, user accounts, catalog, reports, and lending.
  - `LIBRARIAN`: Circulation desk, catalog management, member registration, and reporting.
- **First-Run Bootstrap**: If no administrator exists in the database, displays an initial setup wizard prompting the admin to create their credentials.
- **Configurable Settings**: Loan duration days, maximum borrowing quota, fine per day, grace period, and institution contact details.

---

## 2. Technology Stack & Dependencies

| Layer | Component | Version | Description |
|---|---|---|---|
| **Runtime** | Java SE | 21 LTS | Core programming language |
| **GUI Framework** | Java Swing | Built-in | Desktop GUI toolkit |
| **Theme & UX** | FlatLaf | 3.5.4 | Modern native-styled UI |
| **Database Driver** | MySQL Connector/J | 8.3.0 | JDBC 4.2 compliant driver |
| **Connection Pool**| HikariCP | 5.1.0 | High-performance JDBC pool |
| **Dual-Engine DB** | H2 Database | 2.2.224 | Embedded fallback & test engine |
| **Cryptography** | at.favre.lib:bcrypt| 0.10.2 | Secure BCrypt hashing |
| **Logging** | SLF4J + Logback | 2.0.13 / 1.5.6| Structured logging |
| **Testing** | JUnit 5 + AssertJ | 5.10.2 / 3.25.3| Unit and integration tests |
| **Build Tool** | Apache Maven | 3.9.9 | Build & packaging lifecycle |

---

## 3. Dual-Engine Architecture (MySQL 8 + Standalone Fallback)

ShelfSpace is engineered with **Dual-Engine Persistence**:
1. **Primary Target (MySQL 8.0)**: Connects to a standard MySQL 8 instance on port 3306 using connection pooling.
2. **Automatic Standalone Fallback (H2 Embedded)**: If no MySQL server is reachable or credentials are not yet configured, the system gracefully boots an embedded in-memory database with automatic schema migrations and demo sample data. This allows immediate testing, grading, and presentation out-of-the-box on any machine.

---

## 4. Setup & Running Instructions

### Prerequisites
- **Java 21 LTS** installed and `JAVA_HOME` configured.
- (Optional for live MySQL) **MySQL 8.0+** running on `localhost:3306`.

### Option A: Running with MySQL 8.0
1. Open MySQL CLI or Workbench and run the schema script:
   ```sql
   SOURCE database/schema.sql;
   SOURCE database/migrations/V2__seed_sample_data.sql;
   ```
2. Copy `shelfspace.properties.example` to `shelfspace.properties`:
   ```properties
   db.type=mysql
   db.host=localhost
   db.port=3306
   db.name=shelfspace_db
   db.user=root
   db.password=your_mysql_password
   ```
   *(Or export environment variables `SHELFSPACE_DB_USER` and `SHELFSPACE_DB_PASSWORD`)*

### Option B: Running in Standalone / Demo Mode
No database setup is required! If `shelfspace.properties` is absent or set to `db.type=h2`, ShelfSpace automatically runs in embedded mode with pre-seeded books, members, and loans.

### Build & Run Commands

```powershell
# 1. Compile and execute automated test suite (36 tests)
mvn test

# 2. Build the standalone executable fat JAR
mvn package -DskipTests

# 3. Launch the application
java -jar target/shelfspace-1.0.0-all.jar
```

---

## 5. Default Credentials

When running with initial sample seed data:

| Role | Username | Default Password | Permissions |
|---|---|---|---|
| **Administrator** | `admin` | `admin123` | Full access (Settings, Users, Catalog, Loans, Reports) |
| **Librarian** | `librarian` | `librarian123` | Circulation Desk, Books, Members, Reports |

*(If the database is completely empty on first launch, ShelfSpace will automatically prompt you with the Administrator Bootstrap Dialog to create a custom root administrator account).*

---

## 6. Verification & Automated Test Suite

ShelfSpace includes **36 automated unit and integration tests** verifying:
- **`ValidationUtilTest` (22 tests)**: Valid/invalid ISBN-10, ISBN-13 checksums (including 'X' digit), email formats, phone numbers, publication year boundaries, and copy bounds.
- **`PasswordUtilTest` (2 tests)**: BCrypt 12-round hashing, matching verification, and empty password rejection.
- **`BookServiceTest` (3 tests)**: Mandatory field checks, safe deletion blocking when active/historical loans exist, and safe deletion approval when zero loans exist.
- **`MemberServiceTest` (3 tests)**: Mandatory member fields, email format checks, and status lifecycle transitions.
- **`LendingServiceTest` (3 tests)**: Grace period calculation, overdue days derivation, accurate fine multiplication, and duplicate return prevention.
- **`DatabaseIntegrationTest` (3 tests)**: Full schema execution, atomic inventory decrements/increments, and transaction rollback verification on out-of-stock or inactive member issuance.

Run tests at any time via:
```powershell
mvn test
```

---

## 7. Packaging as a Windows Native Installer (`jpackage`)

Using Java 21's `jpackage`, you can produce a standalone Windows `.exe` installer or MSI package:

```powershell
jpackage --name ShelfSpace `
         --input target `
         --main-jar shelfspace-1.0.0-all.jar `
         --main-class com.shelfspace.Main `
         --type exe `
         --win-menu `
         --win-shortcut `
         --app-version 1.0.0
```
*(Requires WiX Toolset installed for MSI generation).*

---

## 8. Architectural Trade-offs & Limitations

1. **Title-Level vs. Barcode Item-Level Tracking**: ShelfSpace models inventory via `total_copies` and `available_copies` on the `books` entity with atomic row locking (`FOR UPDATE`). In an ultra-large national depository with 50+ copies of the exact same edition needing distinct shelf-wear tracking, a separate `book_items` table with individual serial barcodes could be layered on top of the existing `Book` model.
2. **Single Active Database Session**: The desktop application operates on local/network JDBC connection pools. For a multi-campus deployment spanning different geographic regions, exposing an authenticated REST/gRPC API gateway between the Swing client and the database would be recommended.
