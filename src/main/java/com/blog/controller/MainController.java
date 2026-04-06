package com.blog.controller;

import com.blog.model.Post;
import com.blog.service.BloggingService;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import java.sql.SQLException;
import java.util.List;

public class MainController {

    @FXML private TextField searchField;
    @FXML private VBox postContainer;
    @FXML private Label statsLabel;
    @FXML private ComboBox<String> sortComboBox;
    @FXML private Label cacheStatusLabel;

    private final BloggingService service = new BloggingService();

    public void initialize() {
        sortComboBox.getItems().addAll("Date (Newest)", "Date (Oldest)", "Title");
        sortComboBox.getSelectionModel().selectFirst();
        loadAllPosts();
    }

    @FXML
    public void loadAllPosts() {
        try {
            long startTime = System.currentTimeMillis();
            List<Post> posts = service.getAllPosts();
            long endTime = System.currentTimeMillis();
            
            updateUI(posts);
            statsLabel.setText("Total Posts: " + posts.size());
            cacheStatusLabel.setText("Fetch Time: " + (endTime - startTime) + "ms");
        } catch (SQLException e) {
            showError("Database Error", e.getMessage());
        }
    }

    @FXML
    public void handleSearch() {
        String query = searchField.getText();
        if (query == null || query.isEmpty()) {
            loadAllPosts();
            return;
        }

        try {
            List<Post> results = service.searchPosts(query);
            updateUI(results);
        } catch (SQLException e) {
            showError("Search Error", e.getMessage());
        }
    }

    @FXML
    public void handleSort() {
        String selection = sortComboBox.getValue();
        try {
            List<Post> posts;
            if ("Date (Newest)".equals(selection)) {
                posts = service.getPostsSortedByDate(false);
            } else if ("Date (Oldest)".equals(selection)) {
                posts = service.getPostsSortedByDate(true);
            } else {
                posts = service.getAllPosts();
            }
            updateUI(posts);
        } catch (SQLException e) {
            showError("Sort Error", e.getMessage());
        }
    }

    @FXML
    public void handleNewPost() {
        // Show a simple dialog for now
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("New Post");
        dialog.setHeaderText("Create a quick post");
        dialog.setContentText("Enter title:");

        dialog.showAndWait().ifPresent(title -> {
            Post post = new Post();
            post.setTitle(title);
            post.setContent("Sample content for " + title);
            post.setAuthorId(1); // Default to first user
            post.setStatus("Published");
            try {
                service.createPost(post);
                loadAllPosts();
            } catch (SQLException e) {
                showError("Creation Error", e.getMessage());
            }
        });
    }

    private void updateUI(List<Post> posts) {
        postContainer.getChildren().clear();
        for (Post post : posts) {
            postContainer.getChildren().add(createPostNode(post));
        }
    }

    private VBox createPostNode(Post post) {
        VBox card = new VBox(5);
        card.getStyleClass().add("post-card");

        Label title = new Label(post.getTitle());
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #00adb5;");
        
        Label meta = new Label("By " + post.getAuthorName() + " on " + post.getCreatedAt().toLocalDate());
        meta.setStyle("-fx-font-size: 12px; -fx-text-fill: #888888;");

        Label content = new Label(post.getContent());
        content.setWrapText(true);

        card.getChildren().addAll(title, meta, content);
        return card;
    }

    private void showError(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
