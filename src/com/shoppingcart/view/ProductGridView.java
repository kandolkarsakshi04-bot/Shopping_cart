package com.shoppingcart.view;

import com.shoppingcart.controller.CartController;
import com.shoppingcart.database.dao.ProductDAO;
import com.shoppingcart.model.Product;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

/**
 * ProductGridView - Replicates ShopVibe product browsing experience
 * with a responsive tile layout and search/filter controls.
 */
public class ProductGridView extends BorderPane {

    private final CartController cartController;
    private final Runnable onCartUpdated;
    private final ProductDAO productDAO = new ProductDAO();

    private final TextField searchField = new TextField();
    private final ComboBox<String> categoryFilter = new ComboBox<>();
    private final FlowPane productGrid = new FlowPane();

    private List<Product> allProducts = new ArrayList<>();

    public ProductGridView(CartController cartController, Runnable onCartUpdated) {
        this.cartController = cartController;
        this.onCartUpdated = onCartUpdated;
        buildLayout();
        loadProducts();
    }

    private void buildLayout() {
        setPadding(new Insets(20));
        setStyle("-fx-background-color: #f4f6fb;");

        VBox headerBox = new VBox(10);
        Label title = new Label("Browse Products");
        title.setStyle("-fx-font-size: 26px; -fx-font-weight: bold;");

        HBox controls = new HBox(10);
        controls.setAlignment(Pos.CENTER_LEFT);

        searchField.setPromptText("Search by name or description");
        searchField.setPrefWidth(260);
        Button searchButton = new Button("Search");
        searchButton.setOnAction(e -> applyFilters());

        categoryFilter.setPromptText("All categories");
        categoryFilter.setPrefWidth(180);
        categoryFilter.setOnAction(e -> applyFilters());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button refreshButton = new Button("Refresh");
        refreshButton.setOnAction(e -> loadProducts());

        controls.getChildren().addAll(searchField, searchButton, categoryFilter, spacer, refreshButton);

        headerBox.getChildren().addAll(title, controls);
        setTop(headerBox);

        productGrid.setHgap(20);
        productGrid.setVgap(20);
        productGrid.setPrefWrapLength(900);
        productGrid.setPadding(new Insets(10));

        ScrollPane scrollPane = new ScrollPane(productGrid);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);

        setCenter(scrollPane);
    }

    public void loadProducts() {
        allProducts = productDAO.getAllProducts();
        List<String> categories = productDAO.getAllCategories();
        categoryFilter.getItems().clear();
        categoryFilter.getItems().add("All");
        categoryFilter.getItems().addAll(categories);
        if (!categoryFilter.getItems().isEmpty()) {
            categoryFilter.getSelectionModel().selectFirst();
        }
        renderProducts(allProducts);
    }

    private void applyFilters() {
        String searchTerm = searchField.getText().trim().toLowerCase(Locale.ROOT);
        String categorySelection = categoryFilter.getValue();

        List<Product> filtered = allProducts.stream()
                .filter(product -> searchTerm.isEmpty()
                        || product.getProductName().toLowerCase(Locale.ROOT).contains(searchTerm)
                        || (product.getDescription() != null
                            && product.getDescription().toLowerCase(Locale.ROOT).contains(searchTerm)))
                .filter(product -> categorySelection == null
                        || categorySelection.equals("All")
                        || (product.getCategory() != null
                            && product.getCategory().equalsIgnoreCase(categorySelection)))
                .collect(Collectors.toList());

        renderProducts(filtered);
    }

    private void renderProducts(List<Product> products) {
        productGrid.getChildren().clear();
        if (products.isEmpty()) {
            Label emptyLabel = new Label("No products match the current filters.");
            emptyLabel.setStyle("-fx-text-fill: #777;");
            productGrid.getChildren().add(emptyLabel);
            return;
        }

        for (Product product : products) {
            productGrid.getChildren().add(buildProductCard(product));
        }
    }

    private Node buildProductCard(Product product) {
        VBox card = new VBox(10);
        card.setAlignment(Pos.TOP_CENTER);
        card.setPadding(new Insets(15));
        card.setPrefWidth(220);
        card.setStyle("-fx-background-color: white; -fx-background-radius: 16; "
                + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.12), 12, 0.3, 0, 4);");

        ImageView imageView = new ImageView();
        imageView.setFitWidth(180);
        imageView.setFitHeight(140);
        imageView.setPreserveRatio(true);
        String imageUrl = product.getImageUrl();
        if (imageUrl != null && !imageUrl.isEmpty()) {
            try {
                File imgFile = new File(imageUrl);
                Image image = imgFile.exists()
                        ? new Image(imgFile.toURI().toString(), 180, 140, true, true)
                        : new Image(imageUrl, 180, 140, true, true);
                imageView.setImage(image);
            } catch (Exception ignored) {
                imageView.setImage(null);
            }
        }

        Label nameLabel = new Label(product.getProductName());
        nameLabel.setWrapText(true);
        nameLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        Label categoryLabel = new Label(product.getCategory() != null ? product.getCategory() : "Uncategorized");
        categoryLabel.setStyle("-fx-text-fill: #888;");

        Label priceLabel = new Label(String.format("₹ %.2f", product.getPrice()));
        priceLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #ff6f61;");

        Label stockLabel = new Label("Stock: " + product.getStockQuantity());
        stockLabel.setStyle("-fx-text-fill: #4caf50;");

        Button addToCartButton = new Button("Add to cart");
        addToCartButton.setMaxWidth(Double.MAX_VALUE);
        addToCartButton.setStyle("-fx-background-color: linear-gradient(to right, #ff9966, #ff5e62); "
                + "-fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 30;");
        addToCartButton.setOnAction(e -> handleAddToCart(product));

        card.getChildren().addAll(imageView, nameLabel, categoryLabel, priceLabel, stockLabel, addToCartButton);
        return card;
    }

    private void handleAddToCart(Product product) {
        boolean added = cartController.addToCart(product);
        if (added) {
            if (onCartUpdated != null) {
                onCartUpdated.run();
            }
            showAlert(Alert.AlertType.INFORMATION, "Added to cart",
                    product.getProductName() + " is now in your cart.");
        } else {
            showAlert(Alert.AlertType.WARNING, "Out of stock",
                    "Sorry, this product is currently out of stock.");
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


