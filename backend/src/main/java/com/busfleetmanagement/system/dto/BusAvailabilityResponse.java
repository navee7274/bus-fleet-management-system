package com.busfleetmanagement.system.dto;

import java.math.BigDecimal;

public class BusAvailabilityResponse {
    private String busRegistrationNo;
    private Integer passengerCapacity;
    private BigDecimal costForHillSideRoutes;
    private BigDecimal costForPlainRoutes;
    private String notes;



    public Integer getPassengerCapacity() {
        return passengerCapacity;
    }

    public void setPassengerCapacity(Integer passengerCapacity) {
        this.passengerCapacity = passengerCapacity;
    }

    public BigDecimal getCostForHillSideRoutes() {
        return costForHillSideRoutes;
    }

    public void setCostForHillSideRoutes(BigDecimal costForHillSideRoutes) {
        this.costForHillSideRoutes = costForHillSideRoutes;
    }

    public BigDecimal getCostForPlainRoutes() {
        return costForPlainRoutes;
    }

    public void setCostForPlainRoutes(BigDecimal costForPlainRoutes) {
        this.costForPlainRoutes = costForPlainRoutes;
    }

    public String getBusRegistrationNo() {
        return busRegistrationNo;
    }

    public void setBusRegistrationNo(String busRegistrationNo) {
        this.busRegistrationNo = busRegistrationNo;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
