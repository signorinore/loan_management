
package com.loanmanagement;

import com.loanmanagement.config.JpaUtil;
import com.loanmanagement.controller.ClientController;
import com.loanmanagement.dao.impl.JpaClientDAO;
import com.loanmanagement.service.ClientService;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {

        ClientService service =
                new ClientService(new JpaClientDAO());

        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/fxml/clients.fxml")
        );

        loader.setControllerFactory(controllerClass -> {
            if (controllerClass == ClientController.class) {
                return new ClientController(service);
            }
            throw new IllegalStateException(
                    "Unexpected controller: " + controllerClass
            );
        });

        Scene scene = new Scene(loader.load(), 820, 560);

        primaryStage.setTitle("Loan Management System - Clients");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    @Override
    public void stop() {
        JpaUtil.shutdown();
    }

    public static void main(String[] args) {
        launch(args);
    }
}

