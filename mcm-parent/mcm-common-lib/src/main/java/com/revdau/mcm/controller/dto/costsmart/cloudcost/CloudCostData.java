package com.revdau.mcm.controller.dto.costsmart.cloudcost;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.revdau.mcm.enums.costsmart.CostGroupBy;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class CloudCostData {

    @Schema
    private String date;

    @Schema
    private Map<CostGroupBy, String> fields;

    @Schema
    private Map<String, Double> metrics;

}
