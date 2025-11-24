package com.shoppingcart.view;

import com.shoppingcart.database.dao.UserDAO;
import com.shoppingcart.model.User;
import com.shoppingcart.util.SessionManager;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.util.function.Consumer;

/**
 * LoginPage - Login screen for the application
 */
public class LoginPage {
    private Stage stage;
    private UserDAO userDAO;
    private Consumer<User> onLoginSuccess;
    private Runnable onSignupRequested;
    private Runnable onBackRequested;

    public LoginPage(Stage stage,
                     Consumer<User> onLoginSuccess,
                     Runnable onSignupRequested,
                     Runnable onBackRequested) {
        this.stage = stage;
        this.onLoginSuccess = onLoginSuccess;
        this.onSignupRequested = onSignupRequested;
        this.onBackRequested = onBackRequested;
        this.userDAO = new UserDAO();
    }

    public Scene createLoginScene() {
        // Main container
        VBox mainContainer = new VBox(20);
        mainContainer.setAlignment(Pos.CENTER);
        mainContainer.setPadding(new Insets(40));
        mainContainer.setStyle("-fx-background-color: linear-gradient(to bottom, #667eea 0%, #764ba2 100%);");

        // Title
        Label titleLabel = new Label("🛒 ShopVibe");
        titleLabel.setStyle("-fx-font-size: 32; -fx-font-weight: bold; -fx-text-fill: white;");

        // Login form container
        VBox formContainer = new VBox(15);
        formContainer.setAlignment(Pos.CENTER);
        formContainer.setPadding(new Insets(30));
        formContainer.setMaxWidth(400);
        formContainer.setStyle("-fx-background-color: white; -fx-background-radius: 10;");

        Label formTitle = new Label("Sign in to continue");
        formTitle.setStyle("-fx-font-size: 24; -fx-font-weight: bold;");

        // Username field
        Label usernameLabel = new Label("Username:");
        TextField usernameField = new TextField();
        usernameField.setPromptText("Enter username");
        usernameField.setPrefWidth(300);

        // Password field
        Label passwordLabel = new Label("Password:");
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Enter password");
        passwordField.setPrefWidth(300);

        // Login button
        Button loginButton = new Button("Login");
        loginButton.setStyle("-fx-background-color: #667eea; -fx-text-fill: white; " +
                "-fx-font-size: 14; -fx-padding: 10 30; -fx-background-radius: 5;");
        loginButton.setPrefWidth(300);

        // Error label
        Label errorLabel = new Label();
        errorLabel.setStyle("-fx-text-fill: red; -fx-font-size: 12;");
        errorLabel.setVisible(false);

        // Login action
        loginButton.setOnAction(e -> {
            String username = usernameField.getText().trim();
            String password = passwordField.getText().trim();

            if (username.isEmpty() || password.isEmpty()) {
                errorLabel.setText("Please enter both username and password");
                errorLabel.setVisible(true);
                return;
            }

            // Authenticate user
            User user = userDAO.authenticate(username, password);
            if (user != null) {
                errorLabel.setVisible(false);
                SessionManager.getInstance().setCurrentUser(user);
                if (onLoginSuccess != null) {
                    onLoginSuccess.accept(user);
                }
            } else {
                errorLabel.setText("Invalid username or password");
                errorLabel.setVisible(true);
            }
        });

        // Enter key support
        passwordField.setOnAction(e -> loginButton.fire());

        // Add components to form
        Hyperlink signupLink = new Hyperlink("Need an account? Sign up");
        signupLink.setOnAction(e -> {
            if (onSignupRequested != null) {
                onSignupRequested.run();
            }
        });

        Button backButton = new Button("← Back");
        backButton.setOnAction(e -> {
            if (onBackRequested != null) {
                onBackRequested.run();
            }
        });

        formContainer.getChildren().addAll(
                formTitle,
                usernameLabel,
                usernameField,
                passwordLabel,
                passwordField,
                errorLabel,
                loginButton,
                signupLink,
                backButton
        );

        // Add to main container
        mainContainer.getChildren().addAll(titleLabel, formContainer);

        return new Scene(mainContainer, 500, 600);
    }
}

