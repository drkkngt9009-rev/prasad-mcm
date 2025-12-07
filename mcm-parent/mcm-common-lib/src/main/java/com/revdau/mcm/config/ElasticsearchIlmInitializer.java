package com.revdau.mcm.config;

import java.io.IOException;
import java.io.StringReader;
import java.util.HashSet;
import java.util.Set;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.ElasticsearchException;
import co.elastic.clients.elasticsearch.indices.GetIndexResponse;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
@RequiredArgsConstructor
public class ElasticsearchIlmInitializer {

	private final ElasticsearchClient client;

	@Value("${spring.elasticsearch.maxAge}")
	public String maxAge;

	@Value("${spring.elasticsearch.shardSize}")
	public String shardSize;

	@Value("${spring.elasticsearch.deleteAge}")
	public String deleteAge;

	public static final Set<String> ELASTIC_INDICES_FOR_POLICY = Set.of("tunnel-latency-index",
		"router-status-index", "tunnel-status-index", "router-cpu-index", "tunnel-tx-index",
		"tunnel-rx-index", "router-memory-index", "cloud-cost-index", "subscription-cost-index");

	@PostConstruct
    public void initIlmAndRollover() throws IOException {

		log.debug("initIlmAndRollover :: start. ");

		// --- Step 1: Get indices ---
		Set<String> indices = getIndices();

		final String policyJson = getPolicyJson();

        for (String indexName : indices) {

			log.debug("Index name {}", indexName);

            String aliasName = indexName + "-write";
            String policyName = indexName + "-ilm-policy";
            String templateName = indexName + "-template";
            String firstIndex = indexName + "-000001";

			// --- Step 2: Apply policy ---
			applyPolicy(indexName, policyName, policyJson);

			// --- Step 3: Add template ---
			addTemplate(indexName, templateName, policyName, aliasName);

			// --- Step 4: Create first Index ---
			createFirstIndex(indexName, firstIndex, aliasName);
		}
		log.debug("initIlmAndRollover :: end. ");
	}

	/**
	 * Returns policy json
	 * 
	 * @return
	 */
	private String getPolicyJson() {
		String policyJson = """
			{
			  "policy": {
			    "phases": {
			      "hot": {
			        "min_age": "0ms",
			        "actions": {
			          "set_priority": { "priority": 100 },
			          "rollover": {
			            "max_age": "{{maxAge}}",
			            "max_primary_shard_size": "{{shardSize}}"
			          }
			        }
			      },
			      "delete": {
			        "min_age": "{{deleteAge}}",
			        "actions": {
			          "delete": { "delete_searchable_snapshot": true }
			        }
			      }
			    }
			  }
			}
			""";

		policyJson = policyJson.replace("{{maxAge}}", maxAge)
			.replace("{{shardSize}}", shardSize)
			.replace("{{deleteAge}}", deleteAge);
		return policyJson;
	}

	/**
	 * Checks if policy exists, otherwise creates new policy
	 * 
	 * @param indexName
	 * @param policyName
	 * @param policyJson
	 * @throws ElasticsearchException
	 * @throws IOException
	 */
	private void applyPolicy(String indexName, String policyName, String policyJson)
		throws ElasticsearchException, IOException {

		// --- Step 2: Ensure ILM policy exists ---
		boolean policyExists = false;
		try {
			policyExists = client.ilm()
				.getLifecycle(r -> r.name(policyName))
				.result()
				.containsKey(policyName);
		} catch (Exception e) {
			policyExists = false;
		}

		log.debug("indexName : {}, policyExists : {}", indexName, policyExists);

		if (!policyExists) {
			client.ilm()
				.putLifecycle(r -> r.name(policyName).withJson(new StringReader(policyJson)));

			log.debug("indexName : {}, policyAdded", indexName);
		}
	}

	/**
	 * Checks if Index template exists, creates new otherwise
	 * 
	 * @param indexName
	 * @param templateName
	 * @param policyName
	 * @param aliasName
	 * @throws ElasticsearchException
	 * @throws IOException
	 */
	private void addTemplate(String indexName, String templateName, String policyName,
		String aliasName) throws ElasticsearchException, IOException {

		// --- Step 3: Ensure template exists ---
		boolean templateExists = client.indices()
			.existsIndexTemplate(r -> r.name(templateName))
			.value();

		log.debug("indexName : {}, templateExists : {}", indexName, templateExists);

		if (!templateExists) {
			String templateJson = """
				{
				  "index_patterns": ["%s-*"],
				  "template": {
				    "settings": {
				      "index.lifecycle.name": "%s",
				      "index.lifecycle.rollover_alias": "%s"
				    }
				  }
				}
				""".formatted(indexName, policyName, aliasName);

			client.indices()
				.putIndexTemplate(
					r -> r.name(templateName).withJson(new StringReader(templateJson)));

			log.debug("indexName : {}, templateAdded", indexName);
		}
	}

	/**
	 * Checks if first index exists, else create first index
	 * 
	 * @param indexName
	 * @param firstIndex
	 * @param aliasName
	 * @throws ElasticsearchException
	 * @throws IOException
	 */
	private void createFirstIndex(String indexName, String firstIndex, String aliasName)
		throws ElasticsearchException, IOException {

		// --- Step 4: Bootstrap rollover index ---
		boolean firstIndexExists = client.indices().exists(r -> r.index(firstIndex)).value();
		log.debug("indexName : {}, firstIndexExists : {}", indexName, firstIndexExists);

		if (!firstIndexExists) {
			String indexJson = """
				{
				  "aliases": {
				    "%s": { "is_write_index": true }
				  }
				}
				""".formatted(aliasName);

			client.indices().create(r -> r.index(firstIndex).withJson(new StringReader(indexJson)));

			log.debug("indexName : {}, first inex created", indexName);
		}
	}

	/**
	 * Gets the indices for which policy needs to be applied
	 * 
	 * @return
	 * @throws ElasticsearchException
	 * @throws IOException
	 */
	private Set<String> getIndices() throws ElasticsearchException, IOException {
		Set<String> indices = new HashSet<>();
		GetIndexResponse getIndexResponse = client.indices().get(r -> r.index("*"));

		// Make sure the index given in ELASTIC_INDICES_FOR_POLICY exists in code
		for (String index : getIndexResponse.result().keySet()) {
			if (ELASTIC_INDICES_FOR_POLICY.contains(index)) {
				indices.add(index);
			}
		}
		log.debug("Indices found for policy attachment : {}", indices);
		return indices;
	}
}
