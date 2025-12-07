package com.revdau.mcm.enums.costsmart;

public enum CostGroupBy {

    csp("csp"),
    accountId("accountId"),
    accountName("accountName"),
    region("region"),
    resourceId("resourceId"),
    resourceName("resourceName"),
    resourceType("resourceType"),
    costType("costType"),
    costSubType("costSubType"),
    tagId("tagId"),
    tagName("tagName"),
    service("service");

    private final String value;

    CostGroupBy(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

}
