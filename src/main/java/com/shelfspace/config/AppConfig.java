package com.shelfspace.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Properties;

public class AppConfig {
    private static final Logger logger = LoggerFactory.getLogger(AppConfig.class);

    private static final String CONFIG_FILENAME = "shelfspace.properties";
    private static AppConfig instance;

    private String dbType = "mysql"; // "mysql" or "h2"
    private String dbHost = "localhost";
    private int dbPort = 3306;
    private String dbName = "shelfspace_db";
    private String dbUser = "root";
    private String dbPassword = "";
    private int poolMaxSize = 10;
    private int poolMinIdle = 2;
    private boolean fallbackToH2Allowed = true;

    private AppConfig() {
        loadConfiguration();
    }

    public static synchronized AppConfig getInstance() {
        if (instance == null) {
            instance = new AppConfig();
        }
        return instance;
    }

    public void loadConfiguration() {
        // 1. Try loading from local config file
        File configFile = findConfigFile();
        Properties props = new Properties();

        if (configFile != null && configFile.exists()) {
            try (FileInputStream fis = new FileInputStream(configFile)) {
                props.load(fis);
                logger.info("Loaded configuration from: {}", configFile.getAbsolutePath());
            } catch (IOException e) {
                logger.warn("Could not read configuration file: {}", e.getMessage());
            }
        }

        // 2. Read properties (File -> Defaults)
        this.dbType = props.getProperty("db.type", this.dbType);
        this.dbHost = props.getProperty("db.host", this.dbHost);
        this.dbName = props.getProperty("db.name", this.dbName);
        this.dbUser = props.getProperty("db.user", this.dbUser);
        this.dbPassword = props.getProperty("db.password", this.dbPassword);

        try {
            this.dbPort = Integer.parseInt(props.getProperty("db.port", String.valueOf(this.dbPort)));
            this.poolMaxSize = Integer.parseInt(props.getProperty("db.pool.maxSize", String.valueOf(this.poolMaxSize)));
            this.poolMinIdle = Integer.parseInt(props.getProperty("db.pool.minIdle", String.valueOf(this.poolMinIdle)));
        } catch (NumberFormatException ignored) {}

        // 3. Override with Environment Variables if present
        overrideFromEnv("SHELFSPACE_DB_TYPE", val -> this.dbType = val);
        overrideFromEnv("SHELFSPACE_DB_HOST", val -> this.dbHost = val);
        overrideFromEnv("SHELFSPACE_DB_PORT", val -> {
            try { this.dbPort = Integer.parseInt(val); } catch (NumberFormatException ignored) {}
        });
        overrideFromEnv("SHELFSPACE_DB_NAME", val -> this.dbName = val);
        overrideFromEnv("SHELFSPACE_DB_USER", val -> this.dbUser = val);
        overrideFromEnv("SHELFSPACE_DB_PASSWORD", val -> this.dbPassword = val);
    }

    private void overrideFromEnv(String envKey, java.util.function.Consumer<String> setter) {
        String envVal = System.getenv(envKey);
        if (envVal != null && !envVal.trim().isEmpty()) {
            setter.accept(envVal.trim());
        }
    }

    private File findConfigFile() {
        // Priority 1: Current working directory
        File local = new File(CONFIG_FILENAME);
        if (local.exists()) return local;

        // Priority 2: User home directory (~/.shelfspace/shelfspace.properties)
        String userHome = System.getProperty("user.home");
        File homeConfig = new File(userHome + File.separator + ".shelfspace" + File.separator + CONFIG_FILENAME);
        if (homeConfig.exists()) return homeConfig;

        return local; // Default target
    }

    public synchronized void saveConfiguration(String type, String host, int port, String name, String user, String password) throws IOException {
        this.dbType = type;
        this.dbHost = host;
        this.dbPort = port;
        this.dbName = name;
        this.dbUser = user;
        this.dbPassword = password;

        Properties props = new Properties();
        props.setProperty("db.type", dbType);
        props.setProperty("db.host", dbHost);
        props.setProperty("db.port", String.valueOf(dbPort));
        props.setProperty("db.name", dbName);
        props.setProperty("db.user", dbUser);
        props.setProperty("db.password", dbPassword);
        props.setProperty("db.pool.maxSize", String.valueOf(poolMaxSize));
        props.setProperty("db.pool.minIdle", String.valueOf(poolMinIdle));

        File file = new File(CONFIG_FILENAME);
        try (FileOutputStream fos = new FileOutputStream(file)) {
            props.store(fos, "ShelfSpace Configuration");
            logger.info("Saved updated database configuration to {}", file.getAbsolutePath());
        }
    }

    public String getJdbcUrl() {
        if ("h2".equalsIgnoreCase(dbType)) {
            return "jdbc:h2:mem:" + dbName + ";DB_CLOSE_DELAY=-1;MODE=MySQL";
        }
        return String.format(
                "jdbc:mysql://%s:%d/%s?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&characterEncoding=UTF-8",
                dbHost, dbPort, dbName
        );
    }

    public String getDriverClassName() {
        if ("h2".equalsIgnoreCase(dbType)) {
            return "org.h2.Driver";
        }
        return "com.mysql.cj.jdbc.Driver";
    }

    public boolean isH2() { return "h2".equalsIgnoreCase(dbType); }
    public boolean isMySql() { return "mysql".equalsIgnoreCase(dbType); }

    public String getDbType() { return dbType; }
    public void setDbType(String dbType) { this.dbType = dbType; }

    public String getDbHost() { return dbHost; }
    public int getDbPort() { return dbPort; }
    public String getDbName() { return dbName; }
    public String getDbUser() { return dbUser; }
    public String getDbPassword() { return dbPassword; }
    public int getPoolMaxSize() { return poolMaxSize; }
    public int getPoolMinIdle() { return poolMinIdle; }

    public boolean isFallbackToH2Allowed() { return fallbackToH2Allowed; }
    public void setFallbackToH2Allowed(boolean fallback) { this.fallbackToH2Allowed = fallback; }
}
