package com.shoppingcart.view;

import com.shoppingcart.controller.CartController;
import com.shoppingcart.database.dao.OrderDAO;
import com.shoppingcart.model.CartItem;
import com.shoppingcart.model.Order;
import com.shoppingcart.util.DiscountCalculator;
import com.shoppingcart.util.SessionManager;
import javafx.collections.ListChangeListener;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/**
 * CartView - Dedicated view for reviewing cart items and placing orders.
 */
public class CartView extends BorderPane {

    private final CartController cartController;
    private final OrderDAO orderDAO;
    private final Runnable onOrderPlaced;

    private final TableView<CartItem> cartTable = new TableView<>();
    private final Label totalLabel = new Label("Total: ₹0.00");
    private final Label discountLabel = new Label("Discount: ₹0.00");
    private final Label finalLabel = new Label("Payable: ₹0.00");

    public CartView(CartController cartController, OrderDAO orderDAO, Runnable onOrderPlaced) {
        this.cartController = cartController;
        this.orderDAO = orderDAO;
        this.onOrderPlaced = onOrderPlaced;
        buildLayout();
        attachListeners();
        updateSummary();
    }

    private void buildLayout() {
        setPadding(new Insets(20));

        Label title = new Label("Your Cart");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

        cartTable.setItems(cartController.getCartItems());
        cartTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        TableColumn<CartItem, String> nameCol = new TableColumn<>("Product");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("productName"));

        TableColumn<CartItem, Double> priceCol = new TableColumn<>("Price (₹)");
        priceCol.setCellValueFactory(new PropertyValueFactory<>("price"));

        TableColumn<CartItem, Integer> qtyCol = new TableColumn<>("Qty");
        qtyCol.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        qtyCol.setCellFactory(column -> new SpinnerEditingCell());

        TableColumn<CartItem, Double> subtotalCol = new TableColumn<>("Subtotal (₹)");
        subtotalCol.setCellValueFactory(new PropertyValueFactory<>("subtotal"));

        cartTable.getColumns().addAll(nameCol, priceCol, qtyCol, subtotalCol);

        Button clearButton = new Button("Clear Cart");
        clearButton.setOnAction(e -> {
            cartController.clearCart();
            updateSummary();
        });

        Button removeButton = new Button("Remove Selected");
        removeButton.setOnAction(e -> {
            CartItem selected = cartTable.getSelectionModel().getSelectedItem();
            if (selected != null) {
                cartController.removeFromCart(selected);
                updateSummary();
            }
        });

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button checkoutButton = new Button("Place Order");
        checkoutButton.setStyle("-fx-background-color: #ff6f61; -fx-text-fill: white; -fx-font-size: 16px;");
        checkoutButton.setOnAction(e -> placeOrder());

        HBox actions = new HBox(15, clearButton, removeButton, spacer, checkoutButton);
        actions.setAlignment(Pos.CENTER_RIGHT);
        actions.setPadding(new Insets(10, 0, 0, 0));

        VBox summaryBox = new VBox(8, totalLabel, discountLabel, finalLabel);
        summaryBox.setPadding(new Insets(15));
        summaryBox.setStyle("-fx-background-color: #f7f9fc; -fx-background-radius: 12;");

        VBox content = new VBox(15, title, cartTable, summaryBox, actions);
        VBox.setVgrow(cartTable, Priority.ALWAYS);

        setCenter(content);
    }

    private void attachListeners() {
        cartController.getCartItems().addListener((ListChangeListener<CartItem>) change -> updateSummary());
    }

    private void updateSummary() {
        double total = cartController.calculateTotal();
        double discount = DiscountCalculator.calculateDiscount(total);
        double finalAmount = total - discount;

        totalLabel.setText(String.format("Total: ₹%.2f", total));
        discountLabel.setText(String.format("Discount: ₹%.2f", discount));
        finalLabel.setText(String.format("Payable: ₹%.2f", finalAmount));
    }

    private void placeOrder() {
        if (cartController.isEmpty()) {
            showAlert(Alert.AlertType.INFORMATION, "Cart empty", "Add items before placing an order.");
            return;
        }

        if (!SessionManager.getInstance().isLoggedIn()) {
            showAlert(Alert.AlertType.WARNING, "Not signed in", "Please sign in again to continue.");
            return;
        }

        int userId = SessionManager.getInstance().getCurrentUser().getUserId();
        double total = cartController.calculateTotal();
        double discount = DiscountCalculator.calculateDiscount(total);
        double finalAmount = total - discount;

        Order order = new Order(userId, total, discount, finalAmount);
        int orderId = orderDAO.createOrder(order, cartController.getCartItems());
        if (orderId > 0) {
            showAlert(Alert.AlertType.INFORMATION, "Order placed", "Order #" + orderId + " confirmed!");
            cartController.clearCart();
            updateSummary();
            if (onOrderPlaced != null) {
                onOrderPlaced.run();
            }
        } else {
            showAlert(Alert.AlertType.ERROR, "Error", "Unable to place order. Try again.");
        }
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private class SpinnerEditingCell extends TableCell<CartItem, Integer> {
        private final Spinner<Integer> spinner = new Spinner<>();

        private SpinnerEditingCell() {
            spinner.setEditable(true);
            spinner.valueProperty().addListener((obs, oldValue, newValue) -> {
                CartItem item = getTableView().getItems().get(getIndex());
                if (item != null && newValue != null) {
                    cartController.updateQuantity(item, newValue);
                    updateSummary();
                }
            });
        }

        @Override
        protected void updateItem(Integer value, boolean empty) {
            super.updateItem(value, empty);
            if (empty || value == null) {
                setGraphic(null);
            } else {
                spinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 99, value));
                setGraphic(spinner);
            }
        }
    }
}


