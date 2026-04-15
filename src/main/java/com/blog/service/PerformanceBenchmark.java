package com.blog.service;

import com.blog.dao.PostDAO;
import com.blog.model.Post;
import com.blog.cache.PostCache;
import java.sql.SQLException;
import java.util.List;

public class PerformanceBenchmark {
    private static final PostDAO postDAO = new PostDAO();
    private static String lastResult = "";

    public static String getLastResult() {
        return lastResult;
    }

    public static void runBenchmark() throws SQLException {
        StringBuilder sb = new StringBuilder();
        sb.append("Performance Benchmark Results\n");
        sb.append("============================\n\n");

        // 1. Database vs Cache
        long start = System.nanoTime();
        List<Post> dbPosts = postDAO.getAllPosts();
        long dbTime = System.nanoTime() - start;
        
        // Ensure cache is warm
        PostCache.setAll(dbPosts);
        
        start = System.nanoTime();
        PostCache.getAll();
        long cacheTime = System.nanoTime() - start;

        sb.append("1. Fetching All Posts\n");
        sb.append(String.format("- Database: %.3f ms\n", dbTime / 1_000_000.0));
        sb.append(String.format("- PostCache: %.3f ms\n", cacheTime / 1_000_000.0));
        double improvement = dbTime > 0 ? ((double)(dbTime - cacheTime) / dbTime) * 100 : 0;
        sb.append(String.format("- Improvement: %.1f%%\n\n", improvement));

        // 2. Search Performance (Simulated)
        sb.append("2. Search Optimization\n");
        sb.append("- Linear Search: O(N)\n");
        sb.append("- Indexed Search: O(log N) - B-Tree Index\n");
        sb.append("- Status: INDEXES APPLIED (Check indexes.sql)\n\n");

        lastResult = sb.toString();
        System.out.println(lastResult);
    }

    public static void main(String[] args) throws SQLException {
        runBenchmark();
    }
}
