package com.shoppingcart.view;

import com.shoppingcart.controller.CartController;
import com.shoppingcart.database.dao.OrderDAO;
import com.shoppingcart.database.dao.ProductDAO;
import com.shoppingcart.model.CartItem;
import com.shoppingcart.model.Product;
import com.shoppingcart.util.DiscountCalculator;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.io.File;
import java.util.List;

/**
 * ProductsListPage - Separate page to list all products
 */
public class ProductsListPage {
    private Stage stage;
    private ProductDAO productDAO;
    private OrderDAO orderDAO;
    private CartController cartController;
    private Runnable onLogout;

    // UI Components
    private TableView<Product> productTable;
    private TableView<CartItem> cartTable;
    private Label totalLabel;
    private Label discountLabel;
    private Label finalTotalLabel;
    private TextField searchField;
    private ComboBox<String> categoryCombo;

    // Data
    private ObservableList<Product> productList;

    public ProductsListPage(Stage stage, Runnable onLogout) {
        this.stage = stage;
        this.productDAO = new ProductDAO();
        this.orderDAO = new OrderDAO();
        this.cartController = new CartController();
        this.productList = FXCollections.observableArrayList();
        this.onLogout = onLogout;
    }

    public Scene createProductsScene() {
        // Main layout
        BorderPane mainLayout = new BorderPane();
        mainLayout.setPadding(new Insets(10));

        // Top: Search and Filter
        HBox topBar = createTopBar();
        mainLayout.setTop(topBar);

        // Center: Split pane with products and cart
        SplitPane splitPane = new SplitPane();
        splitPane.getItems().addAll(createProductSection(), createCartSection());
        splitPane.setDividerPositions(0.6);
        mainLayout.setCenter(splitPane);

        // Bottom: Action buttons
        HBox bottomBar = createBottomBar();
        mainLayout.setBottom(bottomBar);

        // Load products
        loadAllProducts();

        return new Scene(mainLayout, 1200, 700);
    }

    private HBox createTopBar() {
        HBox topBar = new HBox(10);
        topBar.setPadding(new Insets(10));
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setStyle("-fx-background-color: #2196F3; -fx-background-radius: 5;");

        Label titleLabel = new Label("🛒 Online Shopping Cart");
        titleLabel.setStyle("-fx-font-size: 20; -fx-font-weight: bold; -fx-text-fill: white;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label searchLabel = new Label("Search:");
        searchLabel.setStyle("-fx-text-fill: white;");

        searchField = new TextField();
        searchField.setPromptText("Search products...");
        searchField.setPrefWidth(200);

        Button searchBtn = new Button("Search");
        searchBtn.setOnAction(e -> searchProducts());

        categoryCombo = new ComboBox<>();
        loadCategories();
        categoryCombo.setOnAction(e -> filterByCategory());

        Button logoutBtn = new Button("Logout");
        logoutBtn.setStyle("-fx-background-color: #f44336; -fx-text-fill: white;");
        logoutBtn.setOnAction(e -> {
            if (onLogout != null) {
                onLogout.run();
            }
        });

        topBar.getChildren().addAll(titleLabel, spacer, searchLabel,
                searchField, searchBtn, categoryCombo, logoutBtn);
        return topBar;
    }

    private VBox createProductSection() {
        VBox productSection = new VBox(10);
        productSection.setPadding(new Insets(10));

        Label productLabel = new Label("Available Products");
        productLabel.setStyle("-fx-font-size: 16; -fx-font-weight: bold;");

        productTable = new TableView<>();
        productTable.setItems(productList);

        // Image column
        TableColumn<Product, String> imageCol = new TableColumn<>("Image");
        imageCol.setCellValueFactory(new PropertyValueFactory<>("imageUrl"));
        imageCol.setCellFactory(column -> new TableCell<Product, String>() {
            private final ImageView imageView = new ImageView();
            {
                imageView.setFitWidth(50);
                imageView.setFitHeight(50);
                imageView.setPreserveRatio(true);
            }

            @Override
            protected void updateItem(String imageUrl, boolean empty) {
                super.updateItem(imageUrl, empty);
                if (empty || imageUrl == null || imageUrl.isEmpty()) {
                    setGraphic(null);
                } else {
                    try {
                        File file = new File(imageUrl);
                        if (file.exists()) {
                            Image image = new Image(file.toURI().toString());
                            imageView.setImage(image);
                            setGraphic(imageView);
                        } else {
                            // Try as URL
                            Image image = new Image(imageUrl);
                            imageView.setImage(image);
                            setGraphic(imageView);
                        }
                    } catch (Exception e) {
                        setGraphic(null);
                    }
                }
            }
        });
        imageCol.setPrefWidth(80);

        TableColumn<Product, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("productId"));
        idCol.setPrefWidth(50);

        TableColumn<Product, String> nameCol = new TableColumn<>("Product Name");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("productName"));
        nameCol.setPrefWidth(200);

