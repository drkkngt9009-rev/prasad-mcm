package com.revdau.mcm.controller.dto.costsmart.forecast;

import com.revdau.mcm.enums.costsmart.ForecastGroupBy;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class ForecastData {

    @Schema
    private String date;

    @Schema
    // Map of ForecastGroupBy and their values (CSP -> AWS, REGION -> us-east-1, etc.)
    private Map<ForecastGroupBy, String> fields;

    @Schema
    // Map of metric name to its aggregated value (e.g., cost -> 656.44)
    private Map<String, Double> metrics;

}
