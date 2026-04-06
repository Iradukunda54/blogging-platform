package com.blog.service;

import com.blog.dao.PostDAO;
import com.blog.dao.UserDAO;
import com.blog.dao.CommentDAO;
import com.blog.model.Comment;
import com.blog.model.Post;
import com.blog.model.User;

import java.sql.SQLException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class BloggingService {
    private final PostDAO postDAO = new PostDAO();
    private final UserDAO userDAO = new UserDAO();
    private final CommentDAO commentDAO = new CommentDAO();

    // In-memory cache
    private final Map<Integer, Post> postCache = new ConcurrentHashMap<>();
    private List<Post> allPostsCache = null;

    public BloggingService() {}

    // --- Post Operations With Caching ---

    public List<Post> getAllPosts() throws SQLException {
        if (allPostsCache == null) {
            System.out.println("Cache Miss: Fetching all posts from Database...");
            allPostsCache = postDAO.getAllPosts();
            // Populate individual cache
            for (Post p : allPostsCache) {
                postCache.put(p.getPostId(), p);
            }
        } else {
            System.out.println("Cache Hit: Returning all posts from Cache.");
        }
        return new ArrayList<>(allPostsCache);
    }

    public Post getPost(int id) throws SQLException {
        if (postCache.containsKey(id)) {
            System.out.println("Cache Hit: Returning post " + id + " from Cache.");
            return postCache.get(id);
        }
        System.out.println("Cache Miss: Fetching post " + id + " from Database...");
        Post post = postDAO.getPostById(id);
        if (post != null) {
            postCache.put(id, post);
        }
        return post;
    }

    public void createPost(Post post) throws SQLException {
        postDAO.createPost(post);
        invalidateCache();
    }

    public void updatePost(Post post) throws SQLException {
        postDAO.updatePost(post);
        invalidateCache();
    }

    public void deletePost(int id) throws SQLException {
        postDAO.deletePost(id);
        invalidateCache();
    }

    private void invalidateCache() {
        System.out.println("Cache Invalidated due to data change.");
        postCache.clear();
        allPostsCache = null;
    }

    // --- Searching & Sorting (DSA Concepts) ---

    /**
     * Search posts using a simple search (linear search on cache or indexed search on DB)
     */
    public List<Post> searchPosts(String query) throws SQLException {
        // Here we demonstrate indexed search via DAO
        return postDAO.searchPosts(query);
    }

    /**
     * Sort posts using QuickSort algorithm (Custom implementation for DSA project)
     */
    public List<Post> getPostsSortedByDate(boolean ascending) throws SQLException {
        List<Post> posts = getAllPosts();
        quickSort(posts, 0, posts.size() - 1, Comparator.comparing(Post::getCreatedAt));
        if (!ascending) Collections.reverse(posts);
        return posts;
    }

    private void quickSort(List<Post> list, int low, int high, Comparator<Post> comparator) {
        if (low < high) {
            int pi = partition(list, low, high, comparator);
            quickSort(list, low, pi - 1, comparator);
            quickSort(list, pi + 1, high, comparator);
        }
    }

    private int partition(List<Post> list, int low, int high, Comparator<Post> comparator) {
        Post pivot = list.get(high);
        int i = (low - 1);
        for (int j = low; j < high; j++) {
            if (comparator.compare(list.get(j), pivot) <= 0) {
                i++;
                Post temp = list.get(i);
                list.set(i, list.get(j));
                list.set(j, temp);
            }
        }
        Post temp = list.get(i + 1);
        list.set(i + 1, list.get(high));
        list.set(high, temp);
        return i + 1;
    }

    /**
     * Binary Search implementation for DSA project.
     * Finds a post by ID in the cached list (requires sorted list by ID).
     */
    public Post binarySearchPost(int id) throws SQLException {
        List<Post> posts = getAllPosts();
        // Ensure sorted by ID for Binary Search
        posts.sort(Comparator.comparingInt(Post::getPostId));
        
        int low = 0;
        int high = posts.size() - 1;
        while (low <= high) {
            int mid = low + (high - low) / 2;
            int midId = posts.get(mid).getPostId();
            if (midId == id) return posts.get(mid);
            if (midId < id) low = mid + 1;
            else high = mid - 1;
        }
        return null;
    }

    // --- Comment Operations ---
    public List<Comment> getComments(int postId) throws SQLException {
        return commentDAO.getCommentsByPostId(postId);
    }

    public void addComment(Comment comment) throws SQLException {
        commentDAO.addComment(comment);
    }

    // --- User Operations ---
    public User login(String username, String password) throws SQLException {
        User user = userDAO.getUserByUsername(username);
        if (user != null && user.getPassword().equals(password)) {
            return user;
        }
        return null;
    }

    public void register(User user) throws SQLException {
        userDAO.createUser(user);
    }
}
