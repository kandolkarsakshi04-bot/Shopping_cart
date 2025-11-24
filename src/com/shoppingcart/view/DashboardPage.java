package com.shoppingcart.view;

import com.shoppingcart.controller.CartController;
import com.shoppingcart.database.dao.OrderDAO;
import com.shoppingcart.util.SessionManager;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

/**
 * DashboardPage - Main authenticated experience containing navigation
 * to products, profile, and cart views (ShopVibe inspired).
 */
public class DashboardPage {

    private final Stage stage;
    private final Runnable onLogout;

    private final CartController cartController = new CartController();
    private final OrderDAO orderDAO = new OrderDAO();
    private final ProductGridView productGridView;
    private final CartView cartView;
    private final ProfileView profileView;

    private final StackPane contentStack = new StackPane();
    private final Label cartBadge = new Label("0");

    public DashboardPage(Stage stage, Runnable onLogout) {
        this.stage = stage;
        this.onLogout = onLogout;
        this.productGridView = new ProductGridView(cartController, this::updateCartBadge);
        this.cartView = new CartView(cartController, orderDAO, this::handleOrderPlaced);
        this.profileView = new ProfileView(orderDAO);
    }

    public Scene createScene() {
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(20));

        root.setTop(buildNavBar());
        contentStack.getChildren().add(productGridView);
        root.setCenter(contentStack);

        updateCartBadge();
        profileView.refresh();

        return new Scene(root, 1200, 800);
    }

    private HBox buildNavBar() {
        HBox nav = new HBox(15);
        nav.setAlignment(Pos.CENTER_LEFT);

        Label brand = new Label("ShopVibe Dashboard");
        brand.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button productsBtn = new Button("Products");
        productsBtn.setOnAction(e -> setActiveView(productGridView));

        Button profileBtn = new Button("Profile");
        profileBtn.setOnAction(e -> {
            profileView.refresh();
            setActiveView(profileView);
        });

        HBox cartButton = buildCartButton();
        Button logoutBtn = new Button("Logout");
        logoutBtn.setOnAction(e -> {
            SessionManager.getInstance().clearSession();
            if (onLogout != null) {
                onLogout.run();
            }
        });

        nav.getChildren().addAll(brand, spacer, productsBtn, profileBtn, cartButton, logoutBtn);
        return nav;
    }

    private HBox buildCartButton() {
        Button cartBtn = new Button("Cart");
        cartBtn.setOnAction(e -> setActiveView(cartView));

        cartBadge.setStyle("-fx-background-color: #ff6f61; -fx-text-fill: white; "
                + "-fx-padding: 2 8; -fx-background-radius: 50;");

        HBox wrapper = new HBox(5, cartBtn, cartBadge);
        wrapper.setAlignment(Pos.CENTER);
        return wrapper;
    }

    private void setActiveView(javafx.scene.Node node) {
        contentStack.getChildren().setAll(node);
    }

    private void updateCartBadge() {
        cartBadge.setText(String.valueOf(cartController.getItemCount()));
    }

    private void handleOrderPlaced() {
        productGridView.loadProducts();
        profileView.refresh();
        updateCartBadge();
    }
}


