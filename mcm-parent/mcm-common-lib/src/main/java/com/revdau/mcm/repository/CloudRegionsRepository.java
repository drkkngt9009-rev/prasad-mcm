package com.revdau.mcm.repository;

import com.revdau.mcm.domain.cloud.CloudRegions;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface CloudRegionsRepository extends MongoRepository<CloudRegions, String> {

    public List<CloudRegions> findAllByTenantId(String tenantId);

    public Optional<CloudRegions> findByIdAndTenantId(String id, String tenantId);
    
    Optional<CloudRegions> findByAccountId(String accountId);
    
    public void deleteByAccountId(String accountId);
}
