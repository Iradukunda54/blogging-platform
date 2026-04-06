package com.blog.service;

import com.blog.dao.DBConnection;
import com.blog.dao.PostDAO;
import com.blog.model.Post;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

public class PerformanceBenchmark {

    public static void runBenchmark() {
        PostDAO dao = new PostDAO();
        BloggingService service = new BloggingService();

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement()) {

            System.out.println("--- Starting Performance Benchmark ---");

            // 1. Without Indexes (Simulated by dropping them)
            stmt.execute("DROP INDEX IF EXISTS idx_post_title");
            long start = System.nanoTime();
            dao.searchPosts("Java");
            long end = System.nanoTime();
            long timeWithoutIndex = (end - start) / 1000;
            System.out.println("Search without Index: " + timeWithoutIndex + " μs");

            // 2. With Indexes
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_post_title ON Posts(title)");
            start = System.nanoTime();
            dao.searchPosts("Java");
            end = System.nanoTime();
            long timeWithIndex = (end - start) / 1000;
            System.out.println("Search with Index: " + timeWithIndex + " μs");

            // 3. With Caching
            service.getAllPosts(); // Warm up cache
            start = System.nanoTime();
            service.getAllPosts();
            end = System.nanoTime();
            long timeWithCache = (end - start) / 1000;
            System.out.println("Search with Cache: " + timeWithCache + " μs");

            System.out.println("--- Benchmark Complete ---");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
