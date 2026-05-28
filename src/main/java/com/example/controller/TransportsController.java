package com.example.controller;

import com.example.dao.TransportDAO;
import com.example.model.Transport;
import com.example.util.DataManager;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.control.TextFormatter;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.sql.SQLException;
import java.util.function.UnaryOperator;

public class TransportsController {

    private TransportDAO transportDAO = new TransportDAO();
    private ObservableList<Transport> transportList = FXCollections.observableArrayList();
    private TableView<Transport> tableView;

    public VBox createTransportsPanel() {
        VBox vbox = new VBox(10);
        vbox.setPadding(new Insets(15));

        HBox actionBox = new HBox(10);
        Button addBtn = new Button("➕ Добавить транспорт");
        Button editBtn = new Button("✏ Редактировать");
        Button deleteBtn = new Button("🗑 Удалить");

        tableView = createTableView();

        actionBox.getChildren().addAll(addBtn, editBtn, deleteBtn);
        vbox.getChildren().addAll(actionBox, tableView);

        loadTransports();

        addBtn.setOnAction(e -> showAddTransportDialog());
        editBtn.setOnAction(e -> {
            Transport selected = tableView.getSelectionModel().getSelectedItem();
            if (selected != null) showEditTransportDialog(selected);
            else showAlert("Выберите транспорт");
        });
        deleteBtn.setOnAction(e -> {
            Transport selected = tableView.getSelectionModel().getSelectedItem();
            if (selected != null) deleteTransport(selected);
            else showAlert("Выберите транспорт");
        });

        DataManager.getInstance().setTransportsController(this);
        return vbox;
    }

    public void refreshData() {
        loadTransports();
    }

