package com.revdau.mcm.controller.dto.costsmart.common;

import com.revdau.mcm.enums.CSP;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class Filters {
    private List<String> tagId;
    private List<CSP> csp;
    private List<String> accountId;
    private List<RegionFilter> region;

    @AllArgsConstructor
    @NoArgsConstructor
    @Data
    public static class RegionFilter {
        private CSP csp;
        private String region;
    }
}