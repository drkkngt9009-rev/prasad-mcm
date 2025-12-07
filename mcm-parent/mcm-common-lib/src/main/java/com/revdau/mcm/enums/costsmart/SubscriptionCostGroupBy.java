package com.revdau.mcm.enums.costsmart;

public enum SubscriptionCostGroupBy {

    skuName("skuName");

    private final String value;

    SubscriptionCostGroupBy(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

}
