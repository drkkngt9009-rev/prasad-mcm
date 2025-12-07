package com.revdau.mcm.controller.dto.costsmart.forecast;

import com.revdau.mcm.enums.costsmart.ForecastGroupBy;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ForecastFilterData {


    // Map of ForecastGroupBy fields and their values
    private Map<ForecastGroupBy, String> fields;

}
