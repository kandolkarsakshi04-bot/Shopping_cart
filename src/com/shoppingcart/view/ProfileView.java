package com.shoppingcart.view;

import com.shoppingcart.database.dao.OrderDAO;
import com.shoppingcart.model.Order;
import com.shoppingcart.model.User;
import com.shoppingcart.util.SessionManager;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * ProfileView - Displays user info and past order history.
 */
public class ProfileView extends BorderPane {

    private final OrderDAO orderDAO;
    private final TableView<Order> ordersTable = new TableView<>();

    private final Label usernameLabel = new Label();
    private final Label emailLabel = new Label();
    private final Label roleLabel = new Label();

    public ProfileView(OrderDAO orderDAO) {
        this.orderDAO = orderDAO;
        buildLayout();
        refresh();
    }

    private void buildLayout() {
        setPadding(new Insets(20));

        Label title = new Label("Your Profile");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

        VBox infoBox = new VBox(6, usernameLabel, emailLabel, roleLabel);
        infoBox.setStyle("-fx-background-color: #f7f9fc; -fx-background-radius: 12;");
        infoBox.setPadding(new Insets(15));

        ordersTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        TableColumn<Order, Integer> idCol = new TableColumn<>("Order #");
        idCol.setCellValueFactory(new PropertyValueFactory<>("orderId"));

        TableColumn<Order, String> dateCol = new TableColumn<>("Date");
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm");
        dateCol.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getOrderDate() != null
                        ? data.getValue().getOrderDate().format(formatter)
                        : "-"));

        TableColumn<Order, Double> totalCol = new TableColumn<>("Total (₹)");
        totalCol.setCellValueFactory(new PropertyValueFactory<>("finalAmount"));

        TableColumn<Order, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));

        ordersTable.getColumns().addAll(idCol, dateCol, totalCol, statusCol);
        ordersTable.setPlaceholder(new Label("No orders yet"));

        VBox content = new VBox(20, title, infoBox, new Label("Past Orders"), ordersTable);
        VBox.setVgrow(ordersTable, Priority.ALWAYS);

        setCenter(content);
    }

    public void refresh() {
        User currentUser = SessionManager.getInstance().getCurrentUser();
        if (currentUser == null) {
            usernameLabel.setText("Not signed in");
            emailLabel.setText("");
            roleLabel.setText("");
            ordersTable.getItems().clear();
            return;
        }

        usernameLabel.setText("Username: " + currentUser.getUsername());
        emailLabel.setText("Email: " + currentUser.getEmail());
        roleLabel.setText("Role: " + currentUser.getRole());

        List<Order> orders = orderDAO.getOrdersByCustomerId(currentUser.getUserId());
        ordersTable.getItems().setAll(orders);
    }
}


