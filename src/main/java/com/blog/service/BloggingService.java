package com.blog.service;

import com.blog.util.PasswordHasher;
import com.blog.dao.*;
import com.blog.model.*;
import com.blog.cache.PostCache;
import com.blog.algorithms.PostSorter;
import com.blog.algorithms.PostSearch;
import com.blog.util.PerformanceTracker;

import java.sql.SQLException;
import java.util.*;

public class BloggingService {
    private final PostDAO postDAO = new PostDAO();
    private final UserDAO userDAO = new UserDAO();
    private final CommentDAO commentDAO = new CommentDAO();
    private final TagDAO tagDAO = new TagDAO();
    private final ReviewDAO reviewDAO = new ReviewDAO();
    private final PerformanceTracker perfTracker = new PerformanceTracker();

    // Performance Metrics
    private long cacheHits = 0;
    private long cacheMisses = 0;

    public BloggingService() {}

    public long getCacheHits() { return cacheHits; }
    public long getCacheMisses() { return cacheMisses; }
    public double getCacheHitRate() {
        long total = cacheHits + cacheMisses;
        return total == 0 ? 0 : (double) cacheHits / total;
    }

    // ========== POST OPERATIONS WITH CACHING ==========

    public List<Post> getAllPosts() throws SQLException {
        List<Post> posts = PostCache.getAll();
        if (posts == null) {
            perfTracker.start();
            posts = postDAO.getAllPosts();
            double time = perfTracker.stop();
            PerformanceTracker.log("Database fetch (All Posts)", time);
            
            PostCache.setAll(posts);
            cacheMisses++;
        } else {
            cacheHits++;
        }
        return posts;
    }

    public List<Post> getPostsByAuthor(int authorId) throws SQLException {
        return postDAO.getPostsByAuthor(authorId);
    }

    public Post getPost(int id) throws SQLException {
        Post post = PostCache.get(id);
        if (post != null) {
            cacheHits++;
            return post;
        }
        
        perfTracker.start();
        post = postDAO.getPostById(id);
        double time = perfTracker.stop();
        PerformanceTracker.log("Database fetch (Post " + id + ")", time);
        
        if (post != null) PostCache.put(post);
        cacheMisses++;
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
        PostCache.invalidate();
    }

    // ========== SEARCHING (DSA: Indexed Search) ==========

    public List<Post> searchPosts(String query) throws SQLException {
        // Linear search on cached data
        return PostSearch.keywordSearch(getAllPosts(), query);
    }

    public List<Post> searchByAuthor(String authorName) throws SQLException {
        return postDAO.searchByAuthor(authorName);
    }

    public List<Post> filterByTag(String tagName) throws SQLException {
        List<Integer> postIds = tagDAO.getPostIdsByTag(tagName);
        List<Post> result = new ArrayList<>();
        for (int id : postIds) {
            Post p = getPost(id);
            if (p != null) result.add(p);
        }
        return result;
    }

    // ========== SORTING (DSA: QuickSort) ==========

    public List<Post> getPostsSortedByDate(boolean ascending) throws SQLException {
        List<Post> posts = getAllPosts();
        PostSorter.sort(posts, "date", ascending);
        return posts;
    }

    public List<Post> getPostsSortedByTitle() throws SQLException {
        List<Post> posts = getAllPosts();
        perfTracker.start();
        PostSorter.quickSortByTitle(posts, 0, posts.size() - 1);
        double time = perfTracker.stop();
        PerformanceTracker.log("QuickSort (Title)", time);
        return posts;
    }

    public List<Post> getPostsSortedByPopularity() throws SQLException {
        List<Integer> sortedIds = reviewDAO.getPostIdsSortedByPopularity();
        return getSortedPostsFromIds(sortedIds);
    }

    public List<Post> getPostsSortedByCommentCount() throws SQLException {
        List<Integer> sortedIds = commentDAO.getPostIdsSortedByCommentCount();
        return getSortedPostsFromIds(sortedIds);
    }

    private List<Post> getSortedPostsFromIds(List<Integer> sortedIds) throws SQLException {
        List<Post> all = getAllPosts();
        Map<Integer, Post> postMap = new HashMap<>();
        for (Post p : all) postMap.put(p.getPostId(), p);

        List<Post> sorted = new ArrayList<>();
        for (int id : sortedIds) {
            if (postMap.containsKey(id)) sorted.add(postMap.get(id));
        }
        for (Post p : all) {
            if (!sorted.contains(p)) sorted.add(p);
        }
        return sorted;
    }

    // Binary Search (DSA requirement)
    public Post binarySearchPost(int id) throws SQLException {
        List<Post> posts = getAllPosts();
        posts.sort(Comparator.comparingInt(Post::getPostId));
        return PostSearch.binarySearchById(posts, id);
    }

    // ========== PAGINATION ==========
    public List<Post> getPostsPage(List<Post> all, int page, int pageSize) {
        int from = page * pageSize;
        int to = Math.min(from + pageSize, all.size());
        if (from >= all.size()) return new ArrayList<>();
        return new ArrayList<>(all.subList(from, to));
    }

    // ========== COMMENT OPERATIONS ==========
    public List<Comment> getComments(int postId) throws SQLException {
        return commentDAO.getCommentsByPostId(postId);
    }

    public void addComment(Comment comment) throws SQLException {
        commentDAO.addComment(comment);
    }

    public void deleteComment(int commentId) throws SQLException {
        commentDAO.deleteComment(commentId);
    }

    // ========== TAG OPERATIONS ==========
    public List<Tag> getAllTags() throws SQLException {
        return tagDAO.getAllTags();
    }

    public Tag createTag(String name) throws SQLException {
        return tagDAO.createTag(name);
    }

    public void addTagToPost(int postId, String tagName) throws SQLException {
        Tag tag = tagDAO.createTag(tagName);
        if (tag != null) tagDAO.addTagToPost(postId, tag.getTagId());
        invalidateCache();
    }

    public List<Tag> getTagsForPost(int postId) throws SQLException {
        return tagDAO.getTagsForPost(postId);
    }

    // ========== REVIEW OPERATIONS ==========
    public void addReview(Review review) throws SQLException {
        reviewDAO.addReview(review);
    }

    public List<Review> getReviews(int postId) throws SQLException {
        return reviewDAO.getReviewsByPostId(postId);
    }

    public double getAverageRating(int postId) throws SQLException {
        return reviewDAO.getAverageRating(postId);
    }

    public Post getPopularPost() throws SQLException {
        List<Post> sorted = getPostsSortedByPopularity();
        return sorted.isEmpty() ? null : sorted.get(0);
    }

    // ========== USER OPERATIONS ==========
    public User login(String username, String password) throws SQLException {
        User user = userDAO.getUserByUsername(username);
        if (user != null && PasswordHasher.checkPassword(password, user.getPassword())) {
            return user;
        }
        return null;
    }

    public void register(User user) throws SQLException {
        userDAO.createUser(user);
    }
}
