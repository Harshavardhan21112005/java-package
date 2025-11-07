package com.pms.db;

import com.pms.util.HashUtil;

import java.sql.*;

public class Database {
    private static final String URL = "jdbc:sqlite:pms.db"; // file db created in project dir

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("org.sqlite.JDBC"); // << add this line
        } catch (Exception ignored) {
        }

        return DriverManager.getConnection(URL);
    }


    public static void init() {
        try (Connection conn = getConnection(); Statement st = conn.createStatement()) {

            st.execute("PRAGMA foreign_keys = ON");

            // roles
            st.execute("""
                        CREATE TABLE IF NOT EXISTS roles(
                            role_id INTEGER PRIMARY KEY,
                            role_name TEXT NOT NULL UNIQUE
                        )
                    """);

            // users
            st.execute("""
                        CREATE TABLE IF NOT EXISTS users(
                            user_id INTEGER PRIMARY KEY AUTOINCREMENT,
                            name TEXT NOT NULL,
                            email TEXT NOT NULL UNIQUE,
                            password TEXT NOT NULL,
                            role_id INTEGER NOT NULL,
                            FOREIGN KEY(role_id) REFERENCES roles(role_id)
                        )
                    """);

            // projects
            st.execute("""
                        CREATE TABLE IF NOT EXISTS projects(
                            project_id INTEGER PRIMARY KEY AUTOINCREMENT,
                            project_name TEXT NOT NULL,
                            description TEXT,
                            start_date TEXT,
                            end_date TEXT
                        )
                    """);

            // status
            st.execute("""
                        CREATE TABLE IF NOT EXISTS status(
                            status_id INTEGER PRIMARY KEY,
                            status_name TEXT NOT NULL UNIQUE
                        )
                    """);

            // tasks
            // tasks
            st.execute("""
                        CREATE TABLE IF NOT EXISTS tasks(
                            task_id INTEGER PRIMARY KEY AUTOINCREMENT,
                            project_id INTEGER NOT NULL,
                            assigned_to INTEGER,
                            title TEXT NOT NULL,
                            description TEXT,
                            status_id INTEGER NOT NULL,
                            due_date TEXT,
                            tags TEXT,               -- <=== new column
                            FOREIGN KEY(project_id) REFERENCES projects(project_id),
                            FOREIGN KEY(assigned_to) REFERENCES users(user_id),
                            FOREIGN KEY(status_id) REFERENCES status(status_id)
                        )
                    """);
            // TEMP — add tags column if not exists
            try (Statement x = conn.createStatement()) {
                x.execute("ALTER TABLE tasks ADD COLUMN tags TEXT");
            } catch (Exception ignore) {}


            seed(conn);

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private static void seed(Connection conn) throws SQLException {

        // roles
        try (PreparedStatement ps = conn.prepareStatement("INSERT OR IGNORE INTO roles(role_id,role_name) VALUES (?,?)")) {
            String[] roles = {"Admin", "Manager", "Developer"};
            for (int i = 0; i < roles.length; i++) {
                ps.setInt(1, i + 1);
                ps.setString(2, roles[i]);
                ps.addBatch();
            }
            ps.executeBatch();
        }

        // status
        try (PreparedStatement ps = conn.prepareStatement("INSERT OR IGNORE INTO status(status_id,status_name) VALUES (?,?)")) {
            String[] st = {"Draft", "In Progress", "Editing", "Done"};
            for (int i = 0; i < st.length; i++) {
                ps.setInt(1, i + 1);
                ps.setString(2, st[i]);
                ps.addBatch();
            }
            ps.executeBatch();
        }

        // default admin
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery("SELECT COUNT(*) c FROM users")) {
            if (rs.next() && rs.getInt("c") == 0) {
                try (PreparedStatement ps = conn.prepareStatement("INSERT INTO users(name,email,password,role_id) VALUES (?,?,?,?)")) {
                    ps.setString(1, "Administrator");
                    ps.setString(2, "admin@example.com");
                    ps.setString(3, HashUtil.sha256("admin123"));
                    ps.setInt(4, 1);
                    ps.executeUpdate();
                }
            }
        }
    }
}
