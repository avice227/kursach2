package com.example.model;

import java.time.LocalDate;

public class ContainerMovement {
    private int id;
    private int containerId;
    private String containerCode;
    private int fromContractorId;
    private String fromContractorName;
    private int toContractorId;
    private String toContractorName;
    private LocalDate movementDate;
    private String reason;
    private int quantity;
    private String status;

    // Новые поля для транспорта
    private int transportId;
    private String transportName;
    private String transportPlateNumber;

    public ContainerMovement() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getContainerId() { return containerId; }
    public void setContainerId(int containerId) { this.containerId = containerId; }

    public String getContainerCode() { return containerCode; }
    public void setContainerCode(String containerCode) { this.containerCode = containerCode; }

    public int getFromContractorId() { return fromContractorId; }
    public void setFromContractorId(int fromContractorId) { this.fromContractorId = fromContractorId; }

    public String getFromContractorName() { return fromContractorName; }
    public void setFromContractorName(String fromContractorName) { this.fromContractorName = fromContractorName; }

    public int getToContractorId() { return toContractorId; }
    public void setToContractorId(int toContractorId) { this.toContractorId = toContractorId; }

    public String getToContractorName() { return toContractorName; }
    public void setToContractorName(String toContractorName) { this.toContractorName = toContractorName; }

    public LocalDate getMovementDate() { return movementDate; }
    public void setMovementDate(LocalDate movementDate) { this.movementDate = movementDate; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public int getTransportId() { return transportId; }
    public void setTransportId(int transportId) { this.transportId = transportId; }

    public String getTransportName() { return transportName; }
    public void setTransportName(String transportName) { this.transportName = transportName; }

    public String getTransportPlateNumber() { return transportPlateNumber; }
    public void setTransportPlateNumber(String transportPlateNumber) { this.transportPlateNumber = transportPlateNumber; }

    // Отображение транспорта
    public String getTransportDisplay() {
        if (transportName != null && !transportName.isEmpty()) {
            return transportName + " " + transportPlateNumber;
        }
        return "Не назначен";
    }
}