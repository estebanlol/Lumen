package com.example.lumen.conexion;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import io.github.cdimascio.dotenv.Dotenv;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.sql.DataSource;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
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

    static {
        loadDotenvIfPresent();
    }

    private static void loadDotenvIfPresent() {
        try {
            // Buscar .env en working directory Y en parent directories (hasta encontrar pom.xml)
            Path envPath = findDotenvPath();
            if (envPath != null) {
                Dotenv dotenv = Dotenv.configure()
                        .directory(envPath.getParent().toString())
                        .filename(envPath.getFileName().toString())
                        .ignoreIfMissing()
                        .load();
                dotenv.entries().forEach(e -> ENV_CACHE.put(e.getKey(), e.getValue()));
                log.debug("Cargadas {} variables desde {}", ENV_CACHE.size(), envPath);
            } else {
                log.debug("No se encontró .env en proyecto");
            }
        } catch (Exception e) {
            log.debug("Error cargando .env: {}", e.getMessage());
        }
    }

    private static Path findDotenvPath() {
        String envFile = System.getProperty("env.file", "credential.env");

        Path current = Paths.get(System.getProperty("user.dir"));
        while (current != null) {
            Path env = current.resolve(envFile);
            if (Files.exists(env)) return env;

            if (!envFile.equals(".env")) {
                Path std = current.resolve(".env");
                if (Files.exists(std)) return std;
            }
            Path pom = current.resolve("pom.xml");
            if (Files.exists(pom)) break;
            current = current.getParent();
        }
        return null;
    }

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


    private static DataSource buildDataSource() {
        String url = getEnv("DB_URL");
        String user = getEnv("DB_USER");
        String pass = getEnv("DB_PASSWORD");

        HikariConfig cfg = new HikariConfig();
        cfg.setJdbcUrl(url);
        cfg.setUsername(user);
        cfg.setPassword(pass);
        cfg.setMaximumPoolSize(10);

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
