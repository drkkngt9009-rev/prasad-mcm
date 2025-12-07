package com.revdau.mcm.controller.dto.costsmart.forecast;


import com.revdau.mcm.controller.dto.costsmart.common.TimeRange;
import com.revdau.mcm.enums.costsmart.ForecastGroupBy;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ForecastFilterRequest {


    @Schema(required = true)
    private TimeRange timeRange;

    @Schema(required = true)
    private ForecastFilterRequest.ForecastFilterRequestGroupBy groupBy;

    @AllArgsConstructor
    @NoArgsConstructor
    @Data
    public static class ForecastFilterRequestGroupBy {

        @Schema(required = true)
        private List<ForecastGroupBy> fields;
    }

}
