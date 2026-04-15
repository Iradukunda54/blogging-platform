package com.blog.controller;

import com.blog.model.*;
import com.blog.service.BloggingService;
import com.blog.service.PerformanceBenchmark;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class MainController {

    // ===== FXML BINDINGS =====
    @FXML private TextField searchField;
    @FXML private ComboBox<String> searchTypeBox;
    @FXML private VBox postContainer;
    @FXML private Label statsLabel;
    @FXML private Label cacheStatusLabel;
    @FXML private ComboBox<String> sortComboBox;
    @FXML private ComboBox<String> tagFilterBox;

    // Detail panel
    @FXML private Label detailTitle;
    @FXML private Label detailMeta;
    @FXML private TextArea detailContent;
    @FXML private Label tagsLabel;
    @FXML private Label avgRatingLabel;
    @FXML private Label pageLabel;

    // Comments & Reviews
    @FXML private VBox commentContainer;
    @FXML private VBox reviewContainer;
    @FXML private TextArea commentInput;
    @FXML private ComboBox<Integer> ratingBox;

    // ===== STATE =====
    private final BloggingService service = new BloggingService();
    private Post selectedPost;
    private List<Post> currentPosts;
    private int currentPage = 0;
    private static final int PAGE_SIZE = 5;

    // ===== INIT =====
    public void initialize() {
        sortComboBox.getItems().addAll("Date (Newest)", "Date (Oldest)", "Title (A-Z)", "Popularity");
        sortComboBox.getSelectionModel().selectFirst();

        searchTypeBox.getItems().addAll("Keyword", "Author", "Tag");
        searchTypeBox.getSelectionModel().selectFirst();

        ratingBox.getItems().addAll(1, 2, 3, 4, 5);
        ratingBox.getSelectionModel().select(4); // default 5

        loadTagFilterOptions();
        loadAllPosts();
    }

    private void loadTagFilterOptions() {
        try {
            tagFilterBox.getItems().clear();
            tagFilterBox.getItems().add("All Tags");
            service.getAllTags().forEach(t -> tagFilterBox.getItems().add(t.getName()));
            tagFilterBox.getSelectionModel().selectFirst();
        } catch (SQLException e) {
            showError("Tag Load Error", e.getMessage());
        }
    }

    // ===== POST LISTING =====
    @FXML
    public void loadAllPosts() {
        try {
            long start = System.currentTimeMillis();
            currentPosts = service.getAllPosts();
            long elapsed = System.currentTimeMillis() - start;
            currentPage = 0;
            renderPage();
            statsLabel.setText("Posts: " + currentPosts.size());
            cacheStatusLabel.setText("Fetched in " + elapsed + " ms");
        } catch (SQLException e) {
            showError("Load Error", e.getMessage());
        }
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

    // ===== PAGINATION =====
    @FXML
    public void handleNextPage() {
        if (currentPosts == null) return;
        int totalPages = (int) Math.ceil((double) currentPosts.size() / PAGE_SIZE);
        if (currentPage < totalPages - 1) { currentPage++; renderPage(); }
    }

    @FXML
    public void handlePrevPage() {
        if (currentPage > 0) { currentPage--; renderPage(); }
    }

    // ===== SEARCHING =====
    @FXML
    public void handleSearch() {
        String query = searchField.getText().trim();
        String type = searchTypeBox.getValue();
        if (query.isEmpty()) { loadAllPosts(); return; }
        try {
            long start = System.currentTimeMillis();
            if ("Author".equals(type)) {
                currentPosts = service.searchByAuthor(query);
            } else if ("Tag".equals(type)) {
                currentPosts = service.filterByTag(query);
            } else {
                currentPosts = service.searchPosts(query);
            }
            long elapsed = System.currentTimeMillis() - start;
            currentPage = 0;
            renderPage();
            statsLabel.setText("Results: " + currentPosts.size());
            cacheStatusLabel.setText("Search done in " + elapsed + " ms");
        } catch (SQLException e) {
            showError("Search Error", e.getMessage());
        }
    }

    // ===== SORTING =====
    @FXML
    public void handleSort() {
        String sel = sortComboBox.getValue();
        try {
            if ("Date (Newest)".equals(sel)) currentPosts = service.getPostsSortedByDate(false);
            else if ("Date (Oldest)".equals(sel)) currentPosts = service.getPostsSortedByDate(true);
            else if ("Title (A-Z)".equals(sel)) currentPosts = service.getPostsSortedByTitle();
            else if ("Popularity".equals(sel)) currentPosts = service.getPostsSortedByPopularity();
            currentPage = 0;
            renderPage();
        } catch (SQLException e) {
            showError("Sort Error", e.getMessage());
        }
    }

    // ===== FILTER BY TAG =====
    @FXML
    public void handleTagFilter() {
        String tag = tagFilterBox.getValue();
        if (tag == null || "All Tags".equals(tag)) { loadAllPosts(); return; }
        try {
            currentPosts = service.filterByTag(tag);
            currentPage = 0;
            renderPage();
            statsLabel.setText("Posts tagged '" + tag + "': " + currentPosts.size());
        } catch (SQLException e) {
            showError("Filter Error", e.getMessage());
        }
    }

    // ===== NEW POST =====
    @FXML
    public void handleNewPost() {
        Dialog<Post> dialog = new Dialog<>();
        dialog.setTitle("Create New Post");
        dialog.setHeaderText("Fill in the post details");
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        TextField titleField = new TextField(); titleField.setPromptText("Post title");
        TextArea contentField = new TextArea(); contentField.setPromptText("Content..."); contentField.setPrefHeight(150);
        TextField tagsField = new TextField(); tagsField.setPromptText("Tags (comma-separated, e.g. Java,Database)");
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
                p.setAuthorId(1);
                p.setAuthorName("admin");
                return p;
            }
            return null;
        });

        Optional<Post> result = dialog.showAndWait();
        result.ifPresent(post -> {
            try {
                service.createPost(post);
                // Handle tags
                String rawTags = tagsField.getText().trim();
                if (!rawTags.isEmpty()) {
                    for (String t : rawTags.split(",")) {
                        service.addTagToPost(post.getPostId(), t.trim());
                    }
                }
                loadAllPosts();
                loadTagFilterOptions();
                showInfo("Post Created", "\"" + post.getTitle() + "\" was published successfully!");
            } catch (SQLException e) {
                showError("Creation Error", e.getMessage());
            }
        });
    }

    // ===== EDIT POST =====
    @FXML
    public void handleEditPost() {
        if (selectedPost == null) { showError("No Selection", "Please click a post first."); return; }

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

        Optional<Post> result = dialog.showAndWait();
        result.ifPresent(post -> {
            try {
                service.updatePost(post);
                loadAllPosts();
                showSelectedPostDetail(post);
                showInfo("Updated", "Post updated successfully!");
            } catch (SQLException e) {
                showError("Update Error", e.getMessage());
            }
        });
    }

    // ===== DELETE POST =====
    @FXML
    public void handleDeletePost() {
        if (selectedPost == null) { showError("No Selection", "Please click a post first."); return; }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Delete Post");
        confirm.setContentText("Delete \"" + selectedPost.getTitle() + "\"? This cannot be undone.");
        confirm.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.OK) {
                try {
                    service.deletePost(selectedPost.getPostId());
                    selectedPost = null;
                    detailTitle.setText("Select a post to view details");
                    detailMeta.setText(""); detailContent.setText(""); tagsLabel.setText("");
                    loadAllPosts();
                    showInfo("Deleted", "Post deleted.");
                } catch (SQLException e) {
                    showError("Delete Error", e.getMessage());
                }
            }
        });
    }

    // ===== COMMENTS =====
    @FXML
    public void handleAddComment() {
        if (selectedPost == null) { showError("No Post Selected", "Click a post first."); return; }
        String text = commentInput.getText().trim();
        if (text.isEmpty()) return;
        try {
            Comment c = new Comment();
            c.setPostId(selectedPost.getPostId());
            c.setUserId(1);
            c.setContent(text);
            service.addComment(c);
            commentInput.clear();
            loadComments(selectedPost.getPostId());
        } catch (SQLException e) {
            showError("Comment Error", e.getMessage());
        }
    }

    private void loadComments(int postId) {
        try {
            List<Comment> comments = service.getComments(postId);
            commentContainer.getChildren().clear();
            if (comments.isEmpty()) {
                commentContainer.getChildren().add(new Label("No comments yet. Be the first!"));
                return;
            }
            for (Comment c : comments) {
                VBox card = new VBox(3);
                card.setStyle("-fx-background-color:#2c2c2c; -fx-padding:8; -fx-background-radius:5;");
                Label author = new Label((c.getUsername() != null ? c.getUsername() : "User") + ":");
                author.setStyle("-fx-font-weight:bold; -fx-text-fill:#00adb5;");
                Label content = new Label(c.getContent());
                content.setWrapText(true);
                card.getChildren().addAll(author, content);
                commentContainer.getChildren().add(card);
            }
        } catch (SQLException e) {
            showError("Comment Load Error", e.getMessage());
        }
    }

    // ===== REVIEWS =====
    @FXML
    public void handleAddReview() {
        if (selectedPost == null) { showError("No Post Selected", "Click a post first."); return; }
        Integer rating = ratingBox.getValue();
        if (rating == null) { showError("No Rating", "Please select a rating 1-5."); return; }
        try {
            Review rev = new Review();
            rev.setPostId(selectedPost.getPostId());
            rev.setUserId(1);
            rev.setRating(rating);
            rev.setComment("Rated " + rating + " star(s).");
            service.addReview(rev);
            loadReviews(selectedPost.getPostId());
            double avg = service.getAverageRating(selectedPost.getPostId());
            avgRatingLabel.setText(String.format("Avg: %.1f ⭐", avg));
            showInfo("Review Submitted", "You rated this post " + rating + " star(s)!");
        } catch (SQLException e) {
            showError("Review Error", e.getMessage());
        }
    }

    private void loadReviews(int postId) {
        try {
            List<Review> reviews = service.getReviews(postId);
            reviewContainer.getChildren().clear();
            if (reviews.isEmpty()) {
                reviewContainer.getChildren().add(new Label("No reviews yet."));
                return;
            }
            for (Review r : reviews) {
                VBox card = new VBox(3);
                card.setStyle("-fx-background-color:#2c2c2c; -fx-padding:8; -fx-background-radius:5;");
                Label stars = new Label("⭐".repeat(r.getRating()) + " (" + r.getRating() + "/5)");
                stars.setStyle("-fx-text-fill:#f5c518; -fx-font-weight:bold;");
                Label reviewer = new Label("- " + (r.getUsername() != null ? r.getUsername() : "User"));
                reviewer.setStyle("-fx-text-fill:#888; -fx-font-size:11;");
                card.getChildren().addAll(stars, reviewer);
                reviewContainer.getChildren().add(card);
            }
        } catch (SQLException e) {
            showError("Review Load Error", e.getMessage());
        }
    }

    // ===== BENCHMARK =====
    @FXML
    public void handleBenchmark() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Performance Benchmark");
        alert.setHeaderText("Running benchmark... check console for results");
        alert.setContentText("The benchmark will measure:\n" +
                "1. Search without index\n" +
                "2. Search with index\n" +
                "3. Fetch with caching\n\n" +
                "Results are also printed to the terminal.");
        alert.showAndWait();
        new Thread(() -> {
            try {
                PerformanceBenchmark.runBenchmark();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }).start();
    }

    // ===== UI HELPERS =====
    private VBox buildPostCard(Post post) {
        VBox card = new VBox(5);
        card.getStyleClass().add("post-card");
        card.setStyle("-fx-background-color:#1e1e2e; -fx-padding:14; -fx-background-radius:8; -fx-border-color:#393e46; -fx-border-radius:8;");

        Label title = new Label(post.getTitle());
        title.setStyle("-fx-font-size:16; -fx-font-weight:bold; -fx-text-fill:#00adb5;");

        Label meta = new Label("By " + post.getAuthorName() + "  |  " + post.getCreatedAt().toLocalDate()
                + "  |  " + post.getStatus());
        meta.setStyle("-fx-font-size:11; -fx-text-fill:#888;");

        // Preview (first 120 chars)
        String preview = post.getContent() != null && post.getContent().length() > 120
                ? post.getContent().substring(0, 120) + "..." : post.getContent();
        Label body = new Label(preview);
        body.setWrapText(true);
        body.setStyle("-fx-text-fill:#ccc;");

        card.getChildren().addAll(title, meta, body);
        card.setOnMouseClicked(e -> onPostSelected(post, card));
        return card;
    }

    private void onPostSelected(Post post, VBox card) {
        // Deselect all
        postContainer.getChildren().forEach(n -> n.setStyle(
            "-fx-background-color:#1e1e2e; -fx-padding:14; -fx-background-radius:8; -fx-border-color:#393e46; -fx-border-radius:8;"));
        // Highlight selected
        card.setStyle("-fx-background-color:#1e1e2e; -fx-padding:14; -fx-background-radius:8; -fx-border-color:#00adb5; -fx-border-width:2; -fx-border-radius:8;");

        selectedPost = post;
        showSelectedPostDetail(post);

        // Binary Search demonstration
        try {
            Post found = service.binarySearchPost(post.getPostId());
            if (found != null) System.out.println("[Binary Search] Confirmed: " + found.getTitle());
        } catch (SQLException ex) { ex.printStackTrace(); }
    }

    private void showSelectedPostDetail(Post post) {
        detailTitle.setText(post.getTitle());
        detailMeta.setText("By " + post.getAuthorName() + " on " + post.getCreatedAt().toLocalDate()
                + " | Status: " + post.getStatus());
        detailContent.setText(post.getContent());

        // Load tags
        try {
            List<Tag> tags = service.getTagsForPost(post.getPostId());
            tagsLabel.setText(tags.isEmpty() ? "none" :
                    tags.stream().map(Tag::getName).reduce((a, b) -> a + ", " + b).orElse(""));
        } catch (SQLException e) { tagsLabel.setText("error"); }

        // Load avg rating
        try {
            double avg = service.getAverageRating(post.getPostId());
            avgRatingLabel.setText(avg == 0 ? "Avg: -" : String.format("Avg: %.1f ⭐", avg));
        } catch (SQLException e) { avgRatingLabel.setText("Avg: -"); }

        loadComments(post.getPostId());
        loadReviews(post.getPostId());
    }

    private void showError(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title); alert.setHeaderText(null); alert.setContentText(content);
        alert.showAndWait();
    }

    private void showInfo(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title); alert.setHeaderText(null); alert.setContentText(content);
        alert.showAndWait();
    }
}
