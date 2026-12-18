package dao;

import Logger.LoggerHtml;
import util.I18n;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Aplikazioaren datu-basearen konexioa kudeatzeko klase nagusia.
 * Konfigurazioa ingurune-aldagaietatik, config.properties fitxategitik edo lehenetsitako balioetatik kargatzen du.
 */
public class Konexioa {

    private static final String CONFIG_FILE = "config.properties";

    private static volatile String customJdbcUrl;
    private static volatile String customUser;
    private static volatile String customPassword;

    private static volatile String host = "localhost";
    private static volatile String port = "3306";
    private static volatile String database = "salmentak_bermeo";
    private static volatile String user = "root";
    private static volatile String password = "rootpassword";

    static {
        kargatuKonfigurazioa();
    }

    /**
     * Konfigurazioa kargatzen du: lehenik config.properties (lan-direktoriotik edo JAR ondotik),
     * eta ondoren ingurune-aldagaiak (DB_HOST, DB_PORT, DB_NAME, DB_USER, DB_PASSWORD).
     */
    public static synchronized void kargatuKonfigurazioa() {
        Properties props = new Properties();
        File configFile = bilatuConfigFitxategia();
        if (configFile != null && configFile.exists()) {
            try (FileInputStream fis = new FileInputStream(configFile)) {
                props.load(fis);
            } catch (IOException e) {
                System.err.println("Ezin izan da config.properties irakurri: " + e.getMessage());
            }
        }

        host = lortuBalioa("DB_HOST", props.getProperty("db.host", "localhost"));
        port = lortuBalioa("DB_PORT", props.getProperty("db.port", "3306"));
        database = lortuBalioa("DB_NAME", props.getProperty("db.name", "salmentak_bermeo"));
        user = lortuBalioa("DB_USER", props.getProperty("db.user", "root"));
        password = lortuBalioa("DB_PASSWORD", props.getProperty("db.password", "rootpassword"));
    }

    private static String lortuBalioa(String envKey, String fallback) {
        String env = System.getenv(envKey);
        return (env != null && !env.trim().isEmpty()) ? env.trim() : fallback;
    }

    public static File getConfigFile() {
        return bilatuConfigFitxategia();
    }

    private static File bilatuConfigFitxategia() {
        File local = new File(CONFIG_FILE);
        if (local.exists()) {
            return local;
        }
        try {
            File jarDir = new File(Konexioa.class.getProtectionDomain().getCodeSource().getLocation().toURI()).getParentFile();
            if (jarDir != null) {
                File besideJar = new File(jarDir, CONFIG_FILE);
                if (besideJar.exists()) {
                    return besideJar;
                }
            }
        } catch (Exception ignored) {
            // Ignored when running from IDE or non-file URL
        }
        return local;
    }

    /**
     * Testetarako edo konfigurazio aurreraturako JDBC URL pertsonalizatua ezartzen du memorian.
     */
    public static void setCustomJdbcUrl(String jdbcUrl, String jdbcUser, String jdbcPassword) {
        customJdbcUrl = jdbcUrl;
        customUser = jdbcUser;
        customPassword = jdbcPassword;
    }

    /**
     * Memoriako override-a garbitzen du.
     */
    public static void clearCustomJdbcUrl() {
        customJdbcUrl = null;
        customUser = null;
        customPassword = null;
    }

