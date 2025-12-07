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
import com.revdau.mcm.enums.CSP;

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

@Document(indexName = "cloud-forecast-index", dynamic = Dynamic.STRICT)
public class ForecastRecordIndex implements Serializable{

	private static final long serialVersionUID = 1L;

	@Id
    @Field(type = FieldType.Keyword)
    private String id;
    
    @Field(type = FieldType.Keyword)
    private String tagId;
    
    @Field(type = FieldType.Keyword)
    private String tagName;

    @Field(type = FieldType.Keyword)
    private CSP csp;

    @Field(type = FieldType.Keyword)
    private String accountId;
    
    @Field(type = FieldType.Keyword)
    private String accountName;
    
    @Field(type = FieldType.Keyword)
    private String region;
    
    @Field(type = FieldType.Double)
	private Double cloudCost;

	@Field(type = FieldType.Keyword)
	private String cloudCostUnit;

	@Field(type = FieldType.Double)
    private Double cost;

    @Field(type = FieldType.Date)
    private Instant startDate;

    @Field(type = FieldType.Date)
    private Instant endDate;
}
