package com.shoppingcart;

import com.shoppingcart.database.DatabaseConnection;
import com.shoppingcart.database.DatabaseInitializer;
import com.shoppingcart.util.SessionManager;
import com.shoppingcart.view.DashboardPage;
import com.shoppingcart.view.LandingPage;
import com.shoppingcart.view.LoginPage;
import com.shoppingcart.view.SignupPage;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Main Application Class
 * Entry point for the Shopping Cart application
 */
public class Main extends Application {

    private static final double DEFAULT_WIDTH = 1100;
    private static final double DEFAULT_HEIGHT = 720;
    private static final double MIN_WIDTH = 900;
    private static final double MIN_HEIGHT = 600;

    private Stage primaryStage;
    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;

        // Test database connection
        if (!DatabaseConnection.testConnection()) {
            showAlert(javafx.scene.control.Alert.AlertType.ERROR, "Database Error",
                    "Cannot connect to database! Please check your settings.");
            return;
        }

        // Initialize database tables
        DatabaseInitializer.initializeDatabase();

        primaryStage.setTitle("ShopVibe");
        showLandingPage();
    }

    private void showLandingPage() {
        LandingPage landingPage = new LandingPage(primaryStage, this::showLoginPage, this::showSignupPage);
        applyScene(landingPage.createScene());
        if (!primaryStage.isShowing()) {
            primaryStage.show();
        }
    }

    private void showLoginPage() {
        LoginPage loginPage = new LoginPage(
                primaryStage,
                user -> showDashboardPage(),
                this::showSignupPage,
                this::showLandingPage);
        Scene loginScene = loginPage.createLoginScene();
        applyScene(loginScene);
        primaryStage.setTitle("ShopVibe - Login");
    }

    private void showSignupPage() {
        SignupPage signupPage = new SignupPage(primaryStage, this::showLoginPage, this::showLandingPage);
        applyScene(signupPage.createScene());
        primaryStage.setTitle("ShopVibe - Sign up");
    }

    private void showDashboardPage() {
        DashboardPage dashboardPage = new DashboardPage(primaryStage, () -> {
            SessionManager.getInstance().clearSession();
            showLandingPage();
        });
        applyScene(dashboardPage.createScene());
        String username = SessionManager.getInstance().isLoggedIn()
                ? SessionManager.getInstance().getCurrentUser().getUsername()
                : "Guest";
        primaryStage.setTitle("ShopVibe - Welcome " + username);
    }

    private void applyScene(Scene scene) {
        double currentWidth = primaryStage.getWidth();
        double currentHeight = primaryStage.getHeight();
        primaryStage.setScene(scene);

        if (currentWidth <= 0 || currentHeight <= 0) {
            primaryStage.setWidth(DEFAULT_WIDTH);
            primaryStage.setHeight(DEFAULT_HEIGHT);
            primaryStage.setMinWidth(MIN_WIDTH);
            primaryStage.setMinHeight(MIN_HEIGHT);
        } else {
            primaryStage.setWidth(currentWidth);
            primaryStage.setHeight(currentHeight);
        }
    }

    private void showAlert(javafx.scene.control.Alert.AlertType type, String title, String message) {
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @Override
    public void stop() {
        DatabaseConnection.closeConnection();
    }

    public static void main(String[] args) {
        launch(args);
    }
}