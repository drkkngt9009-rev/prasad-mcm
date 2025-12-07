package com.revdau.mcm.enums.costsmart;

public enum MCNSubscriptionCostMetric {

    cost("cost"),
    quantity("quantity");

    private final String value;

    MCNSubscriptionCostMetric(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

}
