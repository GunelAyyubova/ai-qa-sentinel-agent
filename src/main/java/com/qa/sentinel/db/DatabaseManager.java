package com.qa.sentinel.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

public class DatabaseManager {
    private static final String DB_URL = "jdbc:sqlite:bank_sentinel.db";

    public static void initDatabase() {
        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt = conn.createStatement()) {

            stmt.execute("DROP TABLE IF EXISTS accounts");
            stmt.execute("""
                CREATE TABLE accounts (
                    account_id TEXT PRIMARY KEY,
                    owner_name TEXT NOT NULL,
                    balance REAL NOT NULL,
                    status TEXT NOT NULL
                )
            """);

            stmt.execute("INSERT INTO accounts VALUES ('ACC-101', 'Gunel Eyyubova', 1500.00, 'ACTIVE')");
            stmt.execute("INSERT INTO accounts VALUES ('ACC-102', 'Anar Memmedov', 250.50, 'ACTIVE')");
            stmt.execute("INSERT INTO accounts VALUES ('ACC-103', 'Leyla Eliyeva', 0.00, 'BLOCKED')");

            System.out.println("[DB] Bank verilənlər bazası uğurla yaradıldı və test dataları yükləndi.");
        } catch (Exception e) {
            System.err.println("[DB XƏTA] " + e.getMessage());
        }
    }

    public static String executeReadOnlyQuery(String sqlQuery) {
        if (!sqlQuery.trim().toUpperCase().startsWith("SELECT")) {
            return "TƏHLÜKƏSİZLİK BLOKU: Agent yalnız SELECT sorğuları icra edə bilər.";
        }

        StringBuilder result = new StringBuilder();
        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sqlQuery)) {

            int columnCount = rs.getMetaData().getColumnCount();
            while (rs.next()) {
                for (int i = 1; i <= columnCount; i++) {
                    result.append(rs.getMetaData().getColumnName(i))
                            .append(": ")
                            .append(rs.getString(i))
                            .append(" | ");
                }
                result.append("\n");
            }
            return result.length() > 0 ? result.toString() : "Nəticə tapılmadı (0 sətir).";
        } catch (Exception e) {
            return "SQL Xətası: " + e.getMessage();
        }
    }
}
