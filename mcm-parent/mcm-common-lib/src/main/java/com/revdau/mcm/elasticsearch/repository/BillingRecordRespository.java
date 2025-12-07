package com.revdau.mcm.elasticsearch.repository;

import java.time.Instant;
import java.util.List;

import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.stereotype.Repository;

import com.revdau.mcm.elasticsearch.index.BillingRecordIndex;

@Repository
public interface BillingRecordRespository extends ElasticsearchRepository<BillingRecordIndex, String>  {
	
	List<BillingRecordIndex> findByStartDateBetween(Instant start, Instant end);

	long countByStartDateBetween(Instant start, Instant end);
	
	long countByAccountId(String accountId);

}