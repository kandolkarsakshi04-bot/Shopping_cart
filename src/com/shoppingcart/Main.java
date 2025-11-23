package com.shoppingcart;

import com.shoppingcart.database.DatabaseConnection;
import com.shoppingcart.database.DatabaseInitializer;
import com.shoppingcart.view.LoginPage;
import com.shoppingcart.view.ProductsListPage;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Main Application Class
 * Entry point for the Shopping Cart application
 */
public class Main extends Application {

    private Stage primaryStage;
    private ProductsListPage productsListPage;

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

        primaryStage.setTitle("Shopping Cart - Login");

        // Show login page first
        showLoginPage();
    }

    private void showLoginPage() {
        LoginPage loginPage = new LoginPage(primaryStage, this::showProductsPage);
        Scene loginScene = loginPage.createLoginScene();
        primaryStage.setScene(loginScene);
        primaryStage.show();
    }

    private void showProductsPage() {
        if (productsListPage == null) {
            productsListPage = new ProductsListPage(primaryStage, this::showLoginPage);
        }
        Scene productsScene = productsListPage.createProductsScene();
        primaryStage.setTitle("Online Shopping Cart - Products");
        primaryStage.setScene(productsScene);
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