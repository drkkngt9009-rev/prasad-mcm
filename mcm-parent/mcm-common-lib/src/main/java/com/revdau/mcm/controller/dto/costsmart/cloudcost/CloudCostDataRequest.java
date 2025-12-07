package com.revdau.mcm.controller.dto.costsmart.cloudcost;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.revdau.mcm.controller.dto.costsmart.common.Filters;
import com.revdau.mcm.controller.dto.costsmart.common.TimeRange;
import com.revdau.mcm.enums.costsmart.CostGroupBy;
import com.revdau.mcm.enums.costsmart.Granularity;
import com.revdau.mcm.enums.costsmart.CostMetrics;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class CloudCostDataRequest {

    @Schema(required = true)
    private TimeRange timeRange;

    @Schema(required = true)
    private Granularity granularity;

    @Schema(required = true)
    private Filters filters;

    @Schema(required = true)
    private CloudCostDataRequest.CloudCostDataRequestGroupBy groupBy;

    @AllArgsConstructor
    @NoArgsConstructor
    @Data
    public static class CloudCostDataRequestGroupBy {

        @Schema(required = true)
        private List<CostGroupBy> fields;

        @Schema(required = true)
        private List<CostMetrics> metrics;
    }

}
