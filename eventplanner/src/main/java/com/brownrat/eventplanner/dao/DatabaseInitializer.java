package com.brownrat.eventplanner.dao;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public final class DatabaseInitializer {

    private DatabaseInitializer() {
    }

    public static void initialize() {

        String createEventsTable = """
            CREATE TABLE IF NOT EXISTS events (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL,
                event_date TEXT NOT NULL,
                start_time TEXT NOT NULL,
                end_time TEXT NOT NULL,
                location TEXT
            );
            """;

        String createAttendeesTable = """
            CREATE TABLE IF NOT EXISTS attendees (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                event_id INTEGER NOT NULL,
                name TEXT NOT NULL,
                email TEXT,
                FOREIGN KEY(event_id)
                    REFERENCES events(id)
                    ON DELETE CASCADE
            );
            """;

        try (Connection connection = SQLiteConnection.getConnection();
             Statement statement = connection.createStatement()) {

            statement.execute(createEventsTable);
            statement.execute(createAttendeesTable);

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}