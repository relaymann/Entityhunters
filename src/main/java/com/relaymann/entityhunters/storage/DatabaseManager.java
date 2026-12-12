package com.relaymann.entityhunters.storage;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public final class DatabaseManager implements AutoCloseable {
    private final JavaPlugin plugin;
    private HikariDataSource dataSource;

    public DatabaseManager(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public void open() throws SQLException {
        File databaseFile = new File(plugin.getDataFolder(), plugin.getConfig().getString("database.file", "entityhunters.db"));
        File parent = databaseFile.getParentFile();
        if (parent != null && !parent.exists() && !parent.mkdirs()) {
            throw new SQLException("Could not create database directory: " + parent);
        }

        HikariConfig config = new HikariConfig();
        config.setPoolName("EntityHunters-SQLite");
        config.setJdbcUrl("jdbc:sqlite:" + databaseFile.getAbsolutePath());
        config.setMaximumPoolSize(1);
        config.setConnectionTestQuery("SELECT 1");
        config.setInitializationFailTimeout(10_000);
        dataSource = new HikariDataSource(config);
        createSchema();
    }

    public Connection getConnection() throws SQLException {
        if (dataSource == null || dataSource.isClosed()) {
            throw new SQLException("Database is not available");
        }
        return dataSource.getConnection();
    }

    private void createSchema() throws SQLException {
        try (Connection connection = getConnection(); Statement statement = connection.createStatement()) {
            statement.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS hunter_profiles (
                        player_uuid TEXT PRIMARY KEY,
                        hunts_completed INTEGER NOT NULL DEFAULT 0,
                        entities_captured INTEGER NOT NULL DEFAULT 0,
                        entities_killed INTEGER NOT NULL DEFAULT 0,
                        updated_at INTEGER NOT NULL
                    )
                    """);
            statement.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS captured_entities (
                        capture_id TEXT PRIMARY KEY,
                        owner_uuid TEXT NOT NULL,
                        entity_id TEXT NOT NULL,
                        category TEXT NOT NULL,
                        capture_type TEXT NOT NULL,
                        captured_at INTEGER NOT NULL
                    )
                    """);
        }
    }

    @Override
    public void close() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
        }
    }
}
