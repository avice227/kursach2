package com.example.controller;

import com.example.dao.ContainerDAO;
import com.example.model.Container;
import com.example.util.DataManager;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class ContainersController {

    private ContainerDAO containerDAO = new ContainerDAO();
    private ObservableList<Container> containerList = FXCollections.observableArrayList();
    private TableView<Container> tableView;

    public VBox createContainersPanel() {
        VBox vbox = new VBox(10);
        vbox.setPadding(new Insets(15));

        HBox searchBox = createSearchBox();
        tableView = createTableView();
        HBox actionBox = createActionButtons();

        vbox.getChildren().addAll(searchBox, tableView, actionBox);
        loadContainers();

        DataManager.getInstance().setContainersController(this);
        return vbox;
    }

    public void refreshData() {
        loadContainers();
    }

    private HBox createSearchBox() {
        HBox searchBox = new HBox(10);
        TextField searchField = new TextField();
        searchField.setPromptText("Поиск по коду, типу, местоположению...");
        searchField.setPrefWidth(400);

        Button searchBtn = new Button("🔍 Найти");
        Button resetBtn = new Button("Сбросить");
        Button addBtn = new Button("➕ Добавить тару");

        searchBtn.setOnAction(e -> searchContainers(searchField.getText()));
        resetBtn.setOnAction(e -> {
            searchField.clear();
            loadContainers();
        });
        addBtn.setOnAction(e -> showAddContainerDialog());

        searchBox.getChildren().addAll(searchField, searchBtn, resetBtn, addBtn);
        return searchBox;
    }

    private TableView<Container> createTableView() {
        TableView<Container> tableView = new TableView<>();
        tableView.setItems(containerList);
        tableView.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<Container, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        idCol.setPrefWidth(50);

        TableColumn<Container, String> codeCol = new TableColumn<>("Код/Штрихкод");
        codeCol.setCellValueFactory(new PropertyValueFactory<>("code"));
        codeCol.setPrefWidth(150);

        TableColumn<Container, String> typeCol = new TableColumn<>("Тип");
        typeCol.setCellValueFactory(new PropertyValueFactory<>("type"));
        typeCol.setPrefWidth(100);

        TableColumn<Container, String> materialCol = new TableColumn<>("Материал");
        materialCol.setCellValueFactory(new PropertyValueFactory<>("material"));
        materialCol.setPrefWidth(100);

        TableColumn<Container, Double> capacityCol = new TableColumn<>("Вместимость");
        capacityCol.setCellValueFactory(new PropertyValueFactory<>("capacity"));
        capacityCol.setPrefWidth(100);

        TableColumn<Container, String> statusCol = new TableColumn<>("Статус");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        statusCol.setPrefWidth(120);
        statusCol.setCellFactory(column -> new TableCell<Container, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);
                    switch (item) {
                        case "На складе":
                            setStyle("-fx-text-fill: #28a745; -fx-font-weight: bold;");
                            break;
                        case "В пути":
                            setStyle("-fx-text-fill: #ffc107; -fx-font-weight: bold;");
                            break;
                        case "У контрагента":
                            setStyle("-fx-text-fill: #007bff; -fx-font-weight: bold;");
                            break;
                        default:
                            setStyle("");
                    }
                }
            }
        });

        TableColumn<Container, String> locationCol = new TableColumn<>("Местоположение");
        locationCol.setCellValueFactory(new PropertyValueFactory<>("location"));
        locationCol.setPrefWidth(150);

        tableView.getColumns().addAll(idCol, codeCol, typeCol, materialCol, capacityCol, statusCol, locationCol);
        return tableView;
    }

    private HBox createActionButtons() {
        HBox actionBox = new HBox(10);
        Button editBtn = new Button("Редактировать");
        Button deleteBtn = new Button("Удалить");

        editBtn.setOnAction(e -> {
            Container selected = tableView.getSelectionModel().getSelectedItem();
            if (selected != null) {
                showEditContainerDialog(selected);
            } else {
                showAlert("Выберите тару для редактирования");
            }
        });

        deleteBtn.setOnAction(e -> {
            Container selected = tableView.getSelectionModel().getSelectedItem();
            if (selected != null) {
                deleteContainer(selected);
            } else {
                showAlert("Выберите тару для удаления");
            }
        });

        actionBox.getChildren().addAll(editBtn, deleteBtn);
        return actionBox;
    }

    private void loadContainers() {
        try {
            containerList.clear();
            containerList.addAll(containerDAO.getAll());
        } catch (Exception e) {
            showAlert("Ошибка загрузки: " + e.getMessage());
        }
    }

    private void searchContainers(String text) {
        if (text == null || text.trim().isEmpty()) {
            loadContainers();
            return;
        }
        try {
            containerList.clear();
            containerList.addAll(containerDAO.search(text));
        } catch (Exception e) {
            showAlert("Ошибка поиска: " + e.getMessage());
        }
    }

    private void showAddContainerDialog() {
        Dialog<Container> dialog = new Dialog<>();
        dialog.setTitle("Добавить тару");
        dialog.setHeaderText("Введите данные тары");

        VBox vbox = new VBox(10);
        vbox.setPadding(new Insets(10));

        TextField codeField = new TextField();
        codeField.setPromptText("Код/Штрихкод*");

        ComboBox<String> typeCombo = new ComboBox<>();
        typeCombo.getItems().addAll("Паллета", "Бочка", "Контейнер", "Ящик", "Канистра");
        typeCombo.setValue("Паллета");

        ComboBox<String> materialCombo = new ComboBox<>();
        materialCombo.getItems().addAll("Пластик", "Металл", "Дерево", "Стекло");
        materialCombo.setValue("Пластик");

        TextField capacityField = new TextField();
        capacityField.setPromptText("Вместимость (л/кг)");

        ComboBox<String> statusCombo = new ComboBox<>();
        statusCombo.getItems().addAll("На складе", "В пути", "У контрагента");
        statusCombo.setValue("На складе");

        TextField locationField = new TextField();
        locationField.setPromptText("Местоположение (склад/цех)");

        vbox.getChildren().addAll(
                new Label("Код/Штрихкод:*"), codeField,
                new Label("Тип:"), typeCombo,
                new Label("Материал:"), materialCombo,
                new Label("Вместимость:"), capacityField,
                new Label("Статус:"), statusCombo,
                new Label("Местоположение:"), locationField
        );

        dialog.getDialogPane().setContent(vbox);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(button -> {
            if (button == ButtonType.OK && !codeField.getText().trim().isEmpty()) {
                Container c = new Container();
                c.setCode(codeField.getText().trim());
                c.setType(typeCombo.getValue());
                c.setMaterial(materialCombo.getValue());
                try {
                    c.setCapacity(Double.parseDouble(capacityField.getText()));
                } catch (NumberFormatException e) {
                    c.setCapacity(0);
                }
                c.setStatus(statusCombo.getValue());
                c.setLocation(locationField.getText());
                return c;
            }
            return null;
        });

        dialog.showAndWait().ifPresent(c -> {
            try {
                containerDAO.add(c);
                loadContainers();
                DataManager.getInstance().refreshAllData();
            } catch (Exception e) {
                showAlert("Ошибка: " + e.getMessage());
            }
        });
    }

    private void showEditContainerDialog(Container container) {
        Dialog<Container> dialog = new Dialog<>();
        dialog.setTitle("Редактировать тару");

        VBox vbox = new VBox(10);
        vbox.setPadding(new Insets(10));

        TextField codeField = new TextField(container.getCode());
        ComboBox<String> typeCombo = new ComboBox<>();
        typeCombo.getItems().addAll("Паллета", "Бочка", "Контейнер", "Ящик", "Канистра");
        typeCombo.setValue(container.getType());
        ComboBox<String> materialCombo = new ComboBox<>();
        materialCombo.getItems().addAll("Пластик", "Металл", "Дерево", "Стекло");
        materialCombo.setValue(container.getMaterial());
        TextField capacityField = new TextField(String.valueOf(container.getCapacity()));
        ComboBox<String> statusCombo = new ComboBox<>();
        statusCombo.getItems().addAll("На складе", "В пути", "У контрагента");
        statusCombo.setValue(container.getStatus());
        TextField locationField = new TextField(container.getLocation());

        vbox.getChildren().addAll(
                new Label("Код/Штрихкод:*"), codeField,
                new Label("Тип:"), typeCombo,
                new Label("Материал:"), materialCombo,
                new Label("Вместимость:"), capacityField,
                new Label("Статус:"), statusCombo,
                new Label("Местоположение:"), locationField
        );

        dialog.getDialogPane().setContent(vbox);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(button -> {
            if (button == ButtonType.OK && !codeField.getText().trim().isEmpty()) {
                container.setCode(codeField.getText().trim());
                container.setType(typeCombo.getValue());
                container.setMaterial(materialCombo.getValue());
                try {
                    container.setCapacity(Double.parseDouble(capacityField.getText()));
                } catch (NumberFormatException e) {
                    container.setCapacity(0);
                }
                container.setStatus(statusCombo.getValue());
                container.setLocation(locationField.getText());
                return container;
            }
            return null;
        });

        dialog.showAndWait().ifPresent(c -> {
            try {
                containerDAO.update(c);
                loadContainers();
                DataManager.getInstance().refreshAllData();
            } catch (Exception e) {
                showAlert("Ошибка: " + e.getMessage());
            }
        });
    }

    private void deleteContainer(Container container) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Подтверждение");
        confirm.setHeaderText("Удалить тару " + container.getCode() + "?");
        confirm.setContentText("Все связанные движения также будут удалены!");

        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    containerDAO.delete(container.getId());
                    loadContainers();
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