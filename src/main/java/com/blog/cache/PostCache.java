package com.blog.cache;

import com.blog.model.Post;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.List;
import java.util.ArrayList;

/**
 * Caching layer implemented using in-memory ConcurrentHashMap.
 * Frequently accessed posts are retrieved faster.
 */
public class PostCache {
    private static final Map<Integer, Post> cache = new ConcurrentHashMap<>();
    private static List<Post> allPostsCache = null;

    public static Post get(int postId) {
        return cache.get(postId);
    }

    public static void put(Post post) {
        cache.put(post.getPostId(), post);
    }

    public static List<Post> getAll() {
        return allPostsCache != null ? new ArrayList<>(allPostsCache) : null;
    }

    public static void setAll(List<Post> posts) {
        allPostsCache = new ArrayList<>(posts);
        for (Post p : posts) {
            put(p);
        }
    }

    public static void invalidate() {
        cache.clear();
        allPostsCache = null;
    }

    public static void invalidate(int postId) {
        cache.remove(postId);
        allPostsCache = null;
    }

    public static boolean contains(int postId) {
        return cache.containsKey(postId);
    }
}
