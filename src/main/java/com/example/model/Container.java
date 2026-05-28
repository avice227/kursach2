package com.example.model;

import java.time.LocalDate;

public class Container {
    private int id;
    private String code;           // Уникальный номер/штрихкод тары
    private String type;           // Паллета, бочка, контейнер, ящик
    private String material;       // Пластик, металл, дерево
    private double capacity;       // Вместимость (литры, кг)
    private String status;         // "На складе", "В пути", "У контрагента"
    private String location;       // Где находится (название склада/цеха)
    private LocalDate createdDate;

    public Container() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getMaterial() { return material; }
    public void setMaterial(String material) { this.material = material; }

    public double getCapacity() { return capacity; }
    public void setCapacity(double capacity) { this.capacity = capacity; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public LocalDate getCreatedDate() { return createdDate; }
    public void setCreatedDate(LocalDate createdDate) { this.createdDate = createdDate; }

    @Override
    public String toString() {
        return code + " - " + type;
    }
}