package com.banking.frontend;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

public class BankingApp extends Application {

    private TextField accountNumberField;
    private Label accountHolderLabel;
    private Label balanceLabel;
    private Label accountTypeLabel;
    private Label statusLabel;
    private TextArea transactionArea;
    private Button refreshButton;

    private static final String ACCOUNT_SERVICE_URL = "http://localhost:8081/api/accounts/details/";

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Banking Application - Account & Transaction Viewer");

        // Create main layout
        BorderPane mainLayout = new BorderPane();
        mainLayout.setPadding(new Insets(15));

        // Top section - Title
        VBox topSection = createTopSection();
        mainLayout.setTop(topSection);

        // Center section - Account details and transactions
        VBox centerSection = createCenterSection();
        mainLayout.setCenter(centerSection);

        // Create scene
        Scene scene = new Scene(mainLayout, 800, 600);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private VBox createTopSection() {
        VBox topBox = new VBox(10);
        topBox.setPadding(new Insets(10));
        topBox.setStyle("-fx-background-color: #2c3e50;");

        Label titleLabel = new Label("Banking Microservices Application");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        titleLabel.setTextFill(Color.WHITE);

        Label subtitleLabel = new Label("Account & Transaction Service with Circuit Breaker");
        subtitleLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 14));
        subtitleLabel.setTextFill(Color.LIGHTGRAY);

        topBox.getChildren().addAll(titleLabel, subtitleLabel);
        topBox.setAlignment(Pos.CENTER);

        return topBox;
    }

    private VBox createCenterSection() {
        VBox centerBox = new VBox(15);
        centerBox.setPadding(new Insets(20));

        // Account input section
        HBox inputSection = new HBox(10);
        inputSection.setAlignment(Pos.CENTER_LEFT);

        Label inputLabel = new Label("Account Number:");
        inputLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));

        accountNumberField = new TextField();
        accountNumberField.setPromptText("Enter account number (e.g., ACC001)");
        accountNumberField.setPrefWidth(250);

        refreshButton = new Button("Load Account Details");
        refreshButton.setStyle("-fx-background-color: #3498db; -fx-text-fill: white;");
        refreshButton.setOnAction(e -> loadAccountDetails());

        inputSection.getChildren().addAll(inputLabel, accountNumberField, refreshButton);

        // Account details section
        VBox detailsBox = createAccountDetailsSection();

        // Status section
        statusLabel = new Label("");
        statusLabel.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        statusLabel.setWrapText(true);

        // Transaction section
        VBox transactionBox = createTransactionSection();

        centerBox.getChildren().addAll(inputSection, new Separator(), detailsBox, statusLabel, 
                                       new Separator(), transactionBox);

        return centerBox;
    }

    private VBox createAccountDetailsSection() {
        VBox detailsBox = new VBox(8);
        detailsBox.setPadding(new Insets(10));
        detailsBox.setStyle("-fx-border-color: #bdc3c7; -fx-border-width: 1; -fx-background-color: #ecf0f1;");

        Label sectionTitle = new Label("Account Details");
        sectionTitle.setFont(Font.font("Arial", FontWeight.BOLD, 16));

        accountHolderLabel = new Label("Account Holder: -");
        accountHolderLabel.setFont(Font.font("Arial", 14));

        balanceLabel = new Label("Balance: -");
        balanceLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        balanceLabel.setTextFill(Color.GREEN);

        accountTypeLabel = new Label("Account Type: -");
        accountTypeLabel.setFont(Font.font("Arial", 14));

        detailsBox.getChildren().addAll(sectionTitle, accountHolderLabel, balanceLabel, accountTypeLabel);

        return detailsBox;
    }

    private VBox createTransactionSection() {
        VBox transactionBox = new VBox(8);

        Label sectionTitle = new Label("Transaction History");
        sectionTitle.setFont(Font.font("Arial", FontWeight.BOLD, 16));

        transactionArea = new TextArea();
        transactionArea.setEditable(false);
        transactionArea.setPrefHeight(200);
        transactionArea.setPromptText("Transactions will appear here...");
        transactionArea.setWrapText(true);

        transactionBox.getChildren().addAll(sectionTitle, transactionArea);

        return transactionBox;
    }

    private void loadAccountDetails() {
        String accountNumber = accountNumberField.getText().trim();

        if (accountNumber.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Input Required", "Please enter an account number.");
            return;
        }

        try {
            AccountDetails details = ApiClient.getAccountDetails(ACCOUNT_SERVICE_URL + accountNumber);

            if (details != null) {
                updateUI(details);
            } else {
                showAlert(Alert.AlertType.ERROR, "Error", "Account not found.");
                clearUI();
            }
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Connection Error", 
                     "Failed to connect to Account Service: " + e.getMessage());
            clearUI();
        }
    }

    private void updateUI(AccountDetails details) {
        accountHolderLabel.setText("Account Holder: " + details.getAccountHolder());
        balanceLabel.setText("Balance: $" + details.getBalance());
        accountTypeLabel.setText("Account Type: " + details.getAccountType());

        // Update status
        if ("AVAILABLE".equals(details.getTransactionStatus())) {
            statusLabel.setText("✓ Transaction Service: AVAILABLE");
            statusLabel.setTextFill(Color.GREEN);
        } else {
            statusLabel.setText("⚠ " + details.getTransactionStatus());
            statusLabel.setTextFill(Color.RED);
        }

        // Update transactions
        if (details.getTransactions() != null && !details.getTransactions().isEmpty()) {
            StringBuilder sb = new StringBuilder();
            sb.append(String.format("%-15s %-15s %-15s %-25s %s%n", 
                    "Date", "Type", "Amount", "Description", ""));
            sb.append("-".repeat(90)).append("\n");

            for (TransactionDTO transaction : details.getTransactions()) {
                sb.append(String.format("%-15s %-15s $%-14.2f %-25s%n",
                        transaction.getTransactionDate().toLocalDate(),
                        transaction.getTransactionType(),
                        transaction.getAmount(),
                        transaction.getDescription()));
            }

            transactionArea.setText(sb.toString());
        } else {
            transactionArea.setText("No transactions available (Circuit Breaker may be active)");
        }
    }

    private void clearUI() {
        accountHolderLabel.setText("Account Holder: -");
        balanceLabel.setText("Balance: -");
        accountTypeLabel.setText("Account Type: -");
        statusLabel.setText("");
        transactionArea.setText("");
    }

    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
