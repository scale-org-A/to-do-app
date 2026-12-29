package database;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import javax.sql.DataSource;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

public class DataSourceFactory {
    private String readFromFile(String path) throws IOException {
        return new String(Files.readAllBytes(Paths.get(path))).trim();
    }

    public DataSource createDataSource() {
        HikariConfig config = new HikariConfig();

        try {
            String postgresUrl = "jdbc:postgresql://" + readFromFile("/config/POSTGRES_URL") + "/" + readFromFile("/config/POSTGRES_DB");
            String postgresUser = readFromFile("/config/POSTGRES_USER");
            String postgresPassword = readFromFile("/secrets/POSTGRES_PASSWORD");

            config.setJdbcUrl(postgresUrl);
            config.setUsername(postgresUser);
            config.setPassword(postgresPassword);
        } catch (IOException e) {
            throw new RuntimeException("Failed to read database configuration files");
        }

        config.addDataSourceProperty("cachePrepStmts", "true");
        config.addDataSourceProperty("prepStmtCacheSize", "250");
        config.addDataSourceProperty("prepStmtCacheSqlLimit", "2048");
        config.setMaximumPoolSize(10);

        return new HikariDataSource(config);
    }
}
