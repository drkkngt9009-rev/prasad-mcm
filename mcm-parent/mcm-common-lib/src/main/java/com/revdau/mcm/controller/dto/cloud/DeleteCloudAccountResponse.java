package com.revdau.mcm.controller.dto.cloud;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DeleteCloudAccountResponse {

    private String accountName;
    
    private String status;
    
    private List<String> errors;

    @Builder.Default
    private Set<ResourceIdentifier> associatedTags = new HashSet<>();
    
    @Builder.Default
    private Set<ResourceIdentifier> associatedClusters = new HashSet<>();
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @EqualsAndHashCode
    public static class ResourceIdentifier {
        private String id;
        private String name;
    }

}
