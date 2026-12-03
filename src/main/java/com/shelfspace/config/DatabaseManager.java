package com.shelfspace.config;

import com.shelfspace.util.PasswordUtil;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseManager implements AutoCloseable {
    private static final Logger logger = LoggerFactory.getLogger(DatabaseManager.class);
    private static DatabaseManager instance;

    private HikariDataSource dataSource;
    private boolean isFallbackH2Active = false;
    private String activeEngineName = "MySQL";

    private DatabaseManager() {
        initializeDataSource();
    }

    public static synchronized DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }

    public synchronized void initializeDataSource() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
        }

        AppConfig config = AppConfig.getInstance();
        boolean primaryConnected = false;

        // Try primary configured database
        try {
            logger.info("Connecting to primary database: {} ({}:{})", config.getDbType(), config.getDbHost(), config.getDbPort());
            this.dataSource = createHikariDataSource(config.getJdbcUrl(), config.getDriverClassName(),
                    config.getDbUser(), config.getDbPassword(), config.getPoolMaxSize(), config.getPoolMinIdle());
            
            // Validate connection
            try (Connection conn = dataSource.getConnection()) {
                activeEngineName = config.isH2() ? "H2 Embedded" : "MySQL 8.0 (" + config.getDbHost() + ")";
                primaryConnected = true;
                isFallbackH2Active = config.isH2();
                logger.info("Successfully established connection pool to {}", activeEngineName);
            }
        } catch (Exception ex) {
            logger.warn("Could not connect to configured database [{}]: {}", config.getJdbcUrl(), ex.getMessage());
            if (dataSource != null && !dataSource.isClosed()) {
                dataSource.close();
            }
            dataSource = null;
        }

        // Automatic fallback to embedded H2 if primary failed and allowed
        if (!primaryConnected && config.isFallbackToH2Allowed()) {
            logger.warn("Engaging Dual-Engine Fallback: Initializing local embedded H2 database engine...");
            try {
                String h2Url = "jdbc:h2:mem:shelfspace_demo;DB_CLOSE_DELAY=-1;MODE=MySQL;DATABASE_TO_UPPER=false";
                String h2Driver = "org.h2.Driver";
                this.dataSource = createHikariDataSource(h2Url, h2Driver, "sa", "", 5, 2);
                try (Connection conn = dataSource.getConnection()) {
                    isFallbackH2Active = true;
                    activeEngineName = "H2 Embedded (Demo Fallback)";
                    logger.info("Fallback connection pool active: {}", activeEngineName);
                }
            } catch (Exception e) {
                logger.error("Failed to initialize even fallback H2 database!", e);
                throw new RuntimeException("Database initialization completely failed", e);
            }
        } else if (!primaryConnected) {
            throw new RuntimeException("Could not connect to database and fallback is disabled.");
        }

        // Run migrations & initial seed check
        runDatabaseMigrations();
    }

    private HikariDataSource createHikariDataSource(String jdbcUrl, String driverClassName,
                                                   String username, String password,
                                                   int maxPool, int minIdle) {
        HikariConfig hikariConfig = new HikariConfig();
        hikariConfig.setJdbcUrl(jdbcUrl);
        hikariConfig.setDriverClassName(driverClassName);
        hikariConfig.setUsername(username);
        hikariConfig.setPassword(password);
        hikariConfig.setMaximumPoolSize(maxPool);
        hikariConfig.setMinimumIdle(minIdle);
        hikariConfig.setConnectionTimeout(8000);
        hikariConfig.setIdleTimeout(300000);
        hikariConfig.setMaxLifetime(600000);
        hikariConfig.setPoolName("ShelfSpacePool");

        if (jdbcUrl.contains("mysql")) {
            hikariConfig.addDataSourceProperty("cachePrepStmts", "true");
            hikariConfig.addDataSourceProperty("prepStmtCacheSize", "250");
            hikariConfig.addDataSourceProperty("prepStmtCacheSqlLimit", "2048");
        }

        return new HikariDataSource(hikariConfig);
    }

    public Connection getConnection() throws SQLException {
        if (dataSource == null || dataSource.isClosed()) {
            throw new SQLException("Data source is closed or uninitialized");
        }
        return dataSource.getConnection();
    }

    public synchronized void runDatabaseMigrations() {
        logger.info("Checking database schema and executing migrations...");
        try (Connection conn = getConnection()) {
            boolean tablesExist = checkTableExists(conn, "books");

            if (!tablesExist) {
                logger.info("Initializing schema from V1__initial_schema.sql...");
                executeSqlScript(conn, "/database/migrations/V1__initial_schema.sql");
            }

            // Check if default admin user exists
            ensureAdminUserExists(conn);

            // If books table has 0 rows, populate initial seed data
            if (isTableEmpty(conn, "books")) {
                logger.info("Empty book repository detected. Seeding sample dataset from V2...");
                executeSqlScript(conn, "/database/migrations/V2__seed_sample_data.sql");
            }
        } catch (Exception e) {
            logger.error("Database migration/seed error: {}", e.getMessage(), e);
        }
    }

    private boolean checkTableExists(Connection conn, String tableName) {
        try {
            DatabaseMetaData meta = conn.getMetaData();
            try (ResultSet rs = meta.getTables(null, null, tableName.toLowerCase(), null)) {
                if (rs.next()) return true;
            }
            try (ResultSet rs = meta.getTables(null, null, tableName.toUpperCase(), null)) {
                if (rs.next()) return true;
            }
        } catch (SQLException ignored) {}
        return false;
    }

    private boolean isTableEmpty(Connection conn, String tableName) {
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM " + tableName)) {
            if (rs.next()) {
                return rs.getInt(1) == 0;
            }
        } catch (SQLException ignored) {}
        return true;
    }

    private void ensureAdminUserExists(Connection conn) {
        String query = "SELECT COUNT(*) FROM users WHERE role = 'ADMIN'";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            if (rs.next() && rs.getInt(1) == 0) {
                logger.info("No Administrator account found. Seeding initial bootstrap admin...");
                String insertAdmin = "INSERT INTO users (username, password_hash, full_name, email, role, is_active) " +
                        "VALUES (?, ?, ?, ?, 'ADMIN', TRUE)";
                try (PreparedStatement ps = conn.prepareStatement(insertAdmin)) {
                    ps.setString(1, "admin");
                    ps.setString(2, PasswordUtil.hashPassword("admin123"));
                    ps.setString(3, "System Administrator");
                    ps.setString(4, "admin@shelfspace.library");
                    ps.executeUpdate();
                    logger.info("Default administrator seeded: username 'admin'");
                }

                String insertLibrarian = "INSERT INTO users (username, password_hash, full_name, email, role, is_active) " +
                        "VALUES (?, ?, ?, ?, 'LIBRARIAN', TRUE)";
                try (PreparedStatement ps = conn.prepareStatement(insertLibrarian)) {
                    ps.setString(1, "librarian");
                    ps.setString(2, PasswordUtil.hashPassword("librarian123"));
                    ps.setString(3, "Clara Oswald");
                    ps.setString(4, "clara@shelfspace.library");
                    ps.executeUpdate();
                    logger.info("Default librarian seeded: username 'librarian'");
                }
            }
        } catch (SQLException e) {
            logger.warn("Could not verify/seed admin user: {}", e.getMessage());
        }
    }

    public void executeSqlScript(Connection conn, String resourcePath) {
        InputStream is = getClass().getResourceAsStream(resourcePath);
        if (is == null) {
            // Also check relative file path if not found in jar classpath
            java.io.File file = new java.io.File("database/migrations" + resourcePath.substring(resourcePath.lastIndexOf('/')));
            if (file.exists()) {
                try {
                    is = new java.io.FileInputStream(file);
                } catch (Exception ignored) {}
            }
        }
        if (is == null) {
            logger.warn("SQL script not found: {}", resourcePath);
            return;
        }

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8));
             Statement stmt = conn.createStatement()) {

            StringBuilder sql = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.startsWith("--") || line.isEmpty()) continue;
                sql.append(line).append(" ");
                if (line.endsWith(";")) {
                    String stmtStr = sql.toString().replace(";", "").trim();
                    if (!stmtStr.isEmpty()) {
                        try {
                            stmt.execute(stmtStr);
                        } catch (SQLException ex) {
                            logger.debug("Script statement notice: {}", ex.getMessage());
                        }
                    }
                    sql.setLength(0);
                }
            }
        } catch (Exception e) {
            logger.error("Failed executing SQL script {}: {}", resourcePath, e.getMessage());
        }
    }

    public static boolean testConnection(String type, String host, int port, String dbName, String user, String password) throws Exception {
        String url;
        String driver;
        if ("h2".equalsIgnoreCase(type)) {
            url = "jdbc:h2:mem:test;MODE=MySQL";
            driver = "org.h2.Driver";
        } else {
            url = String.format("jdbc:mysql://%s:%d/%s?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&connectTimeout=4000",
                    host, port, dbName);
            driver = "com.mysql.cj.jdbc.Driver";
        }

        Class.forName(driver);
        try (Connection c = DriverManager.getConnection(url, user, password)) {
            return c.isValid(3);
        }
    }

    public boolean isFallbackH2Active() { return isFallbackH2Active; }
    public String getActiveEngineName() { return activeEngineName; }

    @Override
    public void close() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
            logger.info("Database connection pool closed.");
        }
    }
}
