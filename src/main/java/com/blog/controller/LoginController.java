package com.blog.controller;

import com.blog.model.User;
import com.blog.service.BloggingService;
import com.blog.ui.MainApp;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.sql.SQLException;

public class LoginController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;

    private final BloggingService service = new BloggingService();

    @FXML
    public void handleLogin() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText().trim();

        if (username.isEmpty() || password.isEmpty()) {
            errorLabel.setText("Please enter both username and password.");
            return;
        }

        try {
            User user = service.login(username, password);
            if (user != null) {
                System.out.println("Login successful: " + user.getUsername() + " (" + user.getRole() + ")");
                navigateToDashboard(user);
            } else {
                errorLabel.setText("Invalid username or password.");
            }
        } catch (SQLException e) {
            errorLabel.setText("Database error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void navigateToDashboard(User user) {
        try {
            String fxmlFile = user.getRole().equalsIgnoreCase("Blogger") || user.getRole().equalsIgnoreCase("Admin")
                    ? "BloggerDashboard.fxml"
                    : "ReaderDashboard.fxml";

            FXMLLoader loader = new FXMLLoader(MainApp.class.getResource(fxmlFile));
            Parent root = loader.load();

            Object controller = loader.getController();
            if (controller instanceof DashboardController) {
                ((DashboardController) controller).setUserSession(user);
            }

            Stage stage = (Stage) usernameField.getScene().getWindow();
            Scene scene = new Scene(root, 1000, 700);
            scene.getStylesheets().add(MainApp.class.getResource("style.css").toExternalForm());
            stage.setScene(scene);
            stage.setTitle("SmartBlog - " + user.getRole() + " Dashboard [" + user.getUsername() + "]");
            stage.show();

        } catch (Exception e) {
            errorLabel.setText("Error loading dashboard: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    public void handleSignUp() {
        try {
            FXMLLoader loader = new FXMLLoader(MainApp.class.getResource("RegisterView.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) usernameField.getScene().getWindow();
            stage.setScene(new Scene(root, 500, 500));
            stage.setTitle("SmartBlog - Register");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
