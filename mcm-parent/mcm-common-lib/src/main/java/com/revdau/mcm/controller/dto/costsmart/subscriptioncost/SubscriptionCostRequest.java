package com.revdau.mcm.controller.dto.costsmart.subscriptioncost;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.revdau.mcm.controller.dto.costsmart.common.TimeRange;
import com.revdau.mcm.enums.costsmart.MCNSubscriptionCostField;
import com.revdau.mcm.enums.costsmart.MCNSubscriptionCostMetric;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class SubscriptionCostRequest {

    private TimeRange timeRange;

    private SubscriptionCostRequestGroupBy groupBy;


    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class SubscriptionCostRequestGroupBy  {

        private List<MCNSubscriptionCostField> fields;
        private List<MCNSubscriptionCostMetric> metrics;

    }
}
