package com.example.util;

import com.example.controller.ContainersController;
import com.example.controller.ContractorsController;
import com.example.controller.MovementsController;
import com.example.controller.TransportsController;

public class DataManager {

    private static DataManager instance;

    private ContractorsController contractorsController;
    private ContainersController containersController;
    private MovementsController movementsController;
    private TransportsController transportsController;

    private DataManager() {}

    public static DataManager getInstance() {
        if (instance == null) {
            instance = new DataManager();
        }
        return instance;
    }

    public void setContractorsController(ContractorsController controller) {
        this.contractorsController = controller;
    }

    public void setContainersController(ContainersController controller) {
        this.containersController = controller;
    }

    public void setMovementsController(MovementsController controller) {
        this.movementsController = controller;
    }

    public void setTransportsController(TransportsController controller) {
        this.transportsController = controller;
    }

    public void refreshAllData() {
        if (contractorsController != null) contractorsController.refreshData();
        if (containersController != null) containersController.refreshData();
        if (movementsController != null) movementsController.refreshData();
        if (transportsController != null) transportsController.refreshData();
    }
}