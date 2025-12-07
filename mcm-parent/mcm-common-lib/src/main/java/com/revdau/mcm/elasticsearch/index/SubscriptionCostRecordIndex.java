package com.revdau.mcm.elasticsearch.index;

import java.io.Serializable;
import java.time.Instant;

import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Dynamic;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(exclude = "id")
@ToString
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)

@Document(indexName = "subscription-cost-index", dynamic = Dynamic.TRUE)
public class SubscriptionCostRecordIndex implements Serializable{

	private static final long serialVersionUID = 1L;

	@Id
    @Field(type = FieldType.Keyword)
    private String id;
	
	@Field(type = FieldType.Keyword)
    private String skuName;
	
	@Field(type = FieldType.Keyword)
    private String planType;

	@Field(type = FieldType.Long)
	private Long quantity;
    
    @Field(type = FieldType.Double)
    private Double cost;
    
    @Field(type = FieldType.Keyword)
    private String costUnit;

    @Field(type = FieldType.Date)
    private Instant startDate;

    @Field(type = FieldType.Date)
    private Instant endDate;
}
