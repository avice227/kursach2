package com.example.controller;

import com.example.dao.ContractorDAO;
import com.example.model.Contractor;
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
import java.util.List;
import java.util.function.UnaryOperator;

public class ContractorsController {

    private ContractorDAO contractorDAO = new ContractorDAO();
    private ObservableList<Contractor> contractorList = FXCollections.observableArrayList();
    private TableView<Contractor> tableView;

    public VBox createContractorsPanel() {
        VBox vbox = new VBox(10);
        vbox.setPadding(new Insets(15));

        HBox searchBox = createSearchBox();
        tableView = createTableView();
        HBox actionBox = createActionButtons();

        vbox.getChildren().addAll(searchBox, tableView, actionBox);
        loadContractors();

        DataManager.getInstance().setContractorsController(this);
        return vbox;
    }

    public void refreshData() {
        loadContractors();
    }

    private HBox createSearchBox() {
        HBox searchBox = new HBox(10);
        TextField searchField = new TextField();
        searchField.setPromptText("Поиск по имени, телефону, email...");
        searchField.setPrefWidth(400);

        Button searchBtn = new Button("🔍 Найти");
        Button resetBtn = new Button("Сбросить");
        Button addBtn = new Button("➕ Добавить контрагента");

        searchBtn.setOnAction(e -> searchContractors(searchField.getText()));
        resetBtn.setOnAction(e -> {
            searchField.clear();
            loadContractors();
        });
        addBtn.setOnAction(e -> showAddContractorDialog());

        searchBox.getChildren().addAll(searchField, searchBtn, resetBtn, addBtn);
        return searchBox;
    }

    private TableView<Contractor> createTableView() {
        TableView<Contractor> tableView = new TableView<>();
        tableView.setItems(contractorList);
        tableView.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<Contractor, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        idCol.setPrefWidth(50);

        TableColumn<Contractor, String> nameCol = new TableColumn<>("Название");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        nameCol.setPrefWidth(200);

        TableColumn<Contractor, String> typeCol = new TableColumn<>("Тип");
        typeCol.setCellValueFactory(new PropertyValueFactory<>("type"));
        typeCol.setPrefWidth(120);

        TableColumn<Contractor, String> phoneCol = new TableColumn<>("Телефон");
        phoneCol.setCellValueFactory(new PropertyValueFactory<>("phone"));
        phoneCol.setPrefWidth(120);

        TableColumn<Contractor, String> emailCol = new TableColumn<>("Email");
        emailCol.setCellValueFactory(new PropertyValueFactory<>("email"));
        emailCol.setPrefWidth(150);

        TableColumn<Contractor, String> addressCol = new TableColumn<>("Адрес");
        addressCol.setCellValueFactory(new PropertyValueFactory<>("address"));
        addressCol.setPrefWidth(200);

        tableView.getColumns().addAll(idCol, nameCol, typeCol, phoneCol, emailCol, addressCol);

        return tableView;
    }

    private HBox createActionButtons() {
        HBox actionBox = new HBox(10);
        Button editBtn = new Button("Редактировать");
        Button deleteBtn = new Button("Удалить");

        editBtn.setOnAction(e -> {
            Contractor selected = tableView.getSelectionModel().getSelectedItem();
            if (selected != null) {
                showEditContractorDialog(selected);
            } else {
                showAlert("Выберите контрагента для редактирования");
            }
        });

        deleteBtn.setOnAction(e -> {
            Contractor selected = tableView.getSelectionModel().getSelectedItem();
            if (selected != null) {
                deleteContractor(selected);
            } else {
                showAlert("Выберите контрагента для удаления");
            }
        });

        actionBox.getChildren().addAll(editBtn, deleteBtn);
        return actionBox;
    }

    private void loadContractors() {
        try {
            contractorList.clear();
            contractorList.addAll(contractorDAO.getAllContractors());
        } catch (Exception e) {
            showAlert("Ошибка загрузки: " + e.getMessage());
        }
    }

    private void searchContractors(String text) {
        if (text == null || text.trim().isEmpty()) {
            loadContractors();
            return;
        }
        try {
            contractorList.clear();
            contractorList.addAll(contractorDAO.search(text));
        } catch (Exception e) {
            showAlert("Ошибка поиска: " + e.getMessage());
        }
    }

    // Проверка корректности email (если не пустой)
    private boolean isValidEmailFormat(String email) {
        if (email == null || email.trim().isEmpty()) {
            return true; // Пустой email допустим
        }
        String emailTrimmed = email.trim();
        int atIndex = emailTrimmed.indexOf('@');
        if (atIndex <= 0 || atIndex == emailTrimmed.length() - 1) {
            return false; // Нет @ или @ в начале/конце
        }
        String afterAt = emailTrimmed.substring(atIndex + 1);
        int dotIndex = afterAt.indexOf('.');
        if (dotIndex <= 0 || dotIndex == afterAt.length() - 1) {
            return false; // Нет точки после @ или точка в начале/конце домена
        }
        return true;
    }

