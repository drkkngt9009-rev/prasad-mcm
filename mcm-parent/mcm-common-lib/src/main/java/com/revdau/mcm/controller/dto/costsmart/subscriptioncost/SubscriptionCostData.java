package com.revdau.mcm.controller.dto.costsmart.subscriptioncost;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.revdau.mcm.enums.costsmart.MCNSubscriptionCostField;
import com.revdau.mcm.enums.costsmart.MCNSubscriptionCostMetric;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class SubscriptionCostData {

    @Schema
    private String date;

    @Schema
    private Map<MCNSubscriptionCostField, String> fields;

    @Schema
    // Map of metric name to its aggregated value (e.g., cost -> 656.44)
    private Map<MCNSubscriptionCostMetric, Double> metrics;

}
