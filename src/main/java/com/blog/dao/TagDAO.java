package com.blog.dao;

import com.blog.model.Tag;
import com.blog.database.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TagDAO {

    public Tag createTag(String name) throws SQLException {
        String sql = "INSERT INTO Tags (name) VALUES (?) ON CONFLICT (name) DO NOTHING";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, name);
            pstmt.executeUpdate();
            // Get the tag id (whether newly inserted or existing)
        }
        return getTagByName(name);
    }

    public Tag getTagByName(String name) throws SQLException {
        String sql = "SELECT * FROM Tags WHERE name = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, name);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) return mapTag(rs);
            }
        }
        return null;
    }

    public List<Tag> getAllTags() throws SQLException {
        List<Tag> tags = new ArrayList<>();
        String sql = "SELECT * FROM Tags ORDER BY name";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) tags.add(mapTag(rs));
        }
        return tags;
    }

    public List<Tag> getTagsForPost(int postId) throws SQLException {
        List<Tag> tags = new ArrayList<>();
        String sql = "SELECT t.* FROM Tags t JOIN PostTags pt ON t.tag_id = pt.tag_id WHERE pt.post_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, postId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) tags.add(mapTag(rs));
            }
        }
        return tags;
    }

    public void addTagToPost(int postId, int tagId) throws SQLException {
        String sql = "INSERT INTO PostTags (post_id, tag_id) VALUES (?, ?) ON CONFLICT DO NOTHING";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, postId);
            pstmt.setInt(2, tagId);
            pstmt.executeUpdate();
        }
    }

    public List<Integer> getPostIdsByTag(String tagName) throws SQLException {
        List<Integer> ids = new ArrayList<>();
        String sql = "SELECT pt.post_id FROM PostTags pt JOIN Tags t ON pt.tag_id = t.tag_id WHERE LOWER(t.name) = LOWER(?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, tagName);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) ids.add(rs.getInt("post_id"));
            }
        }
        return ids;
    }

    private Tag mapTag(ResultSet rs) throws SQLException {
        return new Tag(rs.getInt("tag_id"), rs.getString("name"));
    }
}
