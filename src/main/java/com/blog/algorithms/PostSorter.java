package com.blog.algorithms;

import com.blog.model.Post;
import java.util.Comparator;
import java.util.List;
import java.util.Collections;

/**
 * Sorting algorithms applied to cached or retrieved post data.
 */
public class PostSorter {

    /**
     * Sorts posts using Java Comparator (efficient TimSort).
     * @param posts List of posts to sort
     * @param criterion "title", "date", or "popularity"
     * @param ascending true for ASC, false for DESC
     */
    public static void sort(List<Post> posts, String criterion, boolean ascending) {
        Comparator<Post> comparator;
        
        switch (criterion.toLowerCase()) {
            case "title":
                comparator = Comparator.comparing(p -> p.getTitle().toLowerCase());
                break;
            case "date":
                comparator = Comparator.comparing(Post::getCreatedAt);
                break;
            default:
                // Default to date if unknown
                comparator = Comparator.comparing(Post::getCreatedAt);
                break;
        }

        if (!ascending) {
            comparator = comparator.reversed();
        }
        
        posts.sort(comparator);
    }

    /**
     * Manual QuickSort implementation for title sorting (DSA requirement).
     */
    public static void quickSortByTitle(List<Post> posts, int low, int high) {
        if (low < high) {
            int pi = partition(posts, low, high);
            quickSortByTitle(posts, low, pi - 1);
            quickSortByTitle(posts, pi + 1, high);
        }
    }

    private static int partition(List<Post> posts, int low, int high) {
        Post pivot = posts.get(high);
        int i = low - 1;
        for (int j = low; j < high; j++) {
            if (posts.get(j).getTitle().compareToIgnoreCase(pivot.getTitle()) <= 0) {
                i++;
                Collections.swap(posts, i, j);
            }
        }
        Collections.swap(posts, i + 1, high);
        return i + 1;
    }
}
