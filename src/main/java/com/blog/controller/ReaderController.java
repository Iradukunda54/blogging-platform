package com.blog.controller;

import com.blog.model.*;
import com.blog.service.BloggingService;
import com.blog.ui.MainApp;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import java.sql.SQLException;
import java.util.List;

public class ReaderController implements DashboardController {

    private final BloggingService service = new BloggingService();
    private User currentUser;
    private Post selectedPost;
    private List<Post> currentPosts;
    private int currentPage = 0;
    private static final int PAGE_SIZE = 5;

    @FXML private TextField searchField;
    @FXML private Label feedStatusLabel;
    @FXML private ComboBox<String> searchTypeBox;
    @FXML private ComboBox<String> sortComboBox;
    @FXML private ComboBox<String> tagFilterBox;
    @FXML private VBox postContainer;
    @FXML private Label pageLabel;
    @FXML private Label perfLabel;

    // Details
    @FXML private Label detailTitle;
    @FXML private Label detailMeta;
    @FXML private TextArea detailContent;
    @FXML private Label avgRatingLabel;
    @FXML private Label tagsLabel;
    @FXML private VBox commentContainer;
    @FXML private VBox reviewContainer;
    @FXML private TextField commentInput;
    @FXML private ComboBox<Integer> ratingBox;

    @Override
    public void setUserSession(User user) {
        this.currentUser = user;
        initializeUI();
    }

    private void initializeUI() {
        sortComboBox.getItems().addAll("Newest", "Oldest", "Popularity", "Most Commented");
        sortComboBox.getSelectionModel().selectFirst();
        
        searchTypeBox.getItems().addAll("Keyword", "Author", "Tag");
        searchTypeBox.getSelectionModel().selectFirst();
        
        ratingBox.getItems().addAll(1, 2, 3, 4, 5);
        ratingBox.getSelectionModel().select(4);

        loadAllPosts();
        loadTags();
    }

