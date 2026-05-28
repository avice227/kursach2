package com.example;

import com.example.controller.ContainersController;
import com.example.controller.ContractorsController;
import com.example.controller.MovementsController;
import com.example.controller.TransportsController;
import com.example.util.DatabaseConnection;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.stage.Stage;

public class MainApp extends Application {

    @Override
    public void start(Stage stage) {
        DatabaseConnection.testConnection();

        TabPane tabPane = new TabPane();

        Tab contractorsTab = new Tab("🏢 Контрагенты");
        ContractorsController contractorsController = new ContractorsController();
        contractorsTab.setContent(contractorsController.createContractorsPanel());
        contractorsTab.setClosable(false);

        Tab containersTab = new Tab("📦 Тара");
        ContainersController containersController = new ContainersController();
        containersTab.setContent(containersController.createContainersPanel());
        containersTab.setClosable(false);

        Tab movementsTab = new Tab("🔄 Движение тары");
        MovementsController movementsController = new MovementsController();
        movementsTab.setContent(movementsController.createMovementsPanel());
        movementsTab.setClosable(false);

        Tab transportsTab = new Tab("🚚 Транспорт");
        TransportsController transportsController = new TransportsController();
        transportsTab.setContent(transportsController.createTransportsPanel());
        transportsTab.setClosable(false);

        tabPane.getTabs().addAll(contractorsTab, containersTab, movementsTab, transportsTab);

        Scene scene = new Scene(tabPane, 1300, 700);
        stage.setTitle("CRM-система: Учет движения многооборотной тары");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}