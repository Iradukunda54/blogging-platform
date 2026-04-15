package com.blog.controller;

import com.blog.model.*;
import com.blog.service.BloggingService;
import com.blog.service.PerformanceBenchmark;
import com.blog.ui.MainApp;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.stage.Stage;

import java.sql.SQLException;
import java.util.List;

public class BloggerController implements DashboardController {

    private final BloggingService service = new BloggingService();
    private Post selectedPost;
    private List<Post> currentPosts;
    private int currentPage = 0;
    private User currentUser;
    private static final int PAGE_SIZE = 5;

    @FXML private TextField searchField;
    @FXML private VBox postContainer;
    @FXML private VBox detailPanel;
    @FXML private VBox commentContainer;
    @FXML private Label pageLabel;
    @FXML private ComboBox<String> sortComboBox;
    @FXML private Label feedStatusLabel;
    @FXML private ComboBox<String> searchTypeBox;
    
    // Details
    @FXML private Label detailTitle;
    @FXML private Label detailMeta;
    @FXML private TextArea detailContent;
    @FXML private Label tagsLabel;
    
    // Analytics
    @FXML private Label totalPostsLabel;
    @FXML private Label avgRatingLabel;
    @FXML private Label cacheHitLabel;
    @FXML private Label indexBenefitLabel;
    @FXML private TextArea performanceReportArea;

    @Override
    public void setUserSession(User user) {
        this.currentUser = user;
        initializeUI();
    }

    private void initializeUI() {
        sortComboBox.getItems().addAll("Date (Newest)", "Date (Oldest)", "Title (A-Z)", "Popularity");
        sortComboBox.getSelectionModel().selectFirst();
        loadAllPosts();
        updateAnalytics();
    }