    private void loadTags() {
        try {
            tagFilterBox.getItems().clear();
            tagFilterBox.getItems().add("All Tags");
            service.getAllTags().forEach(t -> tagFilterBox.getItems().add(t.getName()));
            tagFilterBox.getSelectionModel().selectFirst();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    @FXML
    public void loadAllPosts() {
        try {
            long start = System.currentTimeMillis();
            currentPosts = service.getAllPosts();
            long elapsed = System.currentTimeMillis() - start;
            perfLabel.setText("Fetched in " + elapsed + " ms");
            currentPage = 0;
            renderPage();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    private void renderPage() {
        List<Post> page = service.getPostsPage(currentPosts, currentPage, PAGE_SIZE);
        postContainer.getChildren().clear();
        for (Post post : page) {
            postContainer.getChildren().add(buildPostCard(post));
        }
        int totalPages = (int) Math.ceil((double) currentPosts.size() / PAGE_SIZE);
        pageLabel.setText("Page " + (currentPage + 1) + " / " + Math.max(1, totalPages));
    }

    private VBox buildPostCard(Post post) {
        VBox card = new VBox(5);
        card.setStyle("-fx-background-color:#1e1e2e; -fx-padding:15; -fx-background-radius:8; -fx-cursor:hand;");
        Label title = new Label(post.getTitle());
        title.setStyle("-fx-text-fill:#00adb5; -fx-font-size:16; -fx-font-weight:bold;");
        Label meta = new Label("By " + post.getAuthorName() + " | " + post.getCreatedAt().toLocalDate());
        meta.setStyle("-fx-text-fill:#888; -fx-font-size:11;");
        card.getChildren().addAll(title, meta);
        card.setOnMouseClicked(e -> showPostDetail(post));
        return card;
    }

    private void showPostDetail(Post post) {
        this.selectedPost = post;
        detailTitle.setText(post.getTitle());
        detailMeta.setText("By " + post.getAuthorName() + " on " + post.getCreatedAt().toLocalDate());
        detailContent.setText(post.getContent());
        
        loadPostTags();
        loadComments();
        loadReviews();
    }

    private void loadPostTags() {
        try {
            List<Tag> tags = service.getTagsForPost(selectedPost.getPostId());
            if (tags.isEmpty()) {
                tagsLabel.setText("None");
            } else {
                StringBuilder sb = new StringBuilder();
                for (Tag t : tags) {
                    if (sb.length() > 0) sb.append(", ");
                    sb.append("#").append(t.getName());
                }
                tagsLabel.setText(sb.toString());
            }
        } catch (SQLException e) {
            e.printStackTrace();
            tagsLabel.setText("Error loading tags");
        }
    }

    private void loadComments() {
        try {
            List<Comment> comments = service.getComments(selectedPost.getPostId());
            commentContainer.getChildren().clear();
            for (Comment c : comments) {
                Label l = new Label(c.getUsername() + ": " + c.getContent());
                l.setStyle("-fx-text-fill:white; -fx-padding:5; -fx-background-color:#1a1a2e; -fx-background-radius:5;");
                l.setWrapText(true);
                commentContainer.getChildren().add(l);
            }
        } catch (SQLException e) { e.printStackTrace(); }
    }

    private void loadReviews() {
        try {
            List<Review> reviews = service.getReviews(selectedPost.getPostId());
            reviewContainer.getChildren().clear();
            double avg = service.getAverageRating(selectedPost.getPostId());
            avgRatingLabel.setText(String.format("⭐ %.1f", avg));
            
            for (Review r : reviews) {
                Label l = new Label("⭐ " + r.getRating() + " - " + r.getComment());
                l.setStyle("-fx-text-fill:#ccc; -fx-padding:3;");
                reviewContainer.getChildren().add(l);
            }
        } catch (SQLException e) { e.printStackTrace(); }
    }

    @FXML public void handleSearch() { 
        String query = searchField.getText().trim();
        String type = (searchTypeBox != null) ? searchTypeBox.getValue() : "Keyword";
        System.out.println("Reader Searching for: " + query + " (Type: " + type + ")");
        if (query.isEmpty()) { loadAllPosts(); return; }
        
        try {
            if ("Author".equals(type)) currentPosts = service.searchByAuthor(query);
            else if ("Tag".equals(type)) currentPosts = service.filterByTag(query);
            else currentPosts = service.searchPosts(query);
            
            System.out.println("Search results for reader: " + currentPosts.size());
            if (feedStatusLabel != null) {
                feedStatusLabel.setText("Search: '" + query + "' (" + currentPosts.size() + " matches)");
            }
            currentPage = 0;
            renderPage();
        } catch (SQLException e) { e.printStackTrace(); }
    }
    @FXML public void handleSort() { 
        handleSortLogic(); 
    }
    
    private void handleSortLogic() {
        String sel = sortComboBox.getValue();
        try {
            if ("Newest".equals(sel)) currentPosts = service.getPostsSortedByDate(false);
            else if ("Oldest".equals(sel)) currentPosts = service.getPostsSortedByDate(true);
            else if ("Popularity".equals(sel)) currentPosts = service.getPostsSortedByPopularity();
            else if ("Most Commented".equals(sel)) currentPosts = service.getPostsSortedByCommentCount();
            currentPage = 0;
            renderPage();
        } catch (SQLException e) { e.printStackTrace(); }
    }
    @FXML public void handleTagFilter() { 
        String tag = tagFilterBox.getValue();
        if (tag == null || "All Tags".equals(tag)) { loadAllPosts(); return; }
        try {
            currentPosts = service.filterByTag(tag);
            currentPage = 0;
            renderPage();
        } catch (SQLException e) { e.printStackTrace(); }
    }
    @FXML public void handleAddComment() { 
        if (selectedPost == null) return;
        String content = commentInput.getText().trim();
        if (content.isEmpty()) return;
        try {
            Comment c = new Comment();
            c.setPostId(selectedPost.getPostId());
            c.setUserId(currentUser != null ? currentUser.getUserId() : 2);
            c.setContent(content);
            service.addComment(c);
            
            commentInput.clear();
            loadComments(); // Refresh comments specifically
            
            System.out.println("Comment added by user: " + (currentUser != null ? currentUser.getUsername() : "Guest"));
        } catch (SQLException e) { 
            e.printStackTrace(); 
        }
    }
    @FXML public void handleAddReview() { 
        if (selectedPost == null) return;
        Integer rating = ratingBox.getValue();
        if (rating == null) return;
        try {
            Review r = new Review();
            r.setPostId(selectedPost.getPostId());
            r.setUserId(currentUser != null ? currentUser.getUserId() : 2);
            r.setRating(rating);
            r.setComment("Reader review");
            service.addReview(r);
            showPostDetail(selectedPost);
        } catch (SQLException e) { e.printStackTrace(); }
    }
    @FXML public void handlePrevPage() { if (currentPage > 0) { currentPage--; renderPage(); } }
    @FXML public void handleNextPage() { 
        int totalPages = (int) Math.ceil((double) currentPosts.size() / PAGE_SIZE);
        if (currentPage < totalPages - 1) { currentPage++; renderPage(); } 
    }

    @FXML
    public void handleLogout() {
        try {
            FXMLLoader loader = new FXMLLoader(MainApp.class.getResource("LoginView.fxml"));
            Stage stage = (Stage) searchField.getScene().getWindow();
            stage.setScene(new Scene(loader.load(), 500, 450));
            stage.setTitle("SmartBlog - Login");
        } catch (Exception e) { e.printStackTrace(); }
    }
}
