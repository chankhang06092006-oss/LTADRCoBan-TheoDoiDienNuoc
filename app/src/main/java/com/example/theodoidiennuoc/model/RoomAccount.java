package com.example.theodoidiennuoc.model;

import java.io.Serializable;

public class RoomAccount implements Serializable {
    private String roomCode;
    private String password;
    private String tenantName;
    private String phone;
    private String floorInfo;
    private String startDate;
    private int defaultElecPrice;
    private int defaultWaterPrice;

    public RoomAccount(String roomCode, String password, String tenantName, String phone,
                       String floorInfo, String startDate, int defaultElecPrice, int defaultWaterPrice) {
        this.roomCode = roomCode;
        this.password = password;
        this.tenantName = tenantName;
        this.phone = phone;
        this.floorInfo = floorInfo;
        this.startDate = startDate;
        this.defaultElecPrice = defaultElecPrice;
        this.defaultWaterPrice = defaultWaterPrice;
    }

    public String getRoomCode() {
        return roomCode;
    }

    public String getPassword() {
        return password;
    }

    public String getTenantName() {
        return tenantName;
    }

    public String getPhone() {
        return phone;
    }

    public String getFloorInfo() {
        return floorInfo;
    }

    public String getStartDate() {
        return startDate;
    }

    public int getDefaultElecPrice() {
        return defaultElecPrice;
    }

    public int getDefaultWaterPrice() {
        return defaultWaterPrice;
    }
}

