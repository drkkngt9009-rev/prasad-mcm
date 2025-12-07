package com.revdau.mcm.controller.dto.costsmart.cloudcost;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.revdau.mcm.controller.dto.costsmart.common.TimeRange;
import com.revdau.mcm.enums.costsmart.FilterGroupBy;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class CloudCostFilterRequest {

    @Schema(required = true)
    private TimeRange timeRange;

    @Schema(required = true)
    private GroupBy groupBy;

    @AllArgsConstructor
    @NoArgsConstructor
    @Data
    public static class GroupBy {
        @Schema(required = true)
        private List<FilterGroupBy> fields;
    }


}
