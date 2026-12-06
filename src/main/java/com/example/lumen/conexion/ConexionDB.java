package com.example.lumen.conexion;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import io.github.cdimascio.dotenv.Dotenv;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLDataException;
import java.sql.SQLException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ConexionDB {
    private static final Logger log = LoggerFactory.getLogger(ConexionDB.class);

    private static volatile DataSource dataSource;
    private static final Map<String, String> ENV_CACHE = new ConcurrentHashMap<>();

    private ConexionDB() {}

    // Carga .env una sola vez al cargar la clase
    static {
        loadDotenvIfPresent();
    }

    private static void loadDotenvIfPresent() {
        try {
            Dotenv dotenv = Dotenv.configure()
                    .filename("/.env")           // busca .env en working directory
                    .ignoreIfMissing()          // no falla si no existe (prod)
                    .load();
            dotenv.entries().forEach(e -> ENV_CACHE.put(e.getKey(), e.getValue()));
            log.debug("Cargadas {} variables desde .env", ENV_CACHE.size());
        } catch (Exception e) {
            log.debug("No se cargó .env (usando variables de entorno del sistema): {}", e.getMessage());
        }
    }

    // Busca primero en .env cacheado, luego en System.getenv()
    private static String getEnv(String key) {
        String v = ENV_CACHE.get(key);
        if (v != null) return v;
        v = System.getenv(key);
        if (v != null) return v;
        throw new IllegalStateException("Variable requerida no encontrada: " + key + " (ni en .env ni en entorno)");
    }

    public static synchronized DataSource getDataSource() {
        if (dataSource == null) {
            dataSource = buildDataSource();
        }
        return dataSource;
    }

    // Package-private para tests
    static synchronized void setDataSource(DataSource ds) {
        dataSource = ds;
    }

    private static DataSource buildDataSource() {
        String url = getEnv("DB_URL");
        String user = getEnv("DB_USER");
        String pass = getEnv("DB_PASSWORD");

        HikariConfig cfg = new HikariConfig();
        cfg.setJdbcUrl(url);
        cfg.setUsername(user);
        cfg.setPassword(pass);
        cfg.setMaximumPoolSize(10);
        // cfg.setLeakDetectionThreshold(30_000);

        return new HikariDataSource(cfg);
    }

    public static boolean testConnection() {
        try (Connection c = getDataSource().getConnection()) {
            return c.isValid(2_000);
        } catch (SQLException e) {
            log.error("DB connection test failed", e);
            return false;
        }
    }
    public static void probarConexion() {
        if (!testConnection()) {
            log.error("No se pudo conectar a la base de datos. Verifica credenciales en .env o variables de entorno.");
            System.exit(1);
        }
        log.info("✅ Pool de conexiones inicializado y validado");
    }



}
