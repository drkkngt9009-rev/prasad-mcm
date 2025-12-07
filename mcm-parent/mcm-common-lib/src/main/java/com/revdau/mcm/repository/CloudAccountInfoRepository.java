package com.revdau.mcm.repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.revdau.mcm.domain.cloud.CloudAccountInfo;
import com.revdau.mcm.enums.AccountType;
import com.revdau.mcm.enums.CSP;

public interface CloudAccountInfoRepository extends MongoRepository<CloudAccountInfo, String> {
	
	public List<CloudAccountInfo> findAllByTenantId(String tenantId);

	public List<CloudAccountInfo> findAllByTenantIdAndAccountType(String tenantId,
		AccountType accountType);

	public Optional<CloudAccountInfo> findByIdAndTenantId(String id, String tenantId);

    public Optional<CloudAccountInfo> findByClientAccountIdAndTenantId(int id, String tenantId);
    
    public Optional<CloudAccountInfo> findByCloudAccountIdAndTenantIdAndAccountType(String cloudAccountId, String tenantId, AccountType accountType);

    public List<CloudAccountInfo> findAllByCloudAccountIdInAndTenantIdAndAccountType(Set<String> accountIds, String tenantId, AccountType accountType);

	public Optional<CloudAccountInfo> findByCloudAccountIdAndAccountType(String cloudAccountId, AccountType accountType);

	public List<CloudAccountInfo> findAllByCspAndTenantId(CSP csp, String tenantId);

	public Optional<CloudAccountInfo> findByClientAccountId(int id);

	public List<CloudAccountInfo> findAllByCloudAccountId(String cloudAccountId);

	public int countByAccountType(AccountType accountType);

}
