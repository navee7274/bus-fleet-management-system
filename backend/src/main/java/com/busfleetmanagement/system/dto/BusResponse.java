package com.busfleetmanagement.system.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class BusResponse {

    private String bRegistrationNo;
    private LocalDate purchaseDate;
    private BigDecimal purchasePrice;
    private Integer capacity;
    private String notes;
    private boolean active;
    private BigDecimal costMultiplier;

    public BusResponse() {
    }

    // Getters and Setters

    public String getBusRegistrationNo() {
        return bRegistrationNo;
    }

    public void setBusRegistrationNo(String bRegistrationNo) {
        this.bRegistrationNo = bRegistrationNo;
    }

    public LocalDate getPurchaseDate() {
        return purchaseDate;
    }

    public void setPurchaseDate(LocalDate purchaseDate) {
        this.purchaseDate = purchaseDate;
    }

    public BigDecimal getPurchasePrice() {
        return purchasePrice;
    }

    public void setPurchasePrice(BigDecimal purchasePrice) {
        this.purchasePrice = purchasePrice;
    }

    public Integer getCapacity() {
        return capacity;
    }

    public void setCapacity(Integer capacity) {
        this.capacity = capacity;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public BigDecimal getCostMultiplier() {return costMultiplier;}

    public void setCostMultiplier(BigDecimal costMultiplier) {this.costMultiplier = costMultiplier;}
}