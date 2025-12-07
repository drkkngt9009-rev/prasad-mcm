package com.revdau.mcm.enums.costsmart;

public enum MCNSubscriptionCostField {

    skuName("skuName"),
    planType("planType");

    private final String value;

    MCNSubscriptionCostField(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}
