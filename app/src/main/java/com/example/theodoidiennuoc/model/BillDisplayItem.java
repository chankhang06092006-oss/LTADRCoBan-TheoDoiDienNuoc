package com.example.theodoidiennuoc.model;

public class BillDisplayItem {
    public static final String TYPE_ELECTRIC = "ELECTRIC";
    public static final String TYPE_WATER = "WATER";

    private final UtilityBill bill;
    private final String displayType;

    public BillDisplayItem(UtilityBill bill, String displayType) {
        this.bill = bill;
        this.displayType = displayType;
    }

    public UtilityBill getBill() {
        return bill;
    }

    public String getDisplayType() {
        return displayType;
    }

    public boolean isElectric() {
        return TYPE_ELECTRIC.equals(displayType);
    }
}

