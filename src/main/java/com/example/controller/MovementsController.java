package com.example.controller;

import com.example.dao.ContainerDAO;
import com.example.dao.ContractorDAO;
import com.example.dao.MovementDAO;
import com.example.dao.TransportDAO;
import com.example.model.Container;
import com.example.model.ContainerMovement;
import com.example.model.Contractor;
import com.example.model.Transport;
import com.example.util.DataManager;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class MovementsController {

    private MovementDAO movementDAO = new MovementDAO();
    private ContainerDAO containerDAO = new ContainerDAO();
    private ContractorDAO contractorDAO = new ContractorDAO();
    private TransportDAO transportDAO = new TransportDAO();
    private ObservableList<ContainerMovement> movementList = FXCollections.observableArrayList();
    private TableView<ContainerMovement> tableView;

    public VBox createMovementsPanel() {
        VBox vbox = new VBox(10);
        vbox.setPadding(new Insets(15));

        HBox filterBox = createFilterBox();
        tableView = createTableView();
        HBox actionBox = createActionButtons();

        vbox.getChildren().addAll(filterBox, tableView, actionBox);
        loadMovements();

        DataManager.getInstance().setMovementsController(this);
        return vbox;
    }

    public void refreshData() {
        loadMovements();
    }

    private HBox createFilterBox() {
        HBox filterBox = new HBox(10);

        ComboBox<String> statusFilter = new ComboBox<>();
        statusFilter.getItems().addAll("Все", "В пути", "Выполнено", "Отменено");
        statusFilter.setValue("Все");

        DatePicker dateFrom = new DatePicker();
        dateFrom.setPromptText("Дата с");
        DatePicker dateTo = new DatePicker();
        dateTo.setPromptText("Дата по");

        Button applyBtn = new Button("Применить фильтр");
        Button resetBtn = new Button("Сбросить");
        Button addBtn = new Button("➕ Добавить движение");

        applyBtn.setOnAction(e -> filterMovements(statusFilter.getValue(), dateFrom.getValue(), dateTo.getValue()));
        resetBtn.setOnAction(e -> {
            statusFilter.setValue("Все");
            dateFrom.setValue(null);
            dateTo.setValue(null);
            loadMovements();
        });
        addBtn.setOnAction(e -> showAddMovementDialog());

        filterBox.getChildren().addAll(
                new Label("Статус:"), statusFilter,
                new Label("Дата:"), dateFrom, dateTo,
                applyBtn, resetBtn, addBtn
        );

        return filterBox;
    }

    private TableView<ContainerMovement> createTableView() {
        TableView<ContainerMovement> tableView = new TableView<>();
        tableView.setItems(movementList);
        tableView.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<ContainerMovement, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        idCol.setPrefWidth(50);

        TableColumn<ContainerMovement, String> containerCol = new TableColumn<>("Тара");
        containerCol.setCellValueFactory(new PropertyValueFactory<>("containerCode"));
        containerCol.setPrefWidth(150);

        TableColumn<ContainerMovement, String> fromCol = new TableColumn<>("От кого");
        fromCol.setCellValueFactory(new PropertyValueFactory<>("fromContractorName"));
        fromCol.setPrefWidth(180);

        TableColumn<ContainerMovement, String> toCol = new TableColumn<>("Кому");
        toCol.setCellValueFactory(new PropertyValueFactory<>("toContractorName"));
        toCol.setPrefWidth(180);

        TableColumn<ContainerMovement, LocalDate> dateCol = new TableColumn<>("Дата");
        dateCol.setCellValueFactory(new PropertyValueFactory<>("movementDate"));
        dateCol.setPrefWidth(100);

        TableColumn<ContainerMovement, String> reasonCol = new TableColumn<>("Основание");
        reasonCol.setCellValueFactory(new PropertyValueFactory<>("reason"));
        reasonCol.setPrefWidth(120);

        TableColumn<ContainerMovement, Integer> qtyCol = new TableColumn<>("Кол-во");
        qtyCol.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        qtyCol.setPrefWidth(70);

        TableColumn<ContainerMovement, String> statusCol = new TableColumn<>("Статус");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        statusCol.setPrefWidth(100);
        statusCol.setCellFactory(column -> new TableCell<ContainerMovement, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);
                    switch (item) {
                        case "Выполнено":
                            setStyle("-fx-text-fill: #28a745; -fx-font-weight: bold;");
                            break;
                        case "В пути":
                            setStyle("-fx-text-fill: #ffc107; -fx-font-weight: bold;");
                            break;
                        case "Отменено":
                            setStyle("-fx-text-fill: #dc3545; -fx-font-weight: bold;");
                            break;
                        default:
                            setStyle("");
                    }
                }
            }
        });

        TableColumn<ContainerMovement, String> transportCol = new TableColumn<>("Транспорт");
        transportCol.setCellValueFactory(new PropertyValueFactory<>("transportDisplay"));
        transportCol.setPrefWidth(150);

        tableView.getColumns().addAll(idCol, containerCol, fromCol, toCol, dateCol, reasonCol, qtyCol, statusCol, transportCol);
        return tableView;
    }

    private HBox createActionButtons() {
        HBox actionBox = new HBox(10);

        ComboBox<String> statusChange = new ComboBox<>();
        statusChange.getItems().addAll("Выполнено", "Отменено");
        statusChange.setPromptText("Изменить статус на");
        statusChange.setDisable(true);

        Button applyStatusBtn = new Button("Применить");
        applyStatusBtn.setDisable(true);

        Button deleteBtn = new Button("Удалить");
        deleteBtn.setDisable(true);

        tableView.getSelectionModel().selectedItemProperty().addListener((obs, old, selected) -> {
            boolean hasSelected = selected != null;
            statusChange.setDisable(!hasSelected);
            applyStatusBtn.setDisable(!hasSelected);
            deleteBtn.setDisable(!hasSelected);

            if (selected != null && "Выполнено".equals(selected.getStatus())) {
                statusChange.setDisable(true);
                applyStatusBtn.setDisable(true);
            } else if (selected != null && "Отменено".equals(selected.getStatus())) {
                statusChange.setDisable(true);
                applyStatusBtn.setDisable(true);
            }
        });

        applyStatusBtn.setOnAction(e -> {
            ContainerMovement selected = tableView.getSelectionModel().getSelectedItem();
            if (selected != null) {
                updateMovementStatus(selected, statusChange.getValue());
            }
        });

        deleteBtn.setOnAction(e -> {
            ContainerMovement selected = tableView.getSelectionModel().getSelectedItem();
            if (selected != null) {
                deleteMovement(selected);
            }
        });

        actionBox.getChildren().addAll(statusChange, applyStatusBtn, deleteBtn);
        return actionBox;
    }

    private void loadMovements() {
        try {
            movementList.clear();
            movementList.addAll(movementDAO.getAll());
        } catch (Exception e) {
            showAlert("Ошибка загрузки: " + e.getMessage());
        }
    }

    private void filterMovements(String status, LocalDate dateFrom, LocalDate dateTo) {
        try {
            List<ContainerMovement> all = movementDAO.getAll();
            List<ContainerMovement> filtered = all.stream()
                    .filter(m -> status.equals("Все") || m.getStatus().equals(status))
                    .filter(m -> dateFrom == null || !m.getMovementDate().isBefore(dateFrom))
                    .filter(m -> dateTo == null || !m.getMovementDate().isAfter(dateTo))
                    .toList();
            movementList.clear();
            movementList.addAll(filtered);
        } catch (SQLException e) {
            showAlert("Ошибка фильтрации: " + e.getMessage());
        }
    }

    private void showAddMovementDialog() {
        Dialog<ContainerMovement> dialog = new Dialog<>();
        dialog.setTitle("Новое движение тары");
        dialog.setHeaderText("Заполните данные о перемещении тары");

        VBox vbox = new VBox(10);
        vbox.setPadding(new Insets(10));

        ComboBox<Container> containerCombo = new ComboBox<>();
        ComboBox<Contractor> fromCombo = new ComboBox<>();
        ComboBox<Contractor> toCombo = new ComboBox<>();
        ComboBox<Transport> transportCombo = new ComboBox<>();
        transportCombo.setPromptText("Выберите транспорт*");

        DatePicker datePicker = new DatePicker(LocalDate.now());

        datePicker.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                setDisable(empty || date.isBefore(LocalDate.now()));
            }
        });

        ComboBox<String> reasonCombo = new ComboBox<>();
        reasonCombo.getItems().addAll("Отгрузка", "Возврат", "Перемещение", "Инвентаризация");
        reasonCombo.setValue("Отгрузка");
        TextField quantityField = new TextField("1");
        ComboBox<String> statusCombo = new ComboBox<>();
        statusCombo.getItems().addAll("В пути", "Выполнено");
        statusCombo.setValue("В пути");

        Label errorLabel = new Label();
        errorLabel.setStyle("-fx-text-fill: red; -fx-font-size: 12px;");
        errorLabel.setVisible(false);

        Label transportErrorLabel = new Label();
        transportErrorLabel.setStyle("-fx-text-fill: red; -fx-font-size: 12px;");
        transportErrorLabel.setVisible(false);

        try {
            containerCombo.getItems().addAll(containerDAO.getAll());
            List<Contractor> contractors = contractorDAO.getAllContractors();
            fromCombo.getItems().addAll(contractors);
            toCombo.getItems().addAll(contractors);

            List<Transport> transports = transportDAO.getAvailableTransports();
            transportCombo.getItems().addAll(transports);

        } catch (SQLException e) {
            showAlert("Ошибка загрузки данных: " + e.getMessage());
        }

        fromCombo.valueProperty().addListener((obs, old, newVal) -> {
            checkSameContractor(fromCombo, toCombo, errorLabel);
        });

        toCombo.valueProperty().addListener((obs, old, newVal) -> {
            checkSameContractor(fromCombo, toCombo, errorLabel);
        });

        statusCombo.valueProperty().addListener((obs, old, newVal) -> {
            checkTransportRequired(statusCombo, transportCombo, transportErrorLabel);
        });

        transportCombo.valueProperty().addListener((obs, old, newVal) -> {
            checkTransportRequired(statusCombo, transportCombo, transportErrorLabel);
        });

        vbox.getChildren().addAll(
                new Label("Тара:*"), containerCombo,
                new Label("От кого:*"), fromCombo,
                new Label("Кому:*"), toCombo,
                new Label("Транспорт:*"), transportCombo,
                new Label("Дата:*"), datePicker,
                new Label("Основание:"), reasonCombo,
                new Label("Количество:"), quantityField,
                new Label("Статус:"), statusCombo,
                errorLabel,
                transportErrorLabel
        );

        dialog.getDialogPane().setContent(vbox);

        ButtonType okButtonType = new ButtonType("Создать", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(okButtonType, ButtonType.CANCEL);

        Button okButton = (Button) dialog.getDialogPane().lookupButton(okButtonType);
        okButton.setDisable(true);

        fromCombo.valueProperty().addListener((obs, old, newVal) -> {
            okButton.setDisable(isFormInvalid(containerCombo, fromCombo, toCombo, errorLabel, datePicker, statusCombo, transportCombo));
        });

        toCombo.valueProperty().addListener((obs, old, newVal) -> {
            okButton.setDisable(isFormInvalid(containerCombo, fromCombo, toCombo, errorLabel, datePicker, statusCombo, transportCombo));
        });

        containerCombo.valueProperty().addListener((obs, old, newVal) -> {
            okButton.setDisable(isFormInvalid(containerCombo, fromCombo, toCombo, errorLabel, datePicker, statusCombo, transportCombo));
        });

        datePicker.valueProperty().addListener((obs, old, newVal) -> {
            okButton.setDisable(isFormInvalid(containerCombo, fromCombo, toCombo, errorLabel, datePicker, statusCombo, transportCombo));
        });

        statusCombo.valueProperty().addListener((obs, old, newVal) -> {
            okButton.setDisable(isFormInvalid(containerCombo, fromCombo, toCombo, errorLabel, datePicker, statusCombo, transportCombo));
        });

        transportCombo.valueProperty().addListener((obs, old, newVal) -> {
            okButton.setDisable(isFormInvalid(containerCombo, fromCombo, toCombo, errorLabel, datePicker, statusCombo, transportCombo));
        });

        dialog.setResultConverter(button -> {
            if (button == okButtonType && containerCombo.getValue() != null
                    && fromCombo.getValue() != null && toCombo.getValue() != null) {

                if (fromCombo.getValue().getId() == toCombo.getValue().getId()) {
                    showAlert("Ошибка: Отправитель и получатель не могут быть одинаковыми!");
                    return null;
                }

                LocalDate selectedDate = datePicker.getValue();
                if (selectedDate.isBefore(LocalDate.now())) {
                    showAlert("Ошибка: Нельзя выбрать прошедшую дату!\nВыберите сегодняшнюю или будущую дату.");
                    return null;
                }

                String status = statusCombo.getValue();
                Transport selectedTransport = transportCombo.getValue();
                if ("В пути".equals(status) && selectedTransport == null) {
                    showAlert("Ошибка: Для статуса 'В пути' необходимо назначить транспорт!");
                    return null;
                }

                ContainerMovement m = new ContainerMovement();
                m.setContainerId(containerCombo.getValue().getId());
                m.setContainerCode(containerCombo.getValue().getCode());
                m.setFromContractorId(fromCombo.getValue().getId());
                m.setFromContractorName(fromCombo.getValue().getName());
                m.setToContractorId(toCombo.getValue().getId());
                m.setToContractorName(toCombo.getValue().getName());
                m.setMovementDate(selectedDate);
                m.setReason(reasonCombo.getValue());
                try {
                    m.setQuantity(Integer.parseInt(quantityField.getText()));
                } catch (NumberFormatException e) {
                    m.setQuantity(1);
                }
                m.setStatus(status);

                if (selectedTransport != null) {
                    m.setTransportId(selectedTransport.getId());
                    m.setTransportName(selectedTransport.getName());
                    m.setTransportPlateNumber(selectedTransport.getPlateNumber());
                }

                return m;
            }
            return null;
        });

        dialog.showAndWait().ifPresent(m -> {
            try {
                movementDAO.add(m);

                Container container = containerCombo.getValue();
                String movementStatus = m.getStatus();

                // Обновляем статус тары в зависимости от статуса движения
                updateContainerStatus(container, movementStatus, m.getToContractorName());

                // Обновляем статус транспорта, если он выбран и статус движения "В пути"
                Transport selectedTransport = transportCombo.getValue();
                if (selectedTransport != null && "В пути".equals(movementStatus)) {
                    selectedTransport.setStatus("В пути");
                    transportDAO.update(selectedTransport);
                }

                loadMovements();
                DataManager.getInstance().refreshAllData();
            } catch (Exception e) {
                showAlert("Ошибка: " + e.getMessage());
            }
        });
    }

    // Метод для обновления статуса тары
    private void updateContainerStatus(Container container, String movementStatus, String toContractorName) throws SQLException {
        switch (movementStatus) {
            case "В пути":
                container.setStatus("В пути");
                container.setLocation("Транспорт");
                break;
            case "Выполнено":
                container.setStatus("У контрагента");
                container.setLocation(toContractorName);
                break;
            case "Отменено":
                container.setStatus("На складе");
                container.setLocation("Склад");
                break;
            default:
                return;
        }
        containerDAO.update(container);
    }

    private void checkSameContractor(ComboBox<Contractor> fromCombo, ComboBox<Contractor> toCombo, Label errorLabel) {
        if (fromCombo.getValue() != null && toCombo.getValue() != null) {
            if (fromCombo.getValue().getId() == toCombo.getValue().getId()) {
                errorLabel.setText("❌ Ошибка: Отправитель и получатель не могут быть одинаковыми!");
                errorLabel.setVisible(true);
            } else {
                errorLabel.setVisible(false);
            }
        } else {
            errorLabel.setVisible(false);
        }
    }

    private void checkTransportRequired(ComboBox<String> statusCombo, ComboBox<Transport> transportCombo, Label transportErrorLabel) {
        if (statusCombo.getValue() != null && "В пути".equals(statusCombo.getValue())) {
            if (transportCombo.getValue() == null) {
                transportErrorLabel.setText("❌ Для статуса 'В пути' транспорт обязателен!");
                transportErrorLabel.setVisible(true);
            } else {
                transportErrorLabel.setVisible(false);
            }
        } else {
            transportErrorLabel.setVisible(false);
        }
    }

    private boolean isFormInvalid(ComboBox<Container> containerCombo, ComboBox<Contractor> fromCombo,
                                  ComboBox<Contractor> toCombo, Label errorLabel, DatePicker datePicker,
                                  ComboBox<String> statusCombo, ComboBox<Transport> transportCombo) {
        if (containerCombo.getValue() == null || fromCombo.getValue() == null ||
                toCombo.getValue() == null || datePicker.getValue() == null || statusCombo.getValue() == null) {
            return true;
        }
        if (fromCombo.getValue().getId() == toCombo.getValue().getId()) {
            return true;
        }
        if (datePicker.getValue().isBefore(LocalDate.now())) {
            return true;
        }
        if ("В пути".equals(statusCombo.getValue()) && transportCombo.getValue() == null) {
            return true;
        }
        return false;
    }

    private void updateMovementStatus(ContainerMovement movement, String newStatus) {
        if (newStatus == null) {
            showAlert("Выберите статус");
            return;
        }

        try {
            movementDAO.updateStatus(movement.getId(), newStatus);

            // Обновляем статус тары
            Container container = containerDAO.getAll().stream()
                    .filter(c -> c.getId() == movement.getContainerId())
                    .findFirst()
                    .orElse(null);

            if (container != null) {
                updateContainerStatus(container, newStatus, movement.getToContractorName());
            }

            // Обновляем статус транспорта
            if (movement.getTransportId() > 0) {
                if ("Выполнено".equals(newStatus) || "Отменено".equals(newStatus)) {
                    transportDAO.updateStatus(movement.getTransportId(), "Свободен");
                }
            }

            loadMovements();
            DataManager.getInstance().refreshAllData();
            showAlert("Статус изменен на " + newStatus, Alert.AlertType.INFORMATION);
        } catch (Exception e) {
            showAlert("Ошибка: " + e.getMessage());
        }
    }

    private void deleteMovement(ContainerMovement movement) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Подтверждение");
        confirm.setHeaderText("Удалить движение?");
        confirm.setContentText("Движение тары " + movement.getContainerCode() + " будет удалено");

        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    // Если удаляем движение, освобождаем транспорт
                    if (movement.getTransportId() > 0 && "В пути".equals(movement.getStatus())) {
                        transportDAO.updateStatus(movement.getTransportId(), "Свободен");
                    }

                    // Возвращаем тару на склад
                    Container container = containerDAO.getAll().stream()
                            .filter(c -> c.getId() == movement.getContainerId())
                            .findFirst()
                            .orElse(null);
                    if (container != null) {
                        container.setStatus("На складе");
                        container.setLocation("Склад");
                        containerDAO.update(container);
                    }

                    movementDAO.delete(movement.getId());
                    loadMovements();
                    DataManager.getInstance().refreshAllData();
                } catch (Exception e) {
                    showAlert("Ошибка: " + e.getMessage());
                }
            }
        });
    }

    private void showAlert(String message) {
        showAlert(message, Alert.AlertType.WARNING);
    }

    private void showAlert(String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle("Информация");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}