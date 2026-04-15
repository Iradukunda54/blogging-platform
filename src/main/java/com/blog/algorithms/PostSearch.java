package com.blog.algorithms;

import com.blog.model.Post;
import java.util.List;
import java.util.ArrayList;

/**
 * Searching algorithms applied to cached data to improve responsiveness.
 */
public class PostSearch {

    /**
     * Linear Search (Keyword) - searches in title or content
     */
    public static List<Post> keywordSearch(List<Post> posts, String keyword) {
        List<Post> results = new ArrayList<>();
        String query = keyword.toLowerCase();
        for (Post p : posts) {
            if (p.getTitle().toLowerCase().contains(query) || 
                p.getContent().toLowerCase().contains(query)) {
                results.add(p);
            }
        }
        return results;
    }

    /**
     * Binary Search - searches for a post by ID in a sorted list.
     * @param sortedPosts List of posts sorted by ID
     * @param targetId ID to search for
     * @return Post if found, null otherwise
     */
    public static Post binarySearchById(List<Post> sortedPosts, int targetId) {
        int low = 0, high = sortedPosts.size() - 1;
        while (low <= high) {
            int mid = low + (high - low) / 2;
            int midId = sortedPosts.get(mid).getPostId();
            if (midId == targetId) return sortedPosts.get(mid);
            if (midId < targetId) low = mid + 1;
            else high = mid - 1;
        }
        return null;
    }
}
