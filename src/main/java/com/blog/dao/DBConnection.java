package com.blog.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class DBConnection {
    // Update these credentials as per your PostgreSQL setup
    private static final String URL = "jdbc:postgresql://localhost:5432/blog_db";
    private static final String USER = "postgres";
    private static final String PASSWORD = "Kevine@123";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static void initializeDatabase() {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            
            // PostgreSQL Schema creation
            String usersTable = "CREATE TABLE IF NOT EXISTS Users (" +
                    "user_id SERIAL PRIMARY KEY," +
                    "username VARCHAR(50) UNIQUE NOT NULL," +
                    "email VARCHAR(100) UNIQUE NOT NULL," +
                    "password VARCHAR(255) NOT NULL," +
                    "role VARCHAR(20) DEFAULT 'Reader'," +
                    "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
                    ");";

            String postsTable = "CREATE TABLE IF NOT EXISTS Posts (" +
                    "post_id SERIAL PRIMARY KEY," +
                    "author_id INTEGER NOT NULL REFERENCES Users(user_id) ON DELETE CASCADE," +
                    "title VARCHAR(200) NOT NULL," +
                    "content TEXT NOT NULL," +
                    "status VARCHAR(20) DEFAULT 'Draft'," +
                    "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                    "updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
                    ");";

            String commentsTable = "CREATE TABLE IF NOT EXISTS Comments (" +
                    "comment_id SERIAL PRIMARY KEY," +
                    "post_id INTEGER NOT NULL REFERENCES Posts(post_id) ON DELETE CASCADE," +
                    "user_id INTEGER NOT NULL REFERENCES Users(user_id) ON DELETE CASCADE," +
                    "content TEXT NOT NULL," +
                    "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
                    ");";

            String tagsTable = "CREATE TABLE IF NOT EXISTS Tags (" +
                    "tag_id SERIAL PRIMARY KEY," +
                    "name VARCHAR(50) UNIQUE NOT NULL" +
                    ");";

            String postTagsTable = "CREATE TABLE IF NOT EXISTS PostTags (" +
                    "post_id INTEGER REFERENCES Posts(post_id) ON DELETE CASCADE," +
                    "tag_id INTEGER REFERENCES Tags(tag_id) ON DELETE CASCADE," +
                    "PRIMARY KEY (post_id, tag_id)" +
                    ");";

            stmt.execute(usersTable);
            stmt.execute(postsTable);
            stmt.execute(commentsTable);
            stmt.execute(tagsTable);
            stmt.execute(postTagsTable);

            // Add indexes for optimization
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_post_title ON Posts(title);");
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_author_id ON Posts(author_id);");
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_tag_name ON Tags(name);");

            // Seed a default user if none exists to avoid Foreign Key errors
            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM Users");
            if (rs.next() && rs.getInt(1) == 0) {
                stmt.execute("INSERT INTO Users (username, email, password, role) VALUES ('admin', 'admin@blog.com', 'admin_pass', 'Admin')");
                System.out.println("Default user 'admin' seeded into PostgreSQL.");
            }

        } catch (SQLException e) {
            System.err.println("Database initialization failed: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
