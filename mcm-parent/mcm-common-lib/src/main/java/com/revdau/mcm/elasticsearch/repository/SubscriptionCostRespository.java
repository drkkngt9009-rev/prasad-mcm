package com.revdau.mcm.elasticsearch.repository;

import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.stereotype.Repository;

import com.revdau.mcm.elasticsearch.index.SubscriptionCostRecordIndex;

import java.time.Instant;

@Repository
public interface SubscriptionCostRespository extends ElasticsearchRepository<SubscriptionCostRecordIndex, String>  {

    long countByStartDateBetween(Instant start, Instant end);

}