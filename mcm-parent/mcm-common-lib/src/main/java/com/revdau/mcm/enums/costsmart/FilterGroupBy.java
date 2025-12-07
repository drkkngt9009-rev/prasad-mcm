package com.revdau.mcm.enums.costsmart;

public enum FilterGroupBy {

    csp("csp"),
    accountId("accountId"),
    accountName("accountName"),
    region("region"),
    tagId("tagId"),
    tagName("tagName");

    private final String value;

    FilterGroupBy(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }


}
