package com.revdau.mcm.enums.costsmart;

public enum CostMetrics {

    cost("cost"),
    quantity("quantity");


    private final String value;

    CostMetrics(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

}
