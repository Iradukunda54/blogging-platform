package com.blog.util;

/**
 * Utility for measuring execution time and optimization benefits.
 */
public class PerformanceTracker {

    private long startTime;

    public void start() {
        this.startTime = System.nanoTime();
    }

    /**
     * Returns elapsed time in milliseconds.
     */
    public double stop() {
        long endTime = System.nanoTime();
        return (endTime - this.startTime) / 1_000_000.0;
    }

    public static void log(String operation, double timeMs) {
        System.out.printf("[PERF] %s executed in %.3f ms\n", operation, timeMs);
    }
    
    public static void logOptimization(String operation, double beforeMs, double afterMs) {
        double improvement = ((beforeMs - afterMs) / beforeMs) * 100;
        System.out.printf("[PERF] %s: Before=%.3f ms, After=%.3f ms (Improvement: %.1f%%)\n", 
            operation, beforeMs, afterMs, improvement);
    }
}
