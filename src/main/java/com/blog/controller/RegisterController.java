package com.blog.controller;

import com.blog.model.User;
import com.blog.service.BloggingService;
import com.blog.ui.MainApp;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import java.sql.SQLException;
import java.util.regex.Pattern;

public class RegisterController {

    @FXML private TextField usernameField;
    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private ComboBox<String> roleComboBox;
    @FXML private Label errorLabel;

    private final BloggingService service = new BloggingService();

    @FXML
    public void initialize() {
        roleComboBox.getItems().addAll("Blogger", "Reader");
        roleComboBox.getSelectionModel().selectFirst();
    }

    @FXML
    public void handleRegister() {
        String username = usernameField.getText().trim();
        String email = emailField.getText().trim();
        String password = passwordField.getText().trim();
        String role = roleComboBox.getValue();

        if (username.isEmpty() || email.isEmpty() || password.isEmpty()) {
            errorLabel.setText("All fields are required.");
            return;
        }

        if (!Pattern.matches("^[a-zA-Z\\s]+$", username)) {
            errorLabel.setText("Username cannot contain numbers or special characters.");
            return;
        }

        if (!Pattern.matches("^[a-zA-Z0-9+_.-]+@[a-zA-Z0-9.-]+\\.[a-z]{2,}$", email)) {
            errorLabel.setText("Please enter a valid professional email.");
            return;
        }

        if (!Pattern.matches("^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=!])(?=\\S+$).{8,}$", password)) {
            errorLabel.setText("Password too weak! Needs 8+ chars, upper, lower, digit, and @#$%^&+=!");
            return;
        }

        try {
            User newUser = new User();
            newUser.setUsername(username);
            newUser.setEmail(email);
            newUser.setPassword(password);
            newUser.setRole(role);

            service.register(newUser);
            
            // Show success and go back to login
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Registration Successful");
            alert.setHeaderText(null);
            alert.setContentText("Your account has been created. Please log in.");
            alert.showAndWait();
            
            handleBackToLogin();
        } catch (SQLException e) {
            errorLabel.setText("Registration failed: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    public void handleBackToLogin() {
        try {
            FXMLLoader loader = new FXMLLoader(MainApp.class.getResource("LoginView.fxml"));
            Stage stage = (Stage) usernameField.getScene().getWindow();
            stage.setScene(new Scene(loader.load(), 500, 450));
            stage.setTitle("SmartBlog - Login");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
