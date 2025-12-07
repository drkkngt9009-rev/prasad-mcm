package com.revdau.mcm.controller.dto.costsmart.cloudcost;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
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
public class CloudCostDataResponse {

    @Schema
    private Granularity granularity;

    @Schema
    private List<CloudCostData> data;

}