    /**
     * Konfigurazio berria memorian ezartzen du eta config.properties fitxategian gordetzen du
     * (aurretik zeuden gainerako ezarpenak, adib. ui.theme eta ui.lang, mantenduz).
     */
    public static synchronized void saveConfig(String newHost, String newPort, String newDatabase, String newUser, String newPassword) throws IOException {
        clearCustomJdbcUrl();
        host = (newHost != null && !newHost.trim().isEmpty()) ? newHost.trim() : "localhost";
        port = (newPort != null && !newPort.trim().isEmpty()) ? newPort.trim() : "3306";
        database = (newDatabase != null && !newDatabase.trim().isEmpty()) ? newDatabase.trim() : "salmentak_bermeo";
        user = (newUser != null && !newUser.trim().isEmpty()) ? newUser.trim() : "root";
        password = (newPassword != null) ? newPassword : "";

        File target = getConfigFile();
        Properties props = new Properties();
        if (target != null && target.exists()) {
            try (FileInputStream fis = new FileInputStream(target)) {
                props.load(fis);
            } catch (IOException ignored) {
            }
        }

        props.setProperty("db.host", host);
        props.setProperty("db.port", port);
        props.setProperty("db.name", database);
        props.setProperty("db.user", user);
        props.setProperty("db.password", password);

        if (target != null) {
            try (FileOutputStream fos = new FileOutputStream(target)) {
                props.store(fos, "Bermeo Salmenta - Aplikazioaren Konfigurazioa");
            }
        }
    }

    public static Properties getConfig() {
        Properties p = new Properties();
        p.setProperty("db.host", host);
        p.setProperty("db.port", port);
        p.setProperty("db.name", database);
        p.setProperty("db.user", user);
        p.setProperty("db.password", password);
        return p;
    }

    public static String getEffectiveUrl() {
        if (customJdbcUrl != null && !customJdbcUrl.isEmpty()) {
            return customJdbcUrl;
        }
        return "jdbc:mysql://" + host + ":" + port + "/" + database
                + "?useUnicode=true&characterEncoding=UTF-8&serverTimezone=Europe/Madrid&allowPublicKeyRetrieval=true&useSSL=false";
    }

    /**
     * Datu-basera konektatzen da eta Connection objektu bat itzultzen du.
     *
     * @return Datu-basearekin ezarritako konexioa.
     * @throws SQLException Datu-basera konektatzean edo driver-a kargatzean arazoren bat badago.
     */
    public static Connection getKonexioa() throws SQLException {
        if (customJdbcUrl != null && !customJdbcUrl.isEmpty()) {
            try {
                return DriverManager.getConnection(customJdbcUrl, customUser, customPassword);
            } catch (SQLException e) {
                LoggerHtml.logError("Datu-basera konektatzean errorea gertatu da (Custom JDBC).", e);
                throw e;
            }
        }

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(getEffectiveUrl(), user, password);
        } catch (ClassNotFoundException e) {
            System.err.println("ERROREA: Driver-a (Connector/J) ez da aurkitu: " + e.getMessage());
            LoggerHtml.logError("Driver-a (Connector/J) ez da aurkitu.", e);
            throw new SQLException("Driverra (Connector/J) ez da aurkitu: " + e.getMessage());
        } catch (SQLException e) {
            LoggerHtml.logError("Datu-basera konektatzean errorea gertatu da.", e);
            throw e;
        }
    }

    /**
     * Datu-basearen konexioa probatzen du eta errore-mezurik badago itzultzen du (edo null dena ondo badago).
     */
    public static String testKonexioa(String testHost, String testPort, String testDb, String testUser, String testPass) {
        String url = "jdbc:mysql://" + testHost.trim() + ":" + testPort.trim() + "/" + testDb.trim()
                + "?useUnicode=true&characterEncoding=UTF-8&serverTimezone=Europe/Madrid&allowPublicKeyRetrieval=true&useSSL=false&connectTimeout=4000";
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            try (Connection c = DriverManager.getConnection(url, testUser.trim(), testPass)) {
                return c.isValid(3) ? null : I18n.t("login.db.test.invalid");
            }
        } catch (Exception e) {
            return e.getMessage();
        }
    }

    /**
     * Uneko konfigurazioarekin konexioa aktibo dagoen egiaztatzen du.
     */
    public static boolean isConnected() {
        try (Connection c = getKonexioa()) {
            return c != null && c.isValid(2);
        } catch (SQLException e) {
            return false;
        }
    }
}