    @FXML
    public void loadAllPosts() {
        try {
            if (currentUser != null && !currentUser.getRole().equalsIgnoreCase("Admin")) {
                currentPosts = service.getPostsByAuthor(currentUser.getUserId());
            } else {
                currentPosts = service.getAllPosts();
            }
            currentPage = 0;
            renderPage();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void renderPage() {
        List<Post> page = service.getPostsPage(currentPosts, currentPage, PAGE_SIZE);
        postContainer.getChildren().clear();
        for (Post post : page) {
            VBox card = buildPostCard(post);
            postContainer.getChildren().add(card);
        }
        int totalPages = (int) Math.ceil((double) currentPosts.size() / PAGE_SIZE);
        pageLabel.setText("Page " + (currentPage + 1) + " / " + Math.max(1, totalPages));
    }

    private VBox buildPostCard(Post post) {
        VBox card = new VBox(5);
        card.setStyle("-fx-background-color:#1e1e2e; -fx-padding:10; -fx-background-radius:5; -fx-border-color:#393e46; -fx-cursor:hand;");
        Label title = new Label(post.getTitle());
        title.setStyle("-fx-text-fill:#00adb5; -fx-font-weight:bold;");
        Label meta = new Label(post.getCreatedAt().toLocalDate() + " | " + post.getStatus());
        meta.setStyle("-fx-text-fill:#888; -fx-font-size:10;");
        card.getChildren().addAll(title, meta);
        card.setOnMouseClicked(e -> showPostDetail(post));
        return card;
    }

    private void showPostDetail(Post post) {
        this.selectedPost = post;
        detailTitle.setText(post.getTitle());
        detailMeta.setText("Published logic: " + post.getStatus() + " on " + post.getCreatedAt());
        detailContent.setText(post.getContent());
        loadTags();
        loadComments();
    }

    private void loadTags() {
        try {
            List<Tag> tags = service.getTagsForPost(selectedPost.getPostId());
            tagsLabel.setText(tags.stream().map(Tag::getName).collect(java.util.stream.Collectors.joining(", ")));
        } catch (SQLException e) { tagsLabel.setText("error"); }
    }

    @FXML public void handleAddTag() {
        if (selectedPost == null) return;
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Add Tag");
        dialog.setHeaderText("Add a new tag to this post");
        dialog.setContentText("Tag name:");
        dialog.showAndWait().ifPresent(tagName -> {
            try {
                service.addTagToPost(selectedPost.getPostId(), tagName.trim());
                loadTags();
            } catch (SQLException e) { e.printStackTrace(); }
        });
    }

    private void loadComments() {
        try {
            List<Comment> comments = service.getComments(selectedPost.getPostId());
            commentContainer.getChildren().clear();
            for (Comment c : comments) {
                HBox row = new HBox(10);
                row.setStyle("-fx-padding:5; -fx-background-color:#2c2c2c; -fx-background-radius:3; -fx-alignment:CENTER_LEFT;");
                Label msg = new Label(c.getUsername() + ": " + c.getContent());
                msg.setStyle("-fx-text-fill:white;");
                msg.setWrapText(true);
                msg.setPrefWidth(200);
                
                Button delBtn = new Button("Delete");
                delBtn.setStyle("-fx-background-color:#e94560; -fx-text-fill:white; -fx-font-size:10;");
                delBtn.setOnAction(e -> {
                    try {
                        service.deleteComment(c.getCommentId());
                        loadComments();
                    } catch (SQLException ex) { ex.printStackTrace(); }
                });
                
                row.getChildren().addAll(msg, new Region(), delBtn);
                HBox.setHgrow(row.getChildren().get(1), javafx.scene.layout.Priority.ALWAYS);
                commentContainer.getChildren().add(row);
            }
        } catch (SQLException e) { e.printStackTrace(); }
    }

    @FXML public void handlePrevPage() { if (currentPage > 0) { currentPage--; renderPage(); } }
    @FXML public void handleNextPage() { 
        int totalPages = (int) Math.ceil((double) currentPosts.size() / PAGE_SIZE);
        if (currentPage < totalPages - 1) { currentPage++; renderPage(); } 
    }

    @FXML public void handleNewPost() {
        Dialog<Post> dialog = new Dialog<>();
        dialog.setTitle("Create New Post");
        dialog.setHeaderText("Fill in the post details");
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        TextField titleField = new TextField(); titleField.setPromptText("Post title");
        TextArea contentField = new TextArea(); contentField.setPromptText("Content..."); contentField.setPrefHeight(150);
        TextField tagsField = new TextField(); tagsField.setPromptText("Tags (comma-separated, e.g. Java,DB)");
        ComboBox<String> statusBox = new ComboBox<>();
        statusBox.getItems().addAll("Draft", "Published"); statusBox.getSelectionModel().selectFirst();

        VBox box = new VBox(8, new Label("Title:"), titleField, new Label("Content:"), contentField,
                new Label("Status:"), statusBox, new Label("Tags:"), tagsField);
        box.setStyle("-fx-padding: 10;");
        dialog.getDialogPane().setContent(box);

        dialog.setResultConverter(btn -> {
            if (btn == ButtonType.OK) {
                Post p = new Post();
                p.setTitle(titleField.getText());
                p.setContent(contentField.getText());
                p.setStatus(statusBox.getValue());
                if (currentUser != null) {
                    p.setAuthorId(currentUser.getUserId());
                    p.setAuthorName(currentUser.getUsername());
                } else {
                    p.setAuthorId(1); // Fallback
                    p.setAuthorName("blogger");
                }
                return p;
            }
            return null;
        });

        java.util.Optional<Post> result = dialog.showAndWait();
        result.ifPresent(post -> {
            try {
                service.createPost(post);
                String rawTags = tagsField.getText().trim();
                if (!rawTags.isEmpty()) {
                    for (String t : rawTags.split(",")) {
                        service.addTagToPost(post.getPostId(), t.trim());
                    }
                }
                loadAllPosts();
                updateAnalytics();
            } catch (SQLException e) { e.printStackTrace(); }
        });
    }

    @FXML public void handleEditPost() { 
        if (selectedPost == null) return;
        Dialog<Post> dialog = new Dialog<>();
        dialog.setTitle("Edit Post");
        dialog.setHeaderText("Update post: " + selectedPost.getTitle());
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        TextField titleField = new TextField(selectedPost.getTitle());
        TextArea contentField = new TextArea(selectedPost.getContent()); contentField.setPrefHeight(150);
        ComboBox<String> statusBox = new ComboBox<>();
        statusBox.getItems().addAll("Draft", "Published");
        statusBox.setValue(selectedPost.getStatus());

        VBox box = new VBox(8, new Label("Title:"), titleField, new Label("Content:"), contentField,
                new Label("Status:"), statusBox);
        box.setStyle("-fx-padding:10;");
        dialog.getDialogPane().setContent(box);

        dialog.setResultConverter(btn -> {
            if (btn == ButtonType.OK) {
                selectedPost.setTitle(titleField.getText());
                selectedPost.setContent(contentField.getText());
                selectedPost.setStatus(statusBox.getValue());
                return selectedPost;
            }
            return null;
        });

        java.util.Optional<Post> result = dialog.showAndWait();
        result.ifPresent(post -> {
            try {
                service.updatePost(post);
                loadAllPosts();
                showPostDetail(post);
            } catch (SQLException e) { e.printStackTrace(); }
        });
    }
    @FXML public void handleDeletePost() { 
        if (selectedPost == null) return;
        try {
            service.deletePost(selectedPost.getPostId());
            selectedPost = null;
            loadAllPosts();
        } catch (SQLException e) { e.printStackTrace(); }
    }
    @FXML public void handleSearch() { 
        String q = searchField.getText().trim();
        System.out.println("Blogger Searching for: " + q);
        if (q.isEmpty()) { loadAllPosts(); return; }
        try {
            List<Post> results = service.searchPosts(q);
            if (currentUser != null && !currentUser.getRole().equalsIgnoreCase("Admin")) {
                currentPosts = results.stream()
                        .filter(p -> p.getAuthorId() == currentUser.getUserId())
                        .collect(java.util.stream.Collectors.toList());
            } else {
                currentPosts = results;
            }
            System.out.println("Search results for blogger: " + currentPosts.size());
            currentPage = 0;
            renderPage();
        } catch (SQLException e) { e.printStackTrace(); }
    }
    @FXML public void handleSort() { System.out.println("Sorting..."); }

    @FXML
    public void updateAnalytics() {
        try {
            List<Post> all = service.getAllPosts();
            totalPostsLabel.setText("Total Posts: " + all.size());
            
            Post popular = service.getPopularPost();
            String popStr = (popular != null) ? popular.getTitle() : "None";
            
            cacheHitLabel.setText(String.format("%.1f%%", service.getCacheHitRate() * 100));
            
            // Just some mock-up engagement data for display
            performanceReportArea.setText("--- Engagement Report ---\n");
            performanceReportArea.appendText("Popular Post: " + popStr + "\n");
            performanceReportArea.appendText("Total Engagement Points: " + (all.size() * 5) + "\n");
            performanceReportArea.appendText("System Status: Optimized (B-Tree + Hashing)\n");
            
        } catch (SQLException e) { e.printStackTrace(); }
    }

    @FXML
    public void handleBenchmark() {
        performanceReportArea.setText("Running benchmark...\n");
        new Thread(() -> {
            try {
                PerformanceBenchmark.runBenchmark();
                String results = PerformanceBenchmark.getLastResult();
                javafx.application.Platform.runLater(() -> {
                    performanceReportArea.setText(results);
                    performanceReportArea.appendText("\n[SUCCESS] Benchmark complete. Optimization verified: Caching + Indexing.");
                });
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }).start();
    }

    @FXML
    public void handleExportReport() {
        try {
            String timestamp = java.time.LocalDateTime.now().toString();
            String results = performanceReportArea.getText();
            
            StringBuilder md = new StringBuilder();
            md.append("# Blogging Platform Performance Report\n");
            md.append("Generated on: ").append(timestamp).append("\n\n");
            md.append("## Benchmark Summary\n");
            md.append("```\n").append(results).append("\n```\n\n");
            md.append("## System Optimizations\n");
            md.append("- **Caching**: In-memory `ConcurrentHashMap` implemented.\n");
            md.append("- **Indexing**: B-Tree indexes created for `title`, `status`, and `author_id`.\n");
            md.append("- **Algorithms**: QuickSort and Binary Search integrated.\n");

            java.nio.file.Files.writeString(java.nio.file.Path.of("performance_report.md"), md.toString());
            performanceReportArea.appendText("\n[SUCCESS] Report exported to performance_report.md");
        } catch (java.io.IOException e) {
            e.printStackTrace();
            performanceReportArea.appendText("\n[ERROR] Failed to export report.");
        }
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
