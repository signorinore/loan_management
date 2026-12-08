
package com.loanmanagement.controller;

import com.loanmanagement.model.Client;
import com.loanmanagement.service.ClientService;

import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.util.concurrent.Callable;
import java.util.function.Consumer;

public class ClientController {

    @FXML
    private TextField firstNameField;

    @FXML
    private TextField lastNameField;

    @FXML
    private TextField emailField;

    @FXML
    private TextField phoneField;

    @FXML
    private Button saveButton;

    @FXML
    private ProgressIndicator progress;

    @FXML
    private Label messageLabel;

    @FXML
    private TableView<Client> clientTable;

    @FXML
    private TableColumn<Client, Long> idColumn;

    @FXML
    private TableColumn<Client, String> firstNameColumn;

    @FXML
    private TableColumn<Client, String> lastNameColumn;

    @FXML
    private TableColumn<Client, String> emailColumn;

    @FXML
    private TableColumn<Client, String> phoneColumn;

    private final ClientService clientService;

    // Constructor injection
    public ClientController(ClientService clientService) {
        this.clientService = clientService;
    }

    // Initialize table columns and load clients
    @FXML
    public void initialize() {

        idColumn.setCellValueFactory(
                cell -> new SimpleObjectProperty<>(
                        cell.getValue().getId()
                )
        );

        firstNameColumn.setCellValueFactory(
                cell -> new SimpleStringProperty(
                        cell.getValue().getFirstName()
                )
        );

        lastNameColumn.setCellValueFactory(
                cell -> new SimpleStringProperty(
                        cell.getValue().getLastName()
                )
        );

        emailColumn.setCellValueFactory(
                cell -> new SimpleStringProperty(
                        cell.getValue().getEmail()
                )
        );

        phoneColumn.setCellValueFactory(
                cell -> new SimpleStringProperty(
                        cell.getValue().getPhone()
                )
        );

        refreshClients();
    }

    // Save a new client
    @FXML
    private void saveClient() {

        Client client = new Client(
                firstNameField.getText(),
                lastNameField.getText(),
                emailField.getText(),
                phoneField.getText()
        );

        runTask(
                () -> clientService.createClient(client),
                savedClient -> {
                    clearForm();
                    messageLabel.setText(
                            "Client registered successfully!"
                    );
                    refreshClients();
                }
        );
    }

    // Retrieve all clients from database
    private void refreshClients() {

        runTask(
                () -> clientService.getAllClients(),
                clients -> clientTable.getItems().setAll(clients)
        );
    }

    // Execute database operations in background
    private <T> void runTask(
            Callable<T> operation,
            Consumer<T> onSuccess) {

        Task<T> task = new Task<>() {

            @Override
            protected T call() throws Exception {
                return operation.call();
            }
        };

        setBusy(true);

        task.setOnSucceeded(event -> {
            setBusy(false);
            onSuccess.accept(task.getValue());
        });

        task.setOnFailed(event -> {
            setBusy(false);
            showError(task.getException());
        });

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }

    // Enable or disable controls during database operations
    private void setBusy(boolean busy) {

        saveButton.setDisable(busy);
        progress.setVisible(busy);
    }

    // Clear registration form
    private void clearForm() {

        firstNameField.clear();
        lastNameField.clear();
        emailField.clear();
        phoneField.clear();
    }

    // Display error messages
    private void showError(Throwable error) {

        if (error instanceof IllegalArgumentException
                || error instanceof IllegalStateException) {

            messageLabel.setText(error.getMessage());

        } else {

            messageLabel.setText(
                    "Database operation failed."
            );

            error.printStackTrace();
        }
    }
}
