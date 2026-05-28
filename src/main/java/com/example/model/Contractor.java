package com.example.model;

import java.time.LocalDate;

public class Contractor {
    private int id;
    private String name;
    private String type; // "Производство", "Склад", "Поставщик"
    private String phone;
    private String email;
    private String address;
    private LocalDate createdDate;

    public Contractor() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public LocalDate getCreatedDate() { return createdDate; }
    public void setCreatedDate(LocalDate createdDate) { this.createdDate = createdDate; }

    @Override
    public String toString() {
        return name + " (" + type + ")";
    }
}