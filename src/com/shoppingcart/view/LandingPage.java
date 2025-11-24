package com.shoppingcart.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * LandingPage - Inspired by the ShopVibe index screen.
 * Acts as an entry point with quick access to Login and Sign-up flows.
 */
public class LandingPage {

    private final Stage stage;
    private final Runnable onLoginSelected;
    private final Runnable onSignupSelected;

    public LandingPage(Stage stage, Runnable onLoginSelected, Runnable onSignupSelected) {
        this.stage = stage;
        this.onLoginSelected = onLoginSelected;
        this.onSignupSelected = onSignupSelected;
    }

    public Scene createScene() {
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(40));
        root.setStyle("-fx-background-color: linear-gradient(to bottom right, #141e30, #243b55);");

        Label brandLabel = new Label("ShopVibe");
        brandLabel.setStyle("-fx-font-size: 42px; -fx-text-fill: white; -fx-font-weight: bold;");

        Label taglineLabel = new Label("Upgrade your shopping experience");
        taglineLabel.setStyle("-fx-font-size: 18px; -fx-text-fill: rgba(255,255,255,0.8);");

        VBox heroBox = new VBox(15, brandLabel, taglineLabel);
        heroBox.setAlignment(Pos.TOP_LEFT);

        Button loginButton = createPrimaryButton("Sign In", onLoginSelected);
        Button signupButton = createSecondaryButton("Create Account", onSignupSelected);

        HBox ctaButtons = new HBox(15, loginButton, signupButton);
        ctaButtons.setAlignment(Pos.CENTER_LEFT);
        VBox heroSection = new VBox(25, heroBox, ctaButtons);
        heroSection.setAlignment(Pos.CENTER_LEFT);

        Label highlightLabel = new Label("Browse curated products, manage your cart, and keep track of your orders.");
        highlightLabel.setWrapText(true);
        highlightLabel.setStyle("-fx-text-fill: rgba(255,255,255,0.9); -fx-font-size: 16px;");

        Separator separator = new Separator();
        separator.setStyle("-fx-background-color: rgba(255,255,255,0.2);");

        VBox contentBox = new VBox(25, heroSection, separator, highlightLabel);
        contentBox.setPadding(new Insets(30));

        StackPane overlay = new StackPane(contentBox);
        overlay.setAlignment(Pos.CENTER_LEFT);
        overlay.setPrefWidth(700);

        root.setCenter(overlay);

        return new Scene(root, 1000, 650);
    }

    private Button createPrimaryButton(String text, Runnable action) {
        Button button = new Button(text);
        button.setPrefWidth(180);
        button.setStyle("-fx-background-color: #ff9a9e; -fx-text-fill: white; -fx-font-size: 16px; "
                + "-fx-font-weight: bold; -fx-background-radius: 30; -fx-padding: 12 24;");
        button.setOnAction(e -> {
            if (action != null) {
                action.run();
            }
        });
        return button;
    }

    private Button createSecondaryButton(String text, Runnable action) {
        Button button = new Button(text);
        button.setPrefWidth(220);
        button.setStyle("-fx-background-color: transparent; -fx-border-color: white; "
                + "-fx-border-radius: 30; -fx-text-fill: white; -fx-font-size: 16px; -fx-padding: 12 24;");
        button.setOnAction(e -> {
            if (action != null) {
                action.run();
            }
        });
        return button;
    }
}


