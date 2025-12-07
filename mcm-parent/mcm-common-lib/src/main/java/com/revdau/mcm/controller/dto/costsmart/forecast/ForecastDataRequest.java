package com.revdau.mcm.controller.dto.costsmart.forecast;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.revdau.mcm.controller.dto.costsmart.common.Filters;
import com.revdau.mcm.controller.dto.costsmart.common.TimeRange;
import com.revdau.mcm.enums.costsmart.ForecastGroupBy;
import com.revdau.mcm.enums.costsmart.ForecastMetrics;
import com.revdau.mcm.enums.costsmart.Granularity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ForecastDataRequest {


    @Schema(required = true)
    private TimeRange timeRange;

    @Schema(required = true)
    private Granularity granularity;

    private Filters filters;

    @Schema(required = true)
    private ForecastDataRequest.ForecastDataRequestGroupBy groupBy;

    @AllArgsConstructor
    @NoArgsConstructor
    @Data
    public static class ForecastDataRequestGroupBy {

        @Schema(required = true)
        private List<ForecastGroupBy> fields;

        @Schema(required = true)
        private List<ForecastMetrics> metrics;
    }

}
