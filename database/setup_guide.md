# ShelfSpace — Database Setup Guide

This guide explains how to configure and initialize the MySQL database for **ShelfSpace**.

---

## 1. Prerequisites
- **MySQL 8.0 or higher** installed and running on port 3306 (default).
- Administrative access to MySQL (`root` or an authorized user).

---

## 2. Fast Setup via MySQL CLI

Run the following commands using the MySQL command-line client or PowerShell:

```bash
# 1. Connect to MySQL as root
mysql -u root -p

# 2. In the MySQL prompt, run the schema file:
SOURCE C:/Users/Miru/.gemini/antigravity/scratch/shelfspace/database/schema.sql;

# 3. Optionally populate sample demonstration data:
SOURCE C:/Users/Miru/.gemini/antigravity/scratch/shelfspace/database/migrations/V2__seed_sample_data.sql;
```

---

## 3. Dedicated Database User Setup (Recommended)

To adhere to the principle of least privilege, create a dedicated user for ShelfSpace:

```sql
CREATE DATABASE IF NOT EXISTS shelfspace_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER IF NOT EXISTS 'shelfspace_user'@'localhost' IDENTIFIED BY 'StrongPassword123!';
GRANT ALL PRIVILEGES ON shelfspace_db.* TO 'shelfspace_user'@'localhost';
FLUSH PRIVILEGES;
```

---

## 4. Configuring Application Connection

ShelfSpace supports two credential loading strategies:

### Option A: Local Properties File
Create `shelfspace.properties` in your project root or user home directory:

```properties
db.type=mysql
db.host=localhost
db.port=3306
db.name=shelfspace_db
db.user=shelfspace_user
db.password=StrongPassword123!
db.pool.maxSize=10
db.pool.minIdle=2
```

### Option B: Environment Variables
Export environment variables before running ShelfSpace:
- `SHELFSPACE_DB_TYPE=mysql`
- `SHELFSPACE_DB_HOST=localhost`
- `SHELFSPACE_DB_PORT=3306`
- `SHELFSPACE_DB_NAME=shelfspace_db`
- `SHELFSPACE_DB_USER=shelfspace_user`
- `SHELFSPACE_DB_PASSWORD=StrongPassword123!`

---

## 5. Standalone / Demo Fallback Mode

If no MySQL instance is available, ShelfSpace gracefully falls back to an embedded in-memory **H2 database engine** with automatic schema initialization and sample seed data. This enables immediate testing, demonstrations, and offline presentations without installing external software.
