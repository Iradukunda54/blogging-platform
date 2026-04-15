package com.blog.dao;

import com.blog.model.Review;
import com.blog.database.DBConnection;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ReviewDAO {

    public void addReview(Review review) throws SQLException {
        String sql = "INSERT INTO Reviews (post_id, user_id, rating, comment, created_at) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setInt(1, review.getPostId());
            pstmt.setInt(2, review.getUserId());
            pstmt.setInt(3, review.getRating());
            pstmt.setString(4, review.getComment());
            pstmt.setTimestamp(5, Timestamp.valueOf(LocalDateTime.now()));
            pstmt.executeUpdate();
            try (ResultSet rs = pstmt.getGeneratedKeys()) {
                if (rs.next()) review.setReviewId(rs.getInt(1));
            }
        }
    }

    public List<Review> getReviewsByPostId(int postId) throws SQLException {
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
                    rev.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
                    reviews.add(rev);
                }
            }
        }
        return reviews;
    }

    public double getAverageRating(int postId) throws SQLException {
        String sql = "SELECT AVG(rating) FROM Reviews WHERE post_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, postId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) return rs.getDouble(1);
            }
        }
        return 0.0;
    }

    // Returns list of post_ids sorted by average rating descending
    public List<Integer> getPostIdsSortedByPopularity() throws SQLException {
        List<Integer> ids = new ArrayList<>();
        String sql = "SELECT post_id, AVG(rating) AS avg_rating FROM Reviews GROUP BY post_id ORDER BY avg_rating DESC";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) ids.add(rs.getInt("post_id"));
        }
        return ids;
    }
}