        TableColumn<Product, String> categoryCol = new TableColumn<>("Category");
        categoryCol.setCellValueFactory(new PropertyValueFactory<>("category"));
        categoryCol.setPrefWidth(100);

        TableColumn<Product, Double> priceCol = new TableColumn<>("Price (₹)");
        priceCol.setCellValueFactory(new PropertyValueFactory<>("price"));
        priceCol.setPrefWidth(100);

        TableColumn<Product, Integer> stockCol = new TableColumn<>("Stock");
        stockCol.setCellValueFactory(new PropertyValueFactory<>("stockQuantity"));
        stockCol.setPrefWidth(70);

        productTable.getColumns().addAll(imageCol, idCol, nameCol, categoryCol, priceCol, stockCol);

        Button addToCartBtn = new Button("Add to Cart");
        addToCartBtn.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white;");
        addToCartBtn.setOnAction(e -> addToCart());

        productSection.getChildren().addAll(productLabel, productTable, addToCartBtn);
        return productSection;
    }

    private VBox createCartSection() {
        VBox cartSection = new VBox(10);
        cartSection.setPadding(new Insets(10));

        Label cartLabel = new Label("Shopping Cart");
        cartLabel.setStyle("-fx-font-size: 16; -fx-font-weight: bold;");

        cartTable = new TableView<>();
        cartTable.setItems(cartController.getCartItems());

        TableColumn<CartItem, String> cartNameCol = new TableColumn<>("Product");
        cartNameCol.setCellValueFactory(new PropertyValueFactory<>("productName"));
        cartNameCol.setPrefWidth(150);

        TableColumn<CartItem, Double> cartPriceCol = new TableColumn<>("Price (₹)");
        cartPriceCol.setCellValueFactory(new PropertyValueFactory<>("price"));
        cartPriceCol.setPrefWidth(80);

        TableColumn<CartItem, Integer> cartQtyCol = new TableColumn<>("Quantity");
        cartQtyCol.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        cartQtyCol.setPrefWidth(70);

        TableColumn<CartItem, Double> cartSubtotalCol = new TableColumn<>("Subtotal (₹)");
        cartSubtotalCol.setCellValueFactory(new PropertyValueFactory<>("subtotal"));
        cartSubtotalCol.setPrefWidth(100);

        cartTable.getColumns().addAll(cartNameCol, cartPriceCol, cartQtyCol, cartSubtotalCol);

        Button removeBtn = new Button("Remove Item");
        removeBtn.setStyle("-fx-background-color: #f44336; -fx-text-fill: white;");
        removeBtn.setOnAction(e -> removeFromCart());

        Button clearBtn = new Button("Clear Cart");
        clearBtn.setOnAction(e -> clearCart());

        HBox cartButtons = new HBox(10, removeBtn, clearBtn);

        // Billing Section
        VBox billingBox = new VBox(5);
        billingBox.setPadding(new Insets(10));
        billingBox.setStyle("-fx-border-color: #ddd; -fx-border-width: 1; -fx-background-color: #f9f9f9;");

        totalLabel = new Label("Total: ₹0.00");
        totalLabel.setStyle("-fx-font-size: 14;");

        discountLabel = new Label("Discount: ₹0.00");
        discountLabel.setStyle("-fx-font-size: 14; -fx-text-fill: green;");

        finalTotalLabel = new Label("Final Total: ₹0.00");
        finalTotalLabel.setStyle("-fx-font-size: 16; -fx-font-weight: bold;");

        billingBox.getChildren().addAll(totalLabel, discountLabel, finalTotalLabel);

        cartSection.getChildren().addAll(cartLabel, cartTable, cartButtons, billingBox);
        return cartSection;
    }

    private HBox createBottomBar() {
        HBox bottomBar = new HBox(10);
        bottomBar.setPadding(new Insets(10));
        bottomBar.setAlignment(Pos.CENTER_RIGHT);

        Button placeOrderBtn = new Button("Place Order");
        placeOrderBtn.setStyle("-fx-background-color: #FF9800; -fx-text-fill: white; " +
                "-fx-font-size: 14; -fx-padding: 10;");
        placeOrderBtn.setOnAction(e -> placeOrder());

        Button refreshBtn = new Button("Refresh Products");
        refreshBtn.setOnAction(e -> loadAllProducts());

        bottomBar.getChildren().addAll(refreshBtn, placeOrderBtn);
        return bottomBar;
    }

    // Business Logic Methods

    private void loadAllProducts() {
        List<Product> products = productDAO.getAllProducts();
        productList.clear();
        productList.addAll(products);
    }

    private void searchProducts() {
        String searchTerm = searchField.getText().trim();
        if (searchTerm.isEmpty()) {
            loadAllProducts();
        } else {
            List<Product> products = productDAO.searchProducts(searchTerm);
            productList.clear();
            productList.addAll(products);
        }
    }

    private void filterByCategory() {
        String category = categoryCombo.getValue();
        if (category == null || category.equals("All Categories")) {
            loadAllProducts();
        } else {
            List<Product> products = productDAO.getProductsByCategory(category);
            productList.clear();
            productList.addAll(products);
        }
    }

    private void loadCategories() {
        List<String> categories = productDAO.getAllCategories();
        categoryCombo.getItems().clear();
        categoryCombo.getItems().add("All Categories");
        categoryCombo.getItems().addAll(categories);
        categoryCombo.setValue("All Categories");
    }

    private void addToCart() {
        Product selectedProduct = productTable.getSelectionModel().getSelectedItem();
        if (selectedProduct == null) {
            showAlert(Alert.AlertType.WARNING, "Selection Error",
                    "Please select a product to add to cart.");
            return;
        }

        boolean success = cartController.addToCart(selectedProduct);
        if (success) {
            updateBilling();
            cartTable.refresh();
        } else {
            showAlert(Alert.AlertType.ERROR, "Stock Error",
                    "This product is out of stock.");
        }
    }

    private void removeFromCart() {
        CartItem selectedItem = cartTable.getSelectionModel().getSelectedItem();
        if (selectedItem == null) {
            showAlert(Alert.AlertType.WARNING, "Selection Error",
                    "Please select an item to remove.");
            return;
        }
        cartController.removeFromCart(selectedItem);
        updateBilling();
    }

    private void clearCart() {
        cartController.clearCart();
        updateBilling();
    }

    private void updateBilling() {
        double total = cartController.calculateTotal();
        double discount = DiscountCalculator.calculateDiscount(total);
        double finalTotal = total - discount;
        double discountPercent = DiscountCalculator.getDiscountPercentage(total);

        totalLabel.setText(String.format("Total: ₹%.2f", total));
        discountLabel.setText(String.format("Discount: ₹%.2f (%.0f%%)",
                discount, discountPercent));
        finalTotalLabel.setText(String.format("Final Total: ₹%.2f", finalTotal));
    }

    private void placeOrder() {
        if (cartController.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Cart Empty",
                    "Please add items to cart before placing order.");
            return;
        }

        double total = cartController.calculateTotal();
        double discount = DiscountCalculator.calculateDiscount(total);
        double finalTotal = total - discount;

        com.shoppingcart.model.Order order = new com.shoppingcart.model.Order(1, total, discount, finalTotal); // customer_id = 1
        int orderId = orderDAO.createOrder(order, cartController.getCartItems());

        if (orderId > 0) {
            showAlert(Alert.AlertType.INFORMATION, "Success",
                    "Order placed successfully!\nOrder ID: " + orderId);
            cartController.clearCart();
            updateBilling();
            loadAllProducts();
        } else {
            showAlert(Alert.AlertType.ERROR, "Order Failed",
                    "Failed to place order. Please try again.");
        }
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public CartController getCartController() {
        return cartController;
    }
}

