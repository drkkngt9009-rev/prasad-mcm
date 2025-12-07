package com.revdau.mcm.enums.costsmart;

public enum SubscriptionCostMetrics {

    skuName("cost");

    private final String value;

    SubscriptionCostMetrics(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

}
