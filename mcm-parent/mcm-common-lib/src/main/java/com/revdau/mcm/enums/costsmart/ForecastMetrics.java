package com.revdau.mcm.enums.costsmart;

public enum ForecastMetrics {

    cost("cost");

    private final String value;

    ForecastMetrics(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

}