    private TableView<Transport> createTableView() {
        TableView<Transport> tableView = new TableView<>();
        tableView.setItems(transportList);
        tableView.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<Transport, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        idCol.setPrefWidth(50);

        TableColumn<Transport, String> nameCol = new TableColumn<>("Название");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        nameCol.setPrefWidth(150);

        TableColumn<Transport, String> driverCol = new TableColumn<>("Водитель");
        driverCol.setCellValueFactory(new PropertyValueFactory<>("driverName"));
        driverCol.setPrefWidth(120);

        TableColumn<Transport, String> phoneCol = new TableColumn<>("Телефон водителя");
        phoneCol.setCellValueFactory(new PropertyValueFactory<>("driverPhone"));
        phoneCol.setPrefWidth(120);

        TableColumn<Transport, String> plateCol = new TableColumn<>("Госномер");
        plateCol.setCellValueFactory(new PropertyValueFactory<>("plateNumber"));
        plateCol.setPrefWidth(100);

        TableColumn<Transport, String> statusCol = new TableColumn<>("Статус");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        statusCol.setPrefWidth(100);
        statusCol.setCellFactory(column -> new TableCell<Transport, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);
                    if ("Свободен".equals(item)) {
                        setStyle("-fx-text-fill: #28a745; -fx-font-weight: bold;");
                    } else if ("В пути".equals(item)) {
                        setStyle("-fx-text-fill: #ffc107; -fx-font-weight: bold;");
                    } else {
                        setStyle("-fx-text-fill: #dc3545; -fx-font-weight: bold;");
                    }
                }
            }
        });

        tableView.getColumns().addAll(idCol, nameCol, driverCol, phoneCol, plateCol, statusCol);
        return tableView;
    }

    private void loadTransports() {
        try {
            transportList.clear();
            transportList.addAll(transportDAO.getAll());
        } catch (SQLException e) {
            showAlert("Ошибка загрузки: " + e.getMessage());
        }
    }

    private void showAddTransportDialog() {
        Dialog<Transport> dialog = new Dialog<>();
        dialog.setTitle("Добавить транспорт");

        VBox vbox = new VBox(10);
        vbox.setPadding(new Insets(10));

        TextField nameField = new TextField();
        nameField.setPromptText("Название*");

        TextField driverField = new TextField();
        driverField.setPromptText("Водитель");

        TextField phoneField = new TextField();
        phoneField.setPromptText("Телефон водителя");

        // Фильтр для телефона — только цифры, +, -, пробелы, скобки
        UnaryOperator<TextFormatter.Change> phoneFilter = change -> {
            String newText = change.getControlNewText();
            if (newText.matches("^[0-9+\\-\\s()]*$")) {
                return change;
            }
            return null;
        };
        phoneField.setTextFormatter(new TextFormatter<>(phoneFilter));

        // Автоматическое добавление +7 в начало при потере фокуса
        phoneField.focusedProperty().addListener((obs, oldVal, newVal) -> {
            if (!newVal) {
                String text = phoneField.getText().trim();
                if (!text.isEmpty() && !text.startsWith("+7") && !text.startsWith("8")) {
                    String digits = text.replaceAll("[^0-9]", "");
                    if (!digits.isEmpty()) {
                        if (digits.startsWith("8")) {
                            digits = "7" + digits.substring(1);
                        }
                        phoneField.setText("+7" + digits);
                    }
                } else if (text.startsWith("8")) {
                    String digits = text.substring(1).replaceAll("[^0-9]", "");
                    if (!digits.isEmpty()) {
                        phoneField.setText("+7" + digits);
                    }
                }
            }
        });

        TextField plateField = new TextField();
        plateField.setPromptText("Госномер*");

        ComboBox<String> statusCombo = new ComboBox<>();
        statusCombo.getItems().addAll("Свободен", "В пути", "На загрузке");
        statusCombo.setValue("Свободен");

        Label phoneHint = new Label("📞 Автоматически добавится +7");
        phoneHint.setStyle("-fx-text-fill: #6c757d; -fx-font-size: 11px;");

        vbox.getChildren().addAll(
                new Label("Название:*"), nameField,
                new Label("Водитель:"), driverField,
                new Label("Телефон водителя:"), phoneField, phoneHint,
                new Label("Госномер:*"), plateField,
                new Label("Статус:"), statusCombo
        );

        dialog.getDialogPane().setContent(vbox);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(button -> {
            if (button == ButtonType.OK && !nameField.getText().isEmpty() && !plateField.getText().isEmpty()) {
                Transport t = new Transport();
                t.setName(nameField.getText());
                t.setDriverName(driverField.getText());

                // Обработка телефона
                String phone = phoneField.getText().trim();
                if (!phone.isEmpty() && !phone.startsWith("+7")) {
                    String digits = phone.replaceAll("[^0-9]", "");
                    if (digits.startsWith("8")) {
                        digits = "7" + digits.substring(1);
                    }
                    if (!digits.isEmpty()) {
                        phone = "+7" + digits;
                    }
                }
                t.setDriverPhone(phone);
                t.setPlateNumber(plateField.getText());
                t.setStatus(statusCombo.getValue());
                return t;
            }
            return null;
        });

        dialog.showAndWait().ifPresent(t -> {
            try {
                transportDAO.add(t);
                loadTransports();
                DataManager.getInstance().refreshAllData();
            } catch (SQLException e) {
                showAlert("Ошибка: " + e.getMessage());
            }
        });
    }

    private void showEditTransportDialog(Transport transport) {
        Dialog<Transport> dialog = new Dialog<>();
        dialog.setTitle("Редактировать транспорт");

        VBox vbox = new VBox(10);
        vbox.setPadding(new Insets(10));

        TextField nameField = new TextField(transport.getName());
        TextField driverField = new TextField(transport.getDriverName());

        TextField phoneField = new TextField(transport.getDriverPhone());

        // Фильтр для телефона — только цифры, +, -, пробелы, скобки
        UnaryOperator<TextFormatter.Change> phoneFilter = change -> {
            String newText = change.getControlNewText();
            if (newText.matches("^[0-9+\\-\\s()]*$")) {
                return change;
            }
            return null;
        };
        phoneField.setTextFormatter(new TextFormatter<>(phoneFilter));

        // Автоматическое добавление +7 в начало при потере фокуса
        phoneField.focusedProperty().addListener((obs, oldVal, newVal) -> {
            if (!newVal) {
                String text = phoneField.getText().trim();
                if (!text.isEmpty() && !text.startsWith("+7") && !text.startsWith("8")) {
                    String digits = text.replaceAll("[^0-9]", "");
                    if (!digits.isEmpty()) {
                        if (digits.startsWith("8")) {
                            digits = "7" + digits.substring(1);
                        }
                        phoneField.setText("+7" + digits);
                    }
                } else if (text.startsWith("8")) {
                    String digits = text.substring(1).replaceAll("[^0-9]", "");
                    if (!digits.isEmpty()) {
                        phoneField.setText("+7" + digits);
                    }
                }
            }
        });

        TextField plateField = new TextField(transport.getPlateNumber());
        ComboBox<String> statusCombo = new ComboBox<>();
        statusCombo.getItems().addAll("Свободен", "В пути", "На загрузке");
        statusCombo.setValue(transport.getStatus());

        Label phoneHint = new Label("📞 Автоматически добавится +7");
        phoneHint.setStyle("-fx-text-fill: #6c757d; -fx-font-size: 11px;");

        vbox.getChildren().addAll(
                new Label("Название:*"), nameField,
                new Label("Водитель:"), driverField,
                new Label("Телефон водителя:"), phoneField, phoneHint,
                new Label("Госномер:*"), plateField,
                new Label("Статус:"), statusCombo
        );

        dialog.getDialogPane().setContent(vbox);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(button -> {
            if (button == ButtonType.OK) {
                transport.setName(nameField.getText());
                transport.setDriverName(driverField.getText());

                // Обработка телефона
                String phone = phoneField.getText().trim();
                if (!phone.isEmpty() && !phone.startsWith("+7")) {
                    String digits = phone.replaceAll("[^0-9]", "");
                    if (digits.startsWith("8")) {
                        digits = "7" + digits.substring(1);
                    }
                    if (!digits.isEmpty()) {
                        phone = "+7" + digits;
                    }
                }
                transport.setDriverPhone(phone);
                transport.setPlateNumber(plateField.getText());
                transport.setStatus(statusCombo.getValue());
                return transport;
            }
            return null;
        });

        dialog.showAndWait().ifPresent(t -> {
            try {
                transportDAO.update(t);
                loadTransports();
                DataManager.getInstance().refreshAllData();
            } catch (SQLException e) {
                showAlert("Ошибка: " + e.getMessage());
            }
        });
    }

    private void deleteTransport(Transport transport) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Подтверждение");
        confirm.setHeaderText("Удалить " + transport.getName() + "?");
        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    transportDAO.delete(transport.getId());
                    loadTransports();
                    DataManager.getInstance().refreshAllData();
                } catch (SQLException e) {
                    showAlert("Ошибка: " + e.getMessage());
                }
            }
        });
    }

    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Информация");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}