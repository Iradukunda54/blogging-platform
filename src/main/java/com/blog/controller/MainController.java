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
    @FXML private VBox commentContainer;
    @FXML private TextArea commentInput;
    @FXML private Label statsLabel;
    @FXML private ComboBox<String> sortComboBox;
    @FXML private ComboBox<String> filterComboBox;
    @FXML private Label cacheStatusLabel;

    private final BloggingService service = new BloggingService();
    private Post selectedPost; // Track currently viewing post for comments

    public void initialize() {
        sortComboBox.getItems().addAll("Date (Newest)", "Date (Oldest)", "Title");
        sortComboBox.getSelectionModel().selectFirst();
        
        filterComboBox.getItems().addAll("All", "Author: alice_author", "Author: bob_reader");
        filterComboBox.getSelectionModel().selectFirst();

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
            post.setContent("This is the content for " + title + ". Welcome to our Smart Blogging Platform!");
            post.setAuthorId(1); // The seeded admin usually has ID 1
            post.setStatus("Published");
            try {
                service.createPost(post);
                loadAllPosts();
            } catch (SQLException e) {
                showError("Creation Error", e.getMessage());
            }
        });
    }

    @FXML
    public void handleFilter() {
        String filter = filterComboBox.getValue();
        if ("All".equals(filter) || filter == null) {
            loadAllPosts();
            return;
        }
        // Logic for filtering can be added to Service/DAO
        System.out.println("Applying filter: " + filter);
    }

    @FXML
    public void handleAddComment() {
        if (selectedPost == null) {
            showError("No Post Selected", "Please click on a post first.");
            return;
        }
        String text = commentInput.getText();
        if (text == null || text.trim().isEmpty()) return;

        try {
            com.blog.model.Comment comment = new com.blog.model.Comment();
            comment.setPostId(selectedPost.getPostId());
            comment.setUserId(1); // Default user
            comment.setContent(text);
            service.addComment(comment);
            
            commentInput.clear();
            loadComments(selectedPost.getPostId());
        } catch (SQLException e) {
            showError("Comment Error", e.getMessage());
        }
    }

    private void loadComments(int postId) {
        try {
            List<com.blog.model.Comment> comments = service.getComments(postId);
            commentContainer.getChildren().clear();
            for (com.blog.model.Comment c : comments) {
                VBox card = new VBox(2);
                card.setStyle("-fx-background-color: #2c2c2c; -fx-padding: 8; -fx-background-radius: 5;");
                Label author = new Label(c.getUsername() + ":");
                author.setStyle("-fx-font-weight: bold; -fx-text-fill: #00adb5;");
                Label content = new Label(c.getContent());
                content.setWrapText(true);
                card.getChildren().addAll(author, content);
                commentContainer.getChildren().add(card);
            }
        } catch (SQLException e) {
            showError("Error loading comments", e.getMessage());
        }
    }

    private void updateUI(List<Post> posts) {
        postContainer.getChildren().clear();
        for (Post post : posts) {
            VBox postNode = createPostNode(post);
            postNode.setOnMouseClicked(e -> {
                selectedPost = post;
                // Highlight selection
                postContainer.getChildren().forEach(n -> n.setStyle(""));
                postNode.setStyle("-fx-border-color: #00adb5; -fx-border-width: 2;");
                loadComments(post.getPostId());

                // Demonstrate Binary Search for the project requirements
                try {
                    Post found = service.binarySearchPost(post.getPostId());
                    System.out.println("Binary Search verified selection: " + found.getTitle());
                } catch (SQLException ex) { ex.printStackTrace(); }
            });
            postContainer.getChildren().add(postNode);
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
