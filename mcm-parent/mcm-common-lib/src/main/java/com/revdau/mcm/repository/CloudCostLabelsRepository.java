package com.revdau.mcm.repository;

import java.util.Optional;
import java.util.Set;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.revdau.mcm.domain.cloud.CloudCostLabels;

public interface CloudCostLabelsRepository extends MongoRepository<CloudCostLabels, String> {

    public Optional<CloudCostLabels> findByResourceId(String resourceId);
    
    public Set<CloudCostLabels> findByCloudAccountId(String cloudAccountId);
}
