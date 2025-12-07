package com.revdau.mcm.elasticsearch.repository;

import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.stereotype.Repository;

import com.revdau.mcm.elasticsearch.index.BillingRecordIndex;
import com.revdau.mcm.elasticsearch.index.ForecastRecordIndex;

@Repository
public interface ForecastRecordRespository extends ElasticsearchRepository<ForecastRecordIndex, String>  {
	
}