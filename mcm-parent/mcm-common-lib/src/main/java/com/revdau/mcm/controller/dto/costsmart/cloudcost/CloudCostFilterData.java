package com.revdau.mcm.controller.dto.costsmart.cloudcost;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.revdau.mcm.enums.costsmart.FilterGroupBy;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class CloudCostFilterData {

    @Schema
    private Map<FilterGroupBy, String> fields;

}
