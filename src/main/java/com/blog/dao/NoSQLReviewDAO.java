package com.blog.dao;

import com.blog.model.Review;
import com.blog.database.DBConnection;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class NoSQLReviewDAO {

    /**
     * Stores a review with flexible, unstructured data.
     * This fulfills the requirement of handling unstructured feedback.
     */
    public void addFlexibleReview(Review review) throws SQLException {
        String sql = "INSERT INTO Reviews (post_id, user_id, rating, comment, additional_data, created_at) VALUES (?, ?, ?, ?, ?::jsonb, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setInt(1, review.getPostId());
            pstmt.setInt(2, review.getUserId());
            pstmt.setInt(3, review.getRating());
            pstmt.setString(4, review.getComment());
            
            // Default unstructured data if none provided
            String jsonData = review.getAdditionalData() != null ? review.getAdditionalData() : "{}";
            pstmt.setString(5, jsonData);
            
            pstmt.setTimestamp(6, Timestamp.valueOf(LocalDateTime.now()));
            pstmt.executeUpdate();
            
            try (ResultSet rs = pstmt.getGeneratedKeys()) {
                if (rs.next()) review.setReviewId(rs.getInt(1));
            }
        }
    }

    public List<Review> getFlexibleReviews(int postId) throws SQLException {
        List<Review> reviews = new ArrayList<>();
        String sql = "SELECT r.*, u.username FROM Reviews r JOIN Users u ON r.user_id = u.user_id WHERE r.post_id = ? ORDER BY r.created_at DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, postId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Review rev = new Review();
                    rev.setReviewId(rs.getInt("review_id"));
                    rev.setPostId(rs.getInt("post_id"));
                    rev.setUserId(rs.getInt("user_id"));
                    rev.setUsername(rs.getString("username"));
                    rev.setRating(rs.getInt("rating"));
                    rev.setComment(rs.getString("comment"));
                    rev.setAdditionalData(rs.getString("additional_data")); 
                    rev.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
                    reviews.add(rev);
                }
            }
        }
        return reviews;
    }
}
