package com.shoppingcart.view;

import com.shoppingcart.database.dao.UserDAO;
import com.shoppingcart.model.User;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * SignupPage - Minimal account creation inspired by ShopVibe SignUp screen.
 */
public class SignupPage {

    private final Stage stage;
    private final Runnable onSignupSuccess;
    private final Runnable onBack;
    private final UserDAO userDAO;

    public SignupPage(Stage stage, Runnable onSignupSuccess, Runnable onBack) {
        this.stage = stage;
        this.onSignupSuccess = onSignupSuccess;
        this.onBack = onBack;
        this.userDAO = new UserDAO();
    }

    public Scene createScene() {
        VBox root = new VBox(20);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(40));
        root.setStyle("-fx-background-color: linear-gradient(to bottom right, #2b5876, #4e4376);");

        Label title = new Label("Create your profile");
        title.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: white;");

        TextField usernameField = buildTextField("Username");
        TextField emailField = buildTextField("Email");
        PasswordField passwordField = buildPasswordField("Password");

        Label feedbackLabel = new Label();
        feedbackLabel.setStyle("-fx-text-fill: #ffe066;");
        feedbackLabel.setVisible(false);

        Button signupButton = new Button("Sign Up");
        signupButton.setStyle("-fx-background-color: #ff6f61; -fx-text-fill: white; -fx-font-size: 16px; "
                + "-fx-background-radius: 30; -fx-padding: 12 30;");
        signupButton.setPrefWidth(260);
        signupButton.setOnAction(e -> handleSignup(usernameField, emailField, passwordField, feedbackLabel));

        Hyperlink backLink = new Hyperlink("Back to login");
        backLink.setStyle("-fx-text-fill: white; -fx-font-size: 14px;");
        backLink.setOnAction(e -> {
            if (onBack != null) {
                onBack.run();
            }
        });

        root.getChildren().addAll(title, usernameField, emailField, passwordField, feedbackLabel, signupButton, backLink);

        return new Scene(root, 500, 600);
    }

    private TextField buildTextField(String placeholder) {
        TextField field = new TextField();
        field.setPromptText(placeholder);
        field.setPrefWidth(300);
        field.setStyle("-fx-background-radius: 10; -fx-padding: 12;");
        return field;
    }

    private PasswordField buildPasswordField(String placeholder) {
        PasswordField field = new PasswordField();
        field.setPromptText(placeholder);
        field.setPrefWidth(300);
        field.setStyle("-fx-background-radius: 10; -fx-padding: 12;");
        return field;
    }

    private void handleSignup(TextField usernameField, TextField emailField, PasswordField passwordField, Label feedbackLabel) {
        String username = usernameField.getText().trim();
        String email = emailField.getText().trim();
        String password = passwordField.getText().trim();

        if (username.isEmpty() || email.isEmpty() || password.isEmpty()) {
            feedbackLabel.setText("All fields are required.");
            feedbackLabel.setVisible(true);
            return;
        }

        User newUser = new User(username, password, email, "customer");
        boolean created = userDAO.createUser(newUser);
        if (created) {
            showAlert(Alert.AlertType.INFORMATION, "Welcome to ShopVibe", "Account created successfully. Please sign in.");
            if (onSignupSuccess != null) {
                onSignupSuccess.run();
            }
        } else {
            feedbackLabel.setText("Unable to create user. Try a different username.");
            feedbackLabel.setVisible(true);
        }
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}


