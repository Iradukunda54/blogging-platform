package com.blog.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.ResultSet;

public class DBConnection {
    private static final String URL = "jdbc:postgresql://localhost:5432/blog_db";
    private static final String USER = "postgres";
    private static final String PASSWORD = "Kevine@123";

    private static Connection connection = null;

    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            connection = DriverManager.getConnection(URL, USER, PASSWORD);
        }
        return connection;
    }

    /**
     * Optional initialization for setup/seeding
     */
    public static void initializeDatabase() {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            
            // Users Table
            stmt.execute("CREATE TABLE IF NOT EXISTS Users (" +
                    "user_id SERIAL PRIMARY KEY," +
                    "username VARCHAR(50) UNIQUE NOT NULL," +
                    "email VARCHAR(100) UNIQUE NOT NULL," +
                    "password VARCHAR(255) NOT NULL," +
                    "role VARCHAR(20) CHECK (role IN ('Blogger', 'Reader', 'Admin')) DEFAULT 'Reader'," +
                    "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP);");

            // Posts Table
            stmt.execute("CREATE TABLE IF NOT EXISTS Posts (" +
                    "post_id SERIAL PRIMARY KEY," +
                    "author_id INTEGER NOT NULL REFERENCES Users(user_id) ON DELETE CASCADE," +
                    "title VARCHAR(200) NOT NULL," +
                    "content TEXT NOT NULL," +
                    "status VARCHAR(20) DEFAULT 'Draft'," +
                    "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                    "updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP);");

            // Comments Table
            stmt.execute("CREATE TABLE IF NOT EXISTS Comments (" +
                    "comment_id SERIAL PRIMARY KEY," +
                    "post_id INTEGER NOT NULL REFERENCES Posts(post_id) ON DELETE CASCADE," +
                    "user_id INTEGER NOT NULL REFERENCES Users(user_id) ON DELETE CASCADE," +
                    "content TEXT NOT NULL," +
                    "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP);");

            // Tags and Mapping
            stmt.execute("CREATE TABLE IF NOT EXISTS Tags (tag_id SERIAL PRIMARY KEY, name VARCHAR(50) UNIQUE NOT NULL);");
            stmt.execute("CREATE TABLE IF NOT EXISTS PostTags (" +
                    "post_id INTEGER REFERENCES Posts(post_id) ON DELETE CASCADE," +
                    "tag_id INTEGER REFERENCES Tags(tag_id) ON DELETE CASCADE," +
                    "PRIMARY KEY (post_id, tag_id));");

            // Reviews (NoSQL/SQL hybrid)
            stmt.execute("CREATE TABLE IF NOT EXISTS Reviews (" +
                    "review_id SERIAL PRIMARY KEY," +
                    "post_id INTEGER NOT NULL REFERENCES Posts(post_id) ON DELETE CASCADE," +
                    "user_id INTEGER NOT NULL REFERENCES Users(user_id) ON DELETE CASCADE," +
                    "rating INTEGER CHECK (rating >= 1 AND rating <= 5)," +
                    "comment TEXT," +
                    "additional_data JSONB," +
                    "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP);");

            // Optimization Indexes
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_post_title ON Posts(title);");
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_author_id ON Posts(author_id);");
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_tag_name ON Tags(name);");

            // Seeding default users (password: blogger123, reader123, admin123)
            seedUser(stmt, "admin", "admin@blog.com", "admin123", "Admin");
            seedUser(stmt, "blogger", "blogger@blog.com", "blogger123", "Blogger");
            seedUser(stmt, "reader", "reader@blog.com", "reader123", "Reader");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private static void seedUser(Statement stmt, String user, String email, String pass, String role) throws SQLException {
        ResultSet rs = stmt.executeQuery("SELECT 1 FROM Users WHERE username = '" + user + "'");
        if (!rs.next()) {
            stmt.execute("INSERT INTO Users (username, email, password, role) VALUES ('" + user + "', '" + email + "', '" + pass + "', '" + role + "')");
        }
    }
}
