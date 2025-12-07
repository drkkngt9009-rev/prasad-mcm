package com.revdau.mcm.controller.dto.costsmart.common;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class TimeRange {
    @Schema(required = true)
    private String startDate;

    @Schema(required = true)
    private String endDate;
}