    private void showAddContractorDialog() {
        Dialog<Contractor> dialog = new Dialog<>();
        dialog.setTitle("Добавить контрагента");
        dialog.setHeaderText("Введите данные нового контрагента");

        VBox vbox = new VBox(10);
        vbox.setPadding(new Insets(10));

        TextField nameField = new TextField();
        nameField.setPromptText("Название*");

        ComboBox<String> typeCombo = new ComboBox<>();
        typeCombo.getItems().addAll("Производство", "Склад", "Поставщик");
        typeCombo.setValue("Поставщик");

        TextField phoneField = new TextField();
        phoneField.setPromptText("Телефон");

        // Фильтр для телефона
        UnaryOperator<TextFormatter.Change> phoneFilter = change -> {
            String newText = change.getControlNewText();
            if (newText.matches("^[0-9+\\-\\s()]*$")) {
                return change;
            }
            return null;
        };
        phoneField.setTextFormatter(new TextFormatter<>(phoneFilter));

        // Автоматическое добавление +7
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

        TextField emailField = new TextField();
        emailField.setPromptText("Email (example@mail.ru)");

        TextField addressField = new TextField();
        addressField.setPromptText("Адрес");

        Label phoneHint = new Label("📞 Автоматически добавится +7");
        phoneHint.setStyle("-fx-text-fill: #6c757d; -fx-font-size: 11px;");

        Label emailHint = new Label("📧 Email должен содержать @ и точку (например: name@domain.ru)");
        emailHint.setStyle("-fx-text-fill: #6c757d; -fx-font-size: 11px;");

        vbox.getChildren().addAll(
                new Label("Название:*"), nameField,
                new Label("Тип:"), typeCombo,
                new Label("Телефон:"), phoneField, phoneHint,
                new Label("Email:"), emailField, emailHint,
                new Label("Адрес:"), addressField
        );

        dialog.getDialogPane().setContent(vbox);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(button -> {
            if (button == ButtonType.OK && !nameField.getText().trim().isEmpty()) {

                // Проверка email
                String email = emailField.getText().trim();
                if (!email.isEmpty() && !isValidEmailFormat(email)) {
                    showAlert("Ошибка: Неверный формат email!\nEmail должен содержать '@' и точку после неё (например: user@domain.ru)");
                    return null;
                }

                Contractor c = new Contractor();
                c.setName(nameField.getText().trim());
                c.setType(typeCombo.getValue());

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
                c.setPhone(phone);
                c.setEmail(email);
                c.setAddress(addressField.getText().trim());
                return c;
            }
            return null;
        });

        dialog.showAndWait().ifPresent(c -> {
            try {
                contractorDAO.addContractor(c);
                loadContractors();
                DataManager.getInstance().refreshAllData();
            } catch (Exception e) {
                showAlert("Ошибка: " + e.getMessage());
            }
        });
    }

    private void showEditContractorDialog(Contractor contractor) {
        Dialog<Contractor> dialog = new Dialog<>();
        dialog.setTitle("Редактировать контрагента");

        VBox vbox = new VBox(10);
        vbox.setPadding(new Insets(10));

        TextField nameField = new TextField(contractor.getName());
        ComboBox<String> typeCombo = new ComboBox<>();
        typeCombo.getItems().addAll("Производство", "Склад", "Поставщик");
        typeCombo.setValue(contractor.getType());

        TextField phoneField = new TextField(contractor.getPhone());

        // Фильтр для телефона
        UnaryOperator<TextFormatter.Change> phoneFilter = change -> {
            String newText = change.getControlNewText();
            if (newText.matches("^[0-9+\\-\\s()]*$")) {
                return change;
            }
            return null;
        };
        phoneField.setTextFormatter(new TextFormatter<>(phoneFilter));

        // Автоматическое добавление +7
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

        TextField emailField = new TextField(contractor.getEmail());
        emailField.setPromptText("Email (example@mail.ru)");

        TextField addressField = new TextField(contractor.getAddress());

        Label phoneHint = new Label("📞 Автоматически добавится +7");
        phoneHint.setStyle("-fx-text-fill: #6c757d; -fx-font-size: 11px;");

        Label emailHint = new Label("📧 Email должен содержать @ и точку (например: name@domain.ru)");
        emailHint.setStyle("-fx-text-fill: #6c757d; -fx-font-size: 11px;");

        vbox.getChildren().addAll(
                new Label("Название:*"), nameField,
                new Label("Тип:"), typeCombo,
                new Label("Телефон:"), phoneField, phoneHint,
                new Label("Email:"), emailField, emailHint,
                new Label("Адрес:"), addressField
        );

        dialog.getDialogPane().setContent(vbox);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(button -> {
            if (button == ButtonType.OK && !nameField.getText().trim().isEmpty()) {

                // Проверка email
                String email = emailField.getText().trim();
                if (!email.isEmpty() && !isValidEmailFormat(email)) {
                    showAlert("Ошибка: Неверный формат email!\nEmail должен содержать '@' и точку после неё (например: user@domain.ru)");
                    return null;
                }

                contractor.setName(nameField.getText().trim());
                contractor.setType(typeCombo.getValue());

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
                contractor.setPhone(phone);
                contractor.setEmail(email);
                contractor.setAddress(addressField.getText().trim());
                return contractor;
            }
            return null;
        });

        dialog.showAndWait().ifPresent(c -> {
            try {
                contractorDAO.updateContractor(c);
                loadContractors();
                DataManager.getInstance().refreshAllData();
            } catch (Exception e) {
                showAlert("Ошибка: " + e.getMessage());
            }
        });
    }

    private void deleteContractor(Contractor contractor) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Подтверждение");
        confirm.setHeaderText("Удалить " + contractor.getName() + "?");
        confirm.setContentText("Все связанные движения тары также будут удалены!");

        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    contractorDAO.deleteContractor(contractor.getId());
                    loadContractors();
                    DataManager.getInstance().refreshAllData();
                } catch (Exception e) {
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