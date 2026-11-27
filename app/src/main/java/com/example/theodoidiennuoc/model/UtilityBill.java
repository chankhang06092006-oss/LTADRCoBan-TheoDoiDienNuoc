package com.example.theodoidiennuoc.model;

import java.io.Serializable;

public class UtilityBill implements Serializable {
    private int id;
    private String roomCode;
    private String periodMonth;
    private int elecOld;
    private int elecNew;
    private int elecPrice;
    private int waterOld;
    private int waterNew;
    private int waterPrice;
    private String status;
    private String createdDate;

    public UtilityBill(int id, String roomCode, String periodMonth,
                       int elecOld, int elecNew, int elecPrice,
                       int waterOld, int waterNew, int waterPrice,
                       String status, String createdDate) {
        this.id = id;
        this.roomCode = roomCode;
        this.periodMonth = periodMonth;
        this.elecOld = elecOld;
        this.elecNew = elecNew;
        this.elecPrice = elecPrice;
        this.waterOld = waterOld;
        this.waterNew = waterNew;
        this.waterPrice = waterPrice;
        this.status = status;
        this.createdDate = createdDate;
    }
    public int getId() {
        return id;
    }
    public String getRoomCode() {
        return roomCode;
    }
    public String getPeriodMonth() {
        return periodMonth;
    }
    public int getElecOld() {
        return elecOld;
    }
    public int getElecNew() {
        return elecNew;
    }
    public int getElecPrice() {
        return elecPrice;
    }
    public int getWaterOld() {
        return waterOld;
    }
    public int getWaterNew() {
        return waterNew;
    }
    public int getWaterPrice() {
        return waterPrice;
    }
    public String getStatus() {
        return status;
    }
    public String getCreatedDate() {
        return createdDate;
    }
    public int getElecUsage() {
        return Math.max(0, elecNew - elecOld);
    }
    public long getElecAmount() {
        return (long) getElecUsage() * elecPrice;
    }
    public int getWaterUsage() {
        return Math.max(0, waterNew - waterOld);
    }
    public long getWaterAmount() {
        return (long) getWaterUsage() * waterPrice;
    }
    public long getTotalAmount() {
        return getElecAmount() + getWaterAmount();
    }
    public boolean isPaid() {
        return "Đã thanh toán".equalsIgnoreCase(status);
    }
}

